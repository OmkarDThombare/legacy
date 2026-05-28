import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { NomineeService } from '../../../core/services/nominee.service';
import { AuthService } from '../../../core/services/auth.service';
import { ToastrService } from 'ngx-toastr';
import { NomineeRequestResponse } from '../../../core/models/platform.model';

@Component({
  selector: 'app-nominees',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './nominees.component.html',
  styles: []
})
export class NomineesComponent implements OnInit {
  nomineeService = inject(NomineeService);
  authService = inject(AuthService);
  fb = inject(FormBuilder);
  toastr = inject(ToastrService);

  nomineeRequests = signal<NomineeRequestResponse[]>([]);
  isLoading = signal<boolean>(false);
  
  showAddModal = signal<boolean>(false);
  showRejectModal = signal<boolean>(false);
  
  activeRequestId = signal<number | null>(null);
  rejectionRemarks = signal<string>('');

  nomineeForm: FormGroup;
  selectedFile: File | null = null;

  relationships = ['Spouse', 'Child', 'Parent', 'Sibling', 'Grandchild', 'Relative', 'Partner', 'Friend', 'Lawyer', 'Other'];

  constructor() {
    this.nomineeForm = this.fb.group({
      nomineeName: ['', [Validators.required, Validators.maxLength(100)]],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', [Validators.required]],
      relationshipType: ['Child', [Validators.required]]
    });
  }

  ngOnInit(): void {
    this.loadNomineeRequests();
  }

  loadNomineeRequests(): void {
    this.isLoading.set(true);
    const role = this.authService.currentUserRole();
    
    if (role === 'ROLE_ADMIN') {
      this.nomineeService.getAllRequests().subscribe({
        next: (data) => {
          this.nomineeRequests.set(data);
          this.isLoading.set(false);
        },
        error: () => {
          this.toastr.error('Failed to load nominee requests.', 'Error');
          this.isLoading.set(false);
        }
      });
    } else {
      this.nomineeService.getMyRequests().subscribe({
        next: (data) => {
          this.nomineeRequests.set(data);
          this.isLoading.set(false);
        },
        error: () => {
          this.toastr.error('Failed to load your nominee requests.', 'Error');
          this.isLoading.set(false);
        }
      });
    }
  }

  openAddModal(): void {
    this.selectedFile = null;
    this.nomineeForm.reset({
      relationshipType: 'Child'
    });
    this.showAddModal.set(true);
  }

  closeAddModal(): void {
    this.showAddModal.set(false);
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.selectedFile = file;
    }
  }

  onSubmitRequest(): void {
    if (this.nomineeForm.invalid) {
      this.nomineeForm.markAllAsTouched();
      return;
    }

    if (!this.selectedFile) {
      this.toastr.warning('Please upload a signed NOC document to request a nominee.', 'Validation');
      return;
    }

    const formValues = this.nomineeForm.value;
    const formData = new FormData();
    formData.append('nomineeName', formValues.nomineeName);
    formData.append('email', formValues.email);
    formData.append('phone', formValues.phone);
    formData.append('relationshipType', formValues.relationshipType);
    formData.append('nocFile', this.selectedFile);

    this.isLoading.set(true);
    this.nomineeService.submitNomineeRequest(formData).subscribe({
      next: () => {
        this.toastr.success('Nominee request submitted. Awaiting Admin verification.', 'Submitted');
        this.loadNomineeRequests();
        this.closeAddModal();
      },
      error: (err: any) => {
        this.toastr.error(err.error?.message || 'Failed to submit request.', 'Error');
        this.isLoading.set(false);
      }
    });
  }

  approveRequest(id: number): void {
    if (confirm('Are you sure you want to approve this nominee request?')) {
      this.isLoading.set(true);
      this.nomineeService.approveRequest(id).subscribe({
        next: () => {
          this.toastr.success('Nominee request approved successfully.', 'Approved');
          this.loadNomineeRequests();
        },
        error: (err: any) => {
          this.toastr.error(err.error?.message || 'Failed to approve request.', 'Error');
          this.isLoading.set(false);
        }
      });
    }
  }

  openRejectModal(id: number): void {
    this.activeRequestId.set(id);
    this.rejectionRemarks.set('');
    this.showRejectModal.set(true);
  }

  closeRejectModal(): void {
    this.showRejectModal.set(false);
  }

  submitRejection(): void {
    const id = this.activeRequestId();
    const remarks = this.rejectionRemarks().trim();

    if (!remarks) {
      this.toastr.warning('Please provide rejection remarks.', 'Remarks Required');
      return;
    }

    if (id) {
      this.isLoading.set(true);
      this.nomineeService.rejectRequest(id, remarks).subscribe({
        next: () => {
          this.toastr.success('Nominee request rejected.', 'Rejected');
          this.loadNomineeRequests();
          this.closeRejectModal();
        },
        error: (err: any) => {
          this.toastr.error(err.error?.message || 'Failed to reject request.', 'Error');
          this.isLoading.set(false);
        }
      });
    }
  }

  getDownloadUrl(filePath: string): string {
    if (!filePath) return '';
    if (filePath.startsWith('http')) return filePath;
    const base = 'http://localhost:8080';
    return filePath.startsWith('/') ? `${base}${filePath}` : `${base}/${filePath}`;
  }
}
