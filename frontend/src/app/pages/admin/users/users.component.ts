import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/services/auth.service';
import { ToastrService } from 'ngx-toastr';
import { UserResponse } from '../../../core/models/auth.model';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './users.component.html',
  styles: []
})
export class UsersComponent implements OnInit {
  authService = inject(AuthService);
  toastr = inject(ToastrService);
  fb = inject(FormBuilder);

  users = signal<UserResponse[]>([]);
  isLoading = signal<boolean>(false);

  searchQuery = signal<string>('');
  roleFilter = signal<string>('ALL');
  statusFilter = signal<string>('ALL');

  showSimModal = signal<boolean>(false);
  simUser = signal<UserResponse | null>(null);
  simDaysBack = signal<number>(30);
  isSimulating = signal<boolean>(false);

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.isLoading.set(true);
    this.authService.getAllUsers().subscribe({
      next: (data) => {
        this.users.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.toastr.error('Failed to retrieve system users.', 'Error');
        this.isLoading.set(false);
      }
    });
  }

  getFilteredUsers(): UserResponse[] {
    const query = this.searchQuery().toLowerCase().trim();
    const role = this.roleFilter();
    const status = this.statusFilter();

    return this.users().filter(u => {
      const matchesSearch = u.fullName.toLowerCase().includes(query) || 
                            u.email.toLowerCase().includes(query) || 
                            (u.phoneNumber && u.phoneNumber.includes(query));
      
      const matchesRole = role === 'ALL' || u.role === role;
      const matchesStatus = status === 'ALL' || u.status === status;

      return matchesSearch && matchesRole && matchesStatus;
    });
  }

  openSimModal(user: UserResponse): void {
    this.simUser.set(user);
    this.simDaysBack.set(30);
    this.showSimModal.set(true);
  }

  closeSimModal(): void {
    this.showSimModal.set(false);
    this.simUser.set(null);
  }

  executeTimeShiftSimulation(): void {
    const user = this.simUser();
    const days = this.simDaysBack();
    
    if (!user) return;
    if (days < 1) {
      this.toastr.warning('Please enter a valid number of days.', 'Warning');
      return;
    }

    this.isSimulating.set(true);
    this.authService.simulateTimeShift(user.id, days).subscribe({
      next: (res) => {
        this.isSimulating.set(false);
        this.toastr.success(res.message, 'Simulation Successful');
        this.loadUsers();
        this.closeSimModal();
      },
      error: (err) => {
        this.isSimulating.set(false);
        this.toastr.error(err.error?.message || 'Simulation failed.', 'Error');
      }
    });
  }
}
