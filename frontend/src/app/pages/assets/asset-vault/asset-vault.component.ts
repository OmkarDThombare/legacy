import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { AssetService } from '../../../core/services/asset.service';
import { NomineeService } from '../../../core/services/nominee.service';
import { ToastrService } from 'ngx-toastr';
import { AssetResponse, NomineeResponse } from '../../../core/models/platform.model';

@Component({
  selector: 'app-asset-vault',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './asset-vault.component.html',
  styles: []
})
export class AssetVaultComponent implements OnInit {
  assetService = inject(AssetService);
  nomineeService = inject(NomineeService);
  fb = inject(FormBuilder);
  toastr = inject(ToastrService);

  assets = signal<AssetResponse[]>([]);
  approvedNominees = signal<NomineeResponse[]>([]);
  
  searchQuery = signal<string>('');
  selectedCategory = signal<string>('ALL');
  
  showFormModal = signal<boolean>(false);
  isEditMode = signal<boolean>(false);
  selectedAssetId = signal<number | null>(null);
  isLoading = signal<boolean>(false);
  
  revealedCredentials = signal<{ [key: number]: boolean }>({});

  assetForm: FormGroup;
  selectedFile: File | null = null;

  categories = ['Credentials', 'Crypto Wallet', 'Secure Note', 'Financial Account', 'Other'];

  constructor() {
    this.assetForm = this.fb.group({
      assetTitle: ['', [Validators.required, Validators.maxLength(100)]],
      assetCategory: ['Credentials', [Validators.required]],
      description: [''],
      sensitiveData: ['', [Validators.required]],
      actionType: ['TRANSFER', [Validators.required]],
      nomineeId: [null]
    });
  }

  ngOnInit(): void {
    this.loadAssets();
    this.loadNominees();
  }

  loadAssets(): void {
    this.isLoading.set(true);
    this.assetService.getMyAssets().subscribe({
      next: (data) => {
        this.assets.set(data);
        this.isLoading.set(false);
      },
      error: () => {
        this.toastr.error('Failed to load assets from vault.', 'Error');
        this.isLoading.set(false);
      }
    });
  }

  loadNominees(): void {
    this.nomineeService.getMyApprovedNominees().subscribe({
      next: (data) => this.approvedNominees.set(data)
    });
  }

  getFilteredAssets(): AssetResponse[] {
    const query = this.searchQuery().toLowerCase().trim();
    const cat = this.selectedCategory();
    
    return this.assets().filter(a => {
      const matchesSearch = a.assetTitle.toLowerCase().includes(query) || 
                            (a.description && a.description.toLowerCase().includes(query)) ||
                            a.assetCategory.toLowerCase().includes(query);
      const matchesCategory = cat === 'ALL' || a.assetCategory === cat;
      return matchesSearch && matchesCategory;
    });
  }

  openAddModal(): void {
    this.isEditMode.set(false);
    this.selectedAssetId.set(null);
    this.selectedFile = null;
    this.assetForm.reset({
      assetCategory: 'Credentials',
      actionType: 'TRANSFER',
      nomineeId: null
    });
    this.showFormModal.set(true);
  }

  openEditModal(asset: AssetResponse): void {
    this.isEditMode.set(true);
    this.selectedAssetId.set(asset.id);
    this.selectedFile = null;
    this.assetForm.patchValue({
      assetTitle: asset.assetTitle,
      assetCategory: asset.assetCategory,
      description: asset.description,
      sensitiveData: asset.sensitiveData,
      actionType: asset.actionType,
      nomineeId: asset.nomineeId
    });
    this.showFormModal.set(true);
  }

  closeModal(): void {
    this.showFormModal.set(false);
  }

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file) {
      this.selectedFile = file;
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

  onSubmit(): void {
    if (this.assetForm.invalid) {
      this.assetForm.markAllAsTouched();
      return;
    }

    const formValues = this.assetForm.value;
    const formData = new FormData();
    formData.append('assetTitle', formValues.assetTitle);
    formData.append('assetCategory', formValues.assetCategory);
    formData.append('sensitiveData', formValues.sensitiveData);
    formData.append('actionType', formValues.actionType);
    
    if (formValues.description) {
      formData.append('description', formValues.description);
    }
    
    if (formValues.nomineeId) {
      formData.append('nomineeId', formValues.nomineeId.toString());
    }

    if (this.selectedFile) {
      formData.append('assetFile', this.selectedFile);
    }

    this.isLoading.set(true);

    if (this.isEditMode()) {
      const assetId = this.selectedAssetId()!;
      this.assetService.updateAsset(assetId, formData).subscribe({
        next: () => {
          this.toastr.success('Asset updated in vault successfully.', 'Vault Updated');
          this.loadAssets();
          this.closeModal();
        },
        error: (err) => {
          this.toastr.error(err.error?.message || 'Failed to update asset.', 'Error');
          this.isLoading.set(false);
        }
      });
    } else {
      this.assetService.createAsset(formData).subscribe({
        next: () => {
          this.toastr.success('New asset stored securely in vault.', 'Vault Safe');
          this.loadAssets();
          this.closeModal();
        },
        error: (err) => {
          this.toastr.error(err.error?.message || 'Failed to create asset.', 'Error');
          this.isLoading.set(false);
        }
      });
    }
  }

  deleteAsset(id: number): void {
    if (confirm('Are you sure you want to permanently delete this asset from your vault?')) {
      this.assetService.deleteAsset(id).subscribe({
        next: (res) => {
          this.toastr.success(res.message, 'Asset Removed');
          this.loadAssets();
        },
        error: (err) => {
          this.toastr.error(err.error?.message || 'Failed to delete asset.', 'Error');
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
