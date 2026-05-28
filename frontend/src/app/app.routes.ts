import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';
import { DashboardLayoutComponent } from './layouts/dashboard-layout/dashboard-layout.component';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./pages/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./pages/auth/register/register.component').then(m => m.RegisterComponent)
  },
  {
    path: '',
    component: DashboardLayoutComponent,
    canActivate: [authGuard],
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        loadComponent: () => import('./pages/dashboard/dashboard.component').then(m => m.DashboardComponent)
      },
      {
        path: 'assets',
        loadComponent: () => import('./pages/assets/asset-vault/asset-vault.component').then(m => m.AssetVaultComponent),
        canActivate: [roleGuard],
        data: { roles: ['ROLE_USER', 'ROLE_NOMINEE'] }
      },
      {
        path: 'nominees',
        loadComponent: () => import('./pages/nominees/nominees/nominees.component').then(m => m.NomineesComponent),
        canActivate: [roleGuard],
        data: { roles: ['ROLE_USER', 'ROLE_NOMINEE', 'ROLE_ADMIN'] }
      },
      {
        path: 'succession',
        loadComponent: () => import('./pages/succession/succession-dashboard/succession-dashboard.component').then(m => m.SuccessionDashboardComponent),
        canActivate: [roleGuard],
        data: { roles: ['ROLE_USER', 'ROLE_NOMINEE', 'ROLE_ADMIN'] }
      },
      {
        path: 'notifications',
        loadComponent: () => import('./pages/notifications/notifications/notifications.component').then(m => m.NotificationsComponent)
      },
      {
        path: 'admin/users',
        loadComponent: () => import('./pages/admin/users/users.component').then(m => m.UsersComponent),
        canActivate: [roleGuard],
        data: { roles: ['ROLE_ADMIN'] }
      },
      {
        path: 'admin/audit',
        loadComponent: () => import('./pages/admin/audit-logs/audit-logs.component').then(m => m.AuditLogsComponent),
        canActivate: [roleGuard],
        data: { roles: ['ROLE_ADMIN'] }
      }
    ]
  },
  {
    path: '**',
    redirectTo: 'login'
  }
];
