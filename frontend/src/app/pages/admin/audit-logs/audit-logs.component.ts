import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuditService } from '../../../core/services/audit.service';
import { ToastrService } from 'ngx-toastr';
import { AuditLog } from '../../../core/models/platform.model';

@Component({
  selector: 'app-audit-logs',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './audit-logs.component.html',
  styles: []
})
export class AuditLogsComponent implements OnInit {
  auditService = inject(AuditService);
  toastr = inject(ToastrService);
  Math = Math;

  auditLogs = signal<AuditLog[]>([]);
  isLoading = signal<boolean>(false);

  searchQuery = signal<string>('');
  selectedRole = signal<string>('ALL');
  selectedAction = signal<string>('ALL');

  currentPage = signal<number>(1);
  pageSize = signal<number>(10);

  actionTypes = signal<string[]>([]);

  ngOnInit(): void {
    this.loadAuditLogs();
  }

  loadAuditLogs(): void {
    this.isLoading.set(true);
    this.auditService.getAuditLogs().subscribe({
      next: (data) => {
        const sorted = data.sort((a, b) => new Date(b.timestamp).getTime() - new Date(a.timestamp).getTime());
        this.auditLogs.set(sorted);
        
        const actions = Array.from(new Set(data.map(l => l.actionPerformed))).sort();
        this.actionTypes.set(actions);
        
        this.isLoading.set(false);
      },
      error: () => {
        this.toastr.error('Failed to load system audit logs.', 'Error');
        this.isLoading.set(false);
      }
    });
  }

  getFilteredLogs(): AuditLog[] {
    const query = this.searchQuery().toLowerCase().trim();
    const role = this.selectedRole();
    const action = this.selectedAction();

    return this.auditLogs().filter(l => {
      const matchesSearch = l.actionPerformed.toLowerCase().includes(query) ||
                            (l.remarks && l.remarks.toLowerCase().includes(query)) ||
                            (l.ipAddress && l.ipAddress.includes(query)) ||
                            (l.actorId && l.actorId.toString().includes(query));
                            
      const matchesRole = role === 'ALL' || l.actorRole === role;
      const matchesAction = action === 'ALL' || l.actionPerformed === action;

      return matchesSearch && matchesRole && matchesAction;
    });
  }

  getPaginatedLogs(): AuditLog[] {
    const filtered = this.getFilteredLogs();
    const startIndex = (this.currentPage() - 1) * this.pageSize();
    return filtered.slice(startIndex, startIndex + this.pageSize());
  }

  getTotalPages(): number {
    return Math.ceil(this.getFilteredLogs().length / this.pageSize()) || 1;
  }

  nextPage(): void {
    if (this.currentPage() < this.getTotalPages()) {
      this.currentPage.update(p => p + 1);
    }
  }

  prevPage(): void {
    if (this.currentPage() > 1) {
      this.currentPage.update(p => p - 1);
    }
  }

  resetPagination(): void {
    this.currentPage.set(1);
  }
}
