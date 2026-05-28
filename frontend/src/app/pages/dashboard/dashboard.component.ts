import { Component, OnInit, OnDestroy, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { HeartbeatService } from '../../core/services/heartbeat.service';
import { AssetService } from '../../core/services/asset.service';
import { NomineeService } from '../../core/services/nominee.service';
import { NotificationService } from '../../core/services/notification.service';
import { ToastrService } from 'ngx-toastr';
import { UserResponse } from '../../core/models/auth.model';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './dashboard.component.html',
  styles: []
})
export class DashboardComponent implements OnInit, OnDestroy {
  authService = inject(AuthService);
  heartbeatService = inject(HeartbeatService);
  assetService = inject(AssetService);
  nomineeService = inject(NomineeService);
  notificationService = inject(NotificationService);
  toastr = inject(ToastrService);

  userProfile = signal<UserResponse | null>(null);
  assetsCount = signal<number>(0);
  nomineesCount = signal<number>(0);
  nominationsCount = signal<number>(0);
  
  countdownText = signal<string>('Loading...');
  isGracePeriod = signal<boolean>(false);
  countdownProgress = signal<number>(100);

  isLoading = signal<boolean>(false);
  private countdownIntervalId: any;

  systemUsers = signal<UserResponse[]>([]);
  selectedSimUserId = signal<number | null>(null);
  simDaysBack = signal<number>(30);
  isSimulating = signal<boolean>(false);

  ngOnInit(): void {
    this.loadDashboardData();
    this.startCountdownTimer();
    this.notificationService.loadNotifications();

    if (this.authService.currentUserRole() === 'ROLE_ADMIN') {
      this.loadSystemUsers();
    }
  }

  ngOnDestroy(): void {
    if (this.countdownIntervalId) {
      clearInterval(this.countdownIntervalId);
    }
  }

  loadDashboardData(): void {
    this.isLoading.set(true);
    this.authService.getProfile().subscribe({
      next: (profile) => {
        this.userProfile.set(profile || null);
        this.isLoading.set(false);
      },
      error: (err) => {
        this.isLoading.set(false);
        this.toastr.error('Failed to load user profile.', 'Error');
      }
    });

    const role = this.authService.currentUserRole();
    if (role === 'ROLE_USER' || role === 'ROLE_NOMINEE') {
      this.assetService.getMyAssets().subscribe({
        next: (assets) => this.assetsCount.set(assets ? assets.length : 0),
        error: () => this.assetsCount.set(0)
      });

      this.nomineeService.getMyApprovedNominees().subscribe({
        next: (nominees) => this.nomineesCount.set(nominees ? nominees.length : 0),
        error: () => this.nomineesCount.set(0)
      });

      this.nomineeService.getMyNominations().subscribe({
        next: (nominations) => this.nominationsCount.set(nominations ? nominations.length : 0),
        error: () => this.nominationsCount.set(0)
      });
    }
  }

  loadSystemUsers(): void {
    this.authService.getAllUsers().subscribe({
      next: (users) => {
        const currentEmail = this.authService.currentUserEmail();
        this.systemUsers.set(users ? users.filter(u => u.email !== currentEmail) : []);
        if (this.systemUsers().length > 0) {
          this.selectedSimUserId.set(this.systemUsers()[0].id);
        }
      },
      error: () => {
        this.systemUsers.set([]);
      }
    });
  }

  triggerHeartbeat(): void {
    this.heartbeatService.triggerHeartbeat().subscribe({
      next: (res) => {
        this.toastr.success(res.message, 'Heartbeat Status');
        this.loadDashboardData();
      },
      error: (err) => {
        this.toastr.error(err.error?.message || 'Failed to trigger heartbeat.', 'Error');
      }
    });
  }

  executeTimeShiftSimulation(): void {
    const userId = this.selectedSimUserId();
    const days = this.simDaysBack();
    if (!userId) {
      this.toastr.warning('Please select a user to simulate.', 'Simulation');
      return;
    }

    this.isSimulating.set(true);
    this.authService.simulateTimeShift(userId, days).subscribe({
      next: (res) => {
        this.isSimulating.set(false);
        this.toastr.success(res.message, 'Simulation Success');
        this.loadDashboardData();
        this.loadSystemUsers();
      },
      error: (err) => {
        this.isSimulating.set(false);
        this.toastr.error(err.error?.message || 'Simulation failed.', 'Error');
      }
    });
  }

  private startCountdownTimer(): void {
    this.countdownIntervalId = setInterval(() => {
      const profile = this.userProfile();
      if (!profile || !profile.lastHeartbeat || (profile.role !== 'ROLE_USER' && profile.role !== 'ROLE_NOMINEE')) {
        this.countdownText.set('--');
        return;
      }

      const lastHeartbeatMs = new Date(profile.lastHeartbeat).getTime();
      const intervalDays = profile.heartbeatInterval || 180;
      const graceDays = profile.gracePeriod || 30;

      const nextHeartbeatMs = lastHeartbeatMs + (intervalDays * 24 * 60 * 60 * 1000);
      const totalIntervalMs = intervalDays * 24 * 60 * 60 * 1000;
      const now = Date.now();

      const timeDiff = nextHeartbeatMs - now;

      if (timeDiff > 0) {
        this.isGracePeriod.set(false);
        this.countdownText.set(this.formatDuration(timeDiff));
        
        const pct = Math.max(0, Math.min(100, (timeDiff / totalIntervalMs) * 100));
        this.countdownProgress.set(pct);
      } else {
        this.isGracePeriod.set(true);
        const deadlineMs = nextHeartbeatMs + (graceDays * 24 * 60 * 60 * 1000);
        const graceDiff = deadlineMs - now;

        if (graceDiff > 0) {
          this.countdownText.set(`GRACE PERIOD: ${this.formatDuration(graceDiff)} left`);
          const totalGraceMs = graceDays * 24 * 60 * 60 * 1000;
          const pct = Math.max(0, Math.min(100, (graceDiff / totalGraceMs) * 100));
          this.countdownProgress.set(pct);
        } else {
          this.countdownText.set('EXPIRED - SUCCESSION ACTIVE');
          this.countdownProgress.set(0);
        }
      }
    }, 1000);
  }

  private formatDuration(ms: number): string {
    const totalSecs = Math.floor(ms / 1000);
    const days = Math.floor(totalSecs / (24 * 3600));
    const hours = Math.floor((totalSecs % (24 * 3600)) / 3600);
    const mins = Math.floor((totalSecs % 3600) / 60);
    const secs = totalSecs % 60;

    if (days > 0) {
      return `${days}d ${hours}h ${mins}m`;
    }
    return `${hours}h ${mins}m ${secs}s`;
  }
}
