import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { ToastrService } from 'ngx-toastr';

export const roleGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const toastr = inject(ToastrService);

  const allowedRoles = route.data?.['roles'] as string[];
  const userRole = authService.currentUserRole();

  if (authService.isAuthenticated() && userRole && allowedRoles.includes(userRole)) {
    return true;
  }

  toastr.warning('Access denied. Insufficient permissions.', 'Unauthorized');
  
  if (authService.isAuthenticated()) {
    router.navigate(['/dashboard']);
  } else {
    router.navigate(['/login']);
  }
  return false;
};
