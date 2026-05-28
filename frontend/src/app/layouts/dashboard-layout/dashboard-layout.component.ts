import { Component, inject, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { NavbarComponent } from '../../shared/components/navbar/navbar.component';
import { SidebarComponent } from '../../shared/components/sidebar/sidebar.component';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-dashboard-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive, NavbarComponent, SidebarComponent],
  templateUrl: './dashboard-layout.component.html',
  styles: []
})
export class DashboardLayoutComponent {
  authService = inject(AuthService);

  mobileRoleLink = computed(() => {
    const role = this.authService.currentUserRole();
    if (role === 'ROLE_USER') {
      return { route: '/assets', label: 'Vault', icon: 'fa-vault' };
    } else {
      return { route: '/succession', label: 'Claims', icon: 'fa-file-shield' };
    }
  });
}
