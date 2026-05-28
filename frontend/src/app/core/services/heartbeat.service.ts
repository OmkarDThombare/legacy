import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import { MessageResponse, HeartbeatLog } from '../models/platform.model';

@Injectable({
  providedIn: 'root'
})
export class HeartbeatService {
  private apiUrl = `${environment.apiUrl}/heartbeat`;

  constructor(private http: HttpClient) {}

  triggerHeartbeat(): Observable<MessageResponse> {
    return this.http.post<MessageResponse>(`${this.apiUrl}/trigger`, {});
  }

  getHeartbeatLogs(): Observable<HeartbeatLog[]> {
    return this.http.get<HeartbeatLog[]>(`${this.apiUrl}/logs`);
  }
}
