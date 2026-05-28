import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Observable, tap } from 'rxjs';
import { Notification, MessageResponse } from '../models/platform.model';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private apiUrl = `${environment.apiUrl}/notifications`;

  unreadCount = signal<number>(0);
  notifications = signal<Notification[]>([]);

  constructor(private http: HttpClient) {}

  loadNotifications(): void {
    this.http.get<Notification[]>(this.apiUrl).subscribe({
      next: (data) => {
        const sorted = data.sort((a, b) => {
          if (a.isRead === b.isRead) {
            return new Date(b.timestamp).getTime() - new Date(a.timestamp).getTime();
          }
          return a.isRead ? 1 : -1;
        });
        this.notifications.set(sorted);
        this.unreadCount.set(sorted.filter(n => !n.isRead).length);
      },
      error: () => {
        // Silent error handling for guest/new auth states
      }
    });
  }

  getUnreadNotifications(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${this.apiUrl}/unread`);
  }

  markAsRead(id: number): Observable<MessageResponse> {
    return this.http.post<MessageResponse>(`${this.apiUrl}/${id}/read`, {}).pipe(
      tap(() => {
        this.notifications.update(list => list.map(n => n.id === id ? { ...n, isRead: true } : n));
        this.unreadCount.update(c => Math.max(0, c - 1));
      })
    );
  }

  markAllAsRead(): Observable<MessageResponse> {
    return this.http.post<MessageResponse>(`${this.apiUrl}/read-all`, {}).pipe(
      tap(() => {
        this.notifications.update(list => list.map(n => ({ ...n, isRead: true })));
        this.unreadCount.set(0);
      })
    );
  }
}
