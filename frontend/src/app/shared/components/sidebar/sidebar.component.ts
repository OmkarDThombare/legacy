import { Component, inject, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

interface MenuItem {
  label: string;
  route: string;
  icon: string;
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './sidebar.component.html',
  styles: []
})
export class SidebarComponent {
  authService = inject(AuthService);

  menuItems = computed<MenuItem[]>(() => {
    const role = this.authService.currentUserRole();
    const items: MenuItem[] = [
      { label: 'Dashboard', route: '/dashboard', icon: 'fa-chart-pie' }
    ];

    if (role === 'ROLE_USER' || role === 'ROLE_NOMINEE') {
      items.push(
        { label: 'Asset Vault', route: '/assets', icon: 'fa-vault' },
        { label: 'Nominees', route: '/nominees', icon: 'fa-users-between-lines' },
        { label: 'Succession Claims', route: '/succession', icon: 'fa-file-shield' }
      );
    } else if (role === 'ROLE_ADMIN') {
      items.push(
        { label: 'System Users', route: '/admin/users', icon: 'fa-users' },
        { label: 'Nominee Approvals', route: '/nominees', icon: 'fa-user-check' },
        { label: 'Succession Claims', route: '/succession', icon: 'fa-file-shield' },
        { label: 'Audit Logs', route: '/admin/audit', icon: 'fa-receipt' }
      );
    }

    items.push({ label: 'Notifications', route: '/notifications', icon: 'fa-bell' });
    return items;
  });
}
