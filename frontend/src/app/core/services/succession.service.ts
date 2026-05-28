import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Observable } from 'rxjs';
import { DeathVerificationRequestResponse, VoteResponse, SuccessionLog } from '../models/platform.model';

@Injectable({
  providedIn: 'root'
})
export class SuccessionService {
  private apiUrl = `${environment.apiUrl}/succession`;

  constructor(private http: HttpClient) {}

  submitClaim(deceasedUserId: number, deathCert: File): Observable<DeathVerificationRequestResponse> {
    const formData = new FormData();
    formData.append('deceasedUserId', deceasedUserId.toString());
    formData.append('deathCert', deathCert);
    return this.http.post<DeathVerificationRequestResponse>(`${this.apiUrl}/claim`, formData);
  }

  voteOnClaim(requestId: number, vote: string, comments?: string): Observable<DeathVerificationRequestResponse> {
    const body = { vote, comments };
    return this.http.post<DeathVerificationRequestResponse>(`${this.apiUrl}/claims/${requestId}/vote`, body);
  }

  approveClaim(requestId: number): Observable<DeathVerificationRequestResponse> {
    return this.http.post<DeathVerificationRequestResponse>(`${this.apiUrl}/claims/${requestId}/approve`, {});
  }

  rejectClaim(requestId: number): Observable<DeathVerificationRequestResponse> {
    return this.http.post<DeathVerificationRequestResponse>(`${this.apiUrl}/claims/${requestId}/reject`, {});
  }

  getAllClaims(): Observable<DeathVerificationRequestResponse[]> {
    return this.http.get<DeathVerificationRequestResponse[]>(`${this.apiUrl}/claims`);
  }

  getClaim(claimId: number): Observable<DeathVerificationRequestResponse> {
    return this.http.get<DeathVerificationRequestResponse>(`${this.apiUrl}/claims/${claimId}`);
  }

  getVotes(claimId: number): Observable<VoteResponse[]> {
    return this.http.get<VoteResponse[]>(`${this.apiUrl}/claims/${claimId}/votes`);
  }

  getSuccessionLogs(): Observable<SuccessionLog[]> {
    return this.http.get<SuccessionLog[]>(`${this.apiUrl}/logs`);
  }
}
