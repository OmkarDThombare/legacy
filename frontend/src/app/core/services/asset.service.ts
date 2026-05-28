import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Observable, of } from 'rxjs';
import { AssetResponse, MessageResponse } from '../models/platform.model';

@Injectable({
  providedIn: 'root'
})
export class AssetService {
  private apiUrl = `${environment.apiUrl}/assets`;

  private defaultMockAssets: AssetResponse[] = [
    {
      id: 101,
      userId: 2,
      assetTitle: 'Google Master Password',
      assetCategory: 'Credentials',
      description: 'Primary recovery password for my google account.',
      sensitiveData: 'GooglePass123!_vault',
      actionType: 'TRANSFER',
      filePath: undefined,
      nomineeId: 3,
      nomineeName: 'Jane Smith (Demo Nominee)',
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    },
    {
      id: 102,
      userId: 2,
      assetTitle: 'Bitcoin Cold Wallet Seed',
      assetCategory: 'Crypto Wallet',
      description: 'Ledger hardware wallet backup seed words.',
      sensitiveData: 'apple banana cherry dog elephant fox grape hotel iris jacket king lemon',
      actionType: 'TRANSFER',
      filePath: undefined,
      nomineeId: 3,
      nomineeName: 'Jane Smith (Demo Nominee)',
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    },
    {
      id: 103,
      userId: 2,
      assetTitle: 'Bank of America online PIN',
      assetCategory: 'Financial Account',
      description: 'Security PIN codes for web banking transfers.',
      sensitiveData: 'BoFA_PIN_7721#',
      actionType: 'DELETE',
      filePath: undefined,
      nomineeId: undefined,
      nomineeName: undefined,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
  ];

  constructor(private http: HttpClient) {}

  private getMockAssets(): AssetResponse[] {
    const cached = localStorage.getItem('mockAssets');
    if (cached) {
      return JSON.parse(cached);
    }
    localStorage.setItem('mockAssets', JSON.stringify(this.defaultMockAssets));
    return this.defaultMockAssets;
  }

  private saveMockAssets(assets: AssetResponse[]): void {
    localStorage.setItem('mockAssets', JSON.stringify(assets));
  }

  createAsset(formData: FormData): Observable<AssetResponse> {
    if (localStorage.getItem('demoMode') === 'true') {
      const assets = this.getMockAssets();
      
      const nomineeIdStr = formData.get('nomineeId') as string;
      const nomineeId = nomineeIdStr ? parseInt(nomineeIdStr) : undefined;
      
      const newAsset: AssetResponse = {
        id: Math.floor(Math.random() * 1000) + 200,
        userId: 2,
        assetTitle: formData.get('assetTitle') as string,
        assetCategory: formData.get('assetCategory') as string,
        description: formData.get('description') as string || undefined,
        sensitiveData: formData.get('sensitiveData') as string,
        actionType: formData.get('actionType') as string,
        filePath: formData.get('assetFile') ? 'mock_attached_file.pdf' : undefined,
        nomineeId: nomineeId,
        nomineeName: nomineeId === 3 ? 'Jane Smith (Demo Nominee)' : nomineeId ? 'Nominee #' + nomineeId : undefined,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      };
      
      assets.push(newAsset);
      this.saveMockAssets(assets);
      return of(newAsset);
    }
    return this.http.post<AssetResponse>(this.apiUrl, formData);
  }

  updateAsset(id: number, formData: FormData): Observable<AssetResponse> {
    if (localStorage.getItem('demoMode') === 'true') {
      const assets = this.getMockAssets();
      const index = assets.findIndex(a => a.id === id);
      
      if (index !== -1) {
        const nomineeIdStr = formData.get('nomineeId') as string;
        const nomineeId = nomineeIdStr ? parseInt(nomineeIdStr) : undefined;
        
        assets[index] = {
          ...assets[index],
          assetTitle: formData.get('assetTitle') as string,
          assetCategory: formData.get('assetCategory') as string,
          description: formData.get('description') as string || undefined,
          sensitiveData: formData.get('sensitiveData') as string,
          actionType: formData.get('actionType') as string,
          nomineeId: nomineeId,
          nomineeName: nomineeId === 3 ? 'Jane Smith (Demo Nominee)' : nomineeId ? 'Nominee #' + nomineeId : undefined,
          updatedAt: new Date().toISOString()
        };
        
        if (formData.get('assetFile')) {
          assets[index].filePath = 'updated_file.pdf';
        }
        
        this.saveMockAssets(assets);
        return of(assets[index]);
      }
    }
    return this.http.put<AssetResponse>(`${this.apiUrl}/${id}`, formData);
  }

  deleteAsset(id: number): Observable<MessageResponse> {
    if (localStorage.getItem('demoMode') === 'true') {
      let assets = this.getMockAssets();
      assets = assets.filter(a => a.id !== id);
      this.saveMockAssets(assets);
      return of({ message: 'Asset deleted successfully from sandbox vault.' });
    }
    return this.http.delete<MessageResponse>(`${this.apiUrl}/${id}`);
  }

  getAsset(id: number): Observable<AssetResponse> {
    if (localStorage.getItem('demoMode') === 'true') {
      const assets = this.getMockAssets();
      const asset = assets.find(a => a.id === id) || this.defaultMockAssets[0];
      return of(asset);
    }
    return this.http.get<AssetResponse>(`${this.apiUrl}/${id}`);
  }

  getMyAssets(): Observable<AssetResponse[]> {
    if (localStorage.getItem('demoMode') === 'true') {
      return of(this.getMockAssets());
    }
    return this.http.get<AssetResponse[]>(`${this.apiUrl}/my`);
  }

  getAssignedAssets(): Observable<AssetResponse[]> {
    if (localStorage.getItem('demoMode') === 'true') {
      // Mock released assets visible to nominee (Jane)
      return of([
        {
          id: 901,
          userId: 4,
          assetTitle: 'Robert Expired Account Password',
          assetCategory: 'Credentials',
          description: 'Credentials released for Robert Miller account.',
          sensitiveData: 'RobPasswordPass9912!',
          actionType: 'TRANSFER',
          filePath: 'release_instruction.pdf',
          nomineeId: 3,
          nomineeName: 'Jane Smith (Demo Nominee)',
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString()
        }
      ]);
    }
    return this.http.get<AssetResponse[]>(`${this.apiUrl}/assigned`);
  }
}
