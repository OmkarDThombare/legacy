import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { SuccessionService } from '../../../core/services/succession.service';
import { AssetService } from '../../../core/services/asset.service';
import { NomineeService } from '../../../core/services/nominee.service';
import { AuthService } from '../../../core/services/auth.service';
import { ToastrService } from 'ngx-toastr';
import { 
  DeathVerificationRequestResponse, 
  NomineeResponse, 
  AssetResponse, 
  SuccessionLog,
  VoteResponse
} from '../../../core/models/platform.model';

@Component({
  selector: 'app-succession-dashboard',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './succession-dashboard.component.html',
  styles: []
})
export class SuccessionDashboardComponent implements OnInit {
  successionService = inject(SuccessionService);
  assetService = inject(AssetService);
  nomineeService = inject(NomineeService);
  authService = inject(AuthService);
  toastr = inject(ToastrService);
  fb = inject(FormBuilder);

  claims = signal<DeathVerificationRequestResponse[]>([]);
  nominations = signal<NomineeResponse[]>([]);
  releasedAssets = signal<AssetResponse[]>([]);
  successionLogs = signal<SuccessionLog[]>([]);
  isLoading = signal<boolean>(false);

  showClaimModal = signal<boolean>(false);
  showVoteModal = signal<boolean>(false);
  showVotesDetailModal = signal<boolean>(false);

  selectedDeceasedUserId = signal<number | null>(null);
  activeClaimId = signal<number | null>(null);
  selectedClaimVotes = signal<VoteResponse[]>([]);
  
  deathCertFile: File | null = null;
  voteForm: FormGroup;

  revealedCredentials = signal<{ [key: number]: boolean }>({});

  constructor() {
    this.voteForm = this.fb.group({
      vote: ['APPROVE', [Validators.required]],
      comments: ['']
    });
  }

  ngOnInit(): void {
    this.loadDashboardData();
  }

  loadDashboardData(): void {
    this.isLoading.set(true);
    const role = this.authService.currentUserRole();

    this.successionService.getAllClaims().subscribe({
      next: (data) => {
        this.claims.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.toastr.error('Failed to load succession claims.', 'Error');
        this.isLoading.set(false);
      }
    });

    if (role === 'ROLE_NOMINEE' || role === 'ROLE_USER') {
      this.nomineeService.getMyNominations().subscribe({
        next: (data) => this.nominations.set(data)
      });

      this.assetService.getAssignedAssets().subscribe({
        next: (data) => this.releasedAssets.set(data)
      });
    }

    if (role === 'ROLE_ADMIN') {
      this.successionService.getSuccessionLogs().subscribe({
        next: (data) => this.successionLogs.set(data)
      });
    }
  }

  openClaimModal(userId: number): void {
    this.selectedDeceasedUserId.set(userId);
    this.deathCertFile = null;
    this.showClaimModal.set(true);
  }

  closeClaimModal(): void {
    this.showClaimModal.set(false);
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.deathCertFile = file;
    }
  }

  submitClaim(): void {
    const userId = this.selectedDeceasedUserId();
    const file = this.deathCertFile;

    if (!userId || !file) {
      this.toastr.warning('Please select a deceased user and upload a death certificate.', 'Validation');
      return;
    }

    this.isLoading.set(true);
    this.successionService.submitClaim(userId, file).subscribe({
      next: () => {
        this.toastr.success('Succession claim submitted successfully.', 'Claim Initiated');
        this.loadDashboardData();
        this.closeClaimModal();
      },
      error: (err: any) => {
        this.toastr.error(err.error?.message || 'Failed to submit claim.', 'Error');
        this.isLoading.set(false);
      }
    });
  }

  openVoteModal(claimId: number): void {
    this.activeClaimId.set(claimId);
    this.voteForm.reset({ vote: 'APPROVE', comments: '' });
    this.showVoteModal.set(true);
  }

  closeVoteModal(): void {
    this.showVoteModal.set(false);
  }

  submitVote(): void {
    const claimId = this.activeClaimId();
    if (!claimId) return;

    if (this.voteForm.invalid) return;

    this.isLoading.set(true);
    const { vote, comments } = this.voteForm.value;
    this.successionService.voteOnClaim(claimId, vote, comments).subscribe({
      next: () => {
        this.toastr.success('Your vote has been cast.', 'Voted');
        this.loadDashboardData();
        this.closeVoteModal();
      },
      error: (err: any) => {
        this.toastr.error(err.error?.message || 'Failed to submit vote.', 'Error');
        this.isLoading.set(false);
      }
    });
  }

  openVotesDetailModal(claim: DeathVerificationRequestResponse): void {
    this.selectedClaimVotes.set(claim.votes || []);
    this.showVotesDetailModal.set(true);
  }

  closeVotesDetailModal(): void {
    this.showVotesDetailModal.set(false);
  }

  approveClaim(id: number): void {
    if (confirm('Approve this death verification request? This will execute the succession, release assets to nominees, and permanently lock the deceased account.')) {
      this.isLoading.set(true);
      this.successionService.approveClaim(id).subscribe({
        next: () => {
          this.toastr.success('Succession claim approved and executed.', 'Succession Executed');
          this.loadDashboardData();
        },
        error: (err: any) => {
        this.toastr.error(err.error?.message || 'Failed to approve claim.', 'Error');
        this.isLoading.set(false);
      }
      });
    }
  }

  rejectClaim(id: number): void {
    if (confirm('Reject this succession claim request?')) {
      this.isLoading.set(true);
      this.successionService.rejectClaim(id).subscribe({
        next: () => {
          this.toastr.success('Succession claim rejected.', 'Claim Rejected');
          this.loadDashboardData();
        },
        error: (err: any) => {
        this.toastr.error(err.error?.message || 'Failed to reject claim.', 'Error');
        this.isLoading.set(false);
      }
      });
    }
  }

  toggleCredentialVisibility(id: number): void {
    this.revealedCredentials.update(prev => ({
      ...prev,
      [id]: !prev[id]
    }));
  }

  isRevealed(id: number): boolean {
    return !!this.revealedCredentials()[id];
  }

  getDownloadUrl(filePath: string): string {
    if (!filePath) return '';
    if (filePath.startsWith('http')) return filePath;
    const base = 'http://localhost:8080';
    return filePath.startsWith('/') ? `${base}${filePath}` : `${base}/${filePath}`;
  }
}
