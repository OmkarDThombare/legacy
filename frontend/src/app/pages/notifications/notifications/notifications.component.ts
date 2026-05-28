import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NotificationService } from '../../../core/services/notification.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notifications.component.html',
  styles: []
})
export class NotificationsComponent implements OnInit {
  notificationService = inject(NotificationService);
  toastr = inject(ToastrService);

  ngOnInit(): void {
    this.notificationService.loadNotifications();
  }

  markAsRead(id: number): void {
    this.notificationService.markAsRead(id).subscribe({
      next: () => {
        this.toastr.success('Notification marked as read.', 'Success');
      },
      error: () => {
        this.toastr.error('Failed to mark notification as read.', 'Error');
      }
    });
  }

  markAllAsRead(): void {
    if (this.notificationService.unreadCount() === 0) {
      return;
    }
    this.notificationService.markAllAsRead().subscribe({
      next: () => {
        this.toastr.success('All notifications marked as read.', 'Success');
      },
      error: () => {
        this.toastr.error('Failed to mark all as read.', 'Error');
      }
    });
  }
}
