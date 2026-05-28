import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Observable, of } from 'rxjs';
import { NomineeRequestResponse, NomineeResponse } from '../models/platform.model';

@Injectable({
  providedIn: 'root'
})
export class NomineeService {
  private apiUrl = `${environment.apiUrl}/nominees`;

  private defaultMockRequests: NomineeRequestResponse[] = [
    {
      id: 201,
      userId: 2,
      userFullName: 'John Doe (Demo Owner)',
      userEmail: 'john@legacy.com',
      nomineeName: 'Jane Smith (Demo Nominee)',
      email: 'jane@legacy.com',
      phone: '+1 555 444 333',
      relationshipType: 'Child',
      nocFilePath: 'signed_noc_jane.pdf',
      status: 'APPROVED',
      remarks: undefined,
      createdAt: new Date(Date.now() - 3 * 24 * 60 * 60 * 1000).toISOString(),
      updatedAt: new Date(Date.now() - 3 * 24 * 60 * 60 * 1000).toISOString()
    },
    {
      id: 202,
      userId: 2,
      userFullName: 'John Doe (Demo Owner)',
      userEmail: 'john@legacy.com',
      nomineeName: 'Michael Jackson',
      email: 'michael@legacy.com',
      phone: '+1 777 222 111',
      relationshipType: 'Friend',
      nocFilePath: 'noc_doc_michael.pdf',
      status: 'PENDING',
      remarks: undefined,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
  ];

  constructor(private http: HttpClient) {}

  private getMockRequests(): NomineeRequestResponse[] {
    const cached = localStorage.getItem('mockNomineeRequests');
    if (cached) {
      return JSON.parse(cached);
    }
    localStorage.setItem('mockNomineeRequests', JSON.stringify(this.defaultMockRequests));
    return this.defaultMockRequests;
  }

  private saveMockRequests(requests: NomineeRequestResponse[]): void {
    localStorage.setItem('mockNomineeRequests', JSON.stringify(requests));
  }

  submitNomineeRequest(formData: FormData): Observable<NomineeRequestResponse> {
    if (localStorage.getItem('demoMode') === 'true') {
      const requests = this.getMockRequests();
      
      const newRequest: NomineeRequestResponse = {
        id: Math.floor(Math.random() * 1000) + 300,
        userId: 2,
        userFullName: 'John Doe (Demo Owner)',
        userEmail: 'john@legacy.com',
        nomineeName: formData.get('nomineeName') as string,
        email: formData.get('email') as string,
        phone: formData.get('phone') as string,
        relationshipType: formData.get('relationshipType') as string,
        nocFilePath: 'noc_uploaded_sandbox.pdf',
        status: 'PENDING',
        remarks: undefined,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      };
      
      requests.push(newRequest);
      this.saveMockRequests(requests);
      return of(newRequest);
    }
    return this.http.post<NomineeRequestResponse>(`${this.apiUrl}/request`, formData);
  }

  getMyRequests(): Observable<NomineeRequestResponse[]> {
    if (localStorage.getItem('demoMode') === 'true') {
      return of(this.getMockRequests().filter(r => r.userId === 2));
    }
    return this.http.get<NomineeRequestResponse[]>(`${this.apiUrl}/requests/my`);
  }

  getAllRequests(): Observable<NomineeRequestResponse[]> {
    if (localStorage.getItem('demoMode') === 'true') {
      return of(this.getMockRequests());
    }
    return this.http.get<NomineeRequestResponse[]>(`${this.apiUrl}/requests/all`);
  }

  approveRequest(requestId: number): Observable<NomineeRequestResponse> {
    if (localStorage.getItem('demoMode') === 'true') {
      const requests = this.getMockRequests();
      const index = requests.findIndex(r => r.id === requestId);
      if (index !== -1) {
        requests[index].status = 'APPROVED';
        requests[index].updatedAt = new Date().toISOString();
        this.saveMockRequests(requests);
        return of(requests[index]);
      }
    }
    return this.http.post<NomineeRequestResponse>(`${this.apiUrl}/requests/${requestId}/approve`, {});
  }

  rejectRequest(requestId: number, remarks: string): Observable<NomineeRequestResponse> {
    if (localStorage.getItem('demoMode') === 'true') {
      const requests = this.getMockRequests();
      const index = requests.findIndex(r => r.id === requestId);
      if (index !== -1) {
        requests[index].status = 'REJECTED';
        requests[index].remarks = remarks;
        requests[index].updatedAt = new Date().toISOString();
        this.saveMockRequests(requests);
        return of(requests[index]);
      }
    }
    return this.http.post<NomineeRequestResponse>(`${this.apiUrl}/requests/${requestId}/reject`, {}, {
      params: { remarks }
    });
  }

  getMyApprovedNominees(): Observable<NomineeResponse[]> {
    if (localStorage.getItem('demoMode') === 'true') {
      const approved = this.getMockRequests().filter(r => r.userId === 2 && r.status === 'APPROVED');
      return of(approved.map(a => ({
        id: a.id,
        userId: a.userId,
        userEmail: a.userEmail,
        nomineeName: a.nomineeName,
        email: a.email,
        phone: a.phone,
        relationshipType: a.relationshipType,
        nomineeStatus: a.status
      })));
    }
    return this.http.get<NomineeResponse[]>(`${this.apiUrl}/my`);
  }

  getMyNominations(): Observable<NomineeResponse[]> {
    if (localStorage.getItem('demoMode') === 'true') {
      // Mock cases where Jane (nominator 3) is a nominee for John (id 2) and Robert (id 4)
      return of([
        {
          id: 201,
          userId: 2,
          userEmail: 'john@legacy.com',
          nomineeName: 'Jane Smith (Demo Nominee)',
          email: 'jane@legacy.com',
          phone: '+1 555 444 333',
          relationshipType: 'Child',
          nomineeStatus: 'APPROVED'
        },
        {
          id: 401,
          userId: 4,
          userEmail: 'expired-user@legacy.com',
          nomineeName: 'Jane Smith (Demo Nominee)',
          email: 'jane@legacy.com',
          phone: '+1 555 444 333',
          relationshipType: 'Sibling',
          nomineeStatus: 'APPROVED'
        }
      ]);
    }
    return this.http.get<NomineeResponse[]>(`${this.apiUrl}/nominations`);
  }
}
