import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register.component.html',
  styles: []
})
export class RegisterComponent {
  registerForm: FormGroup;
  isLoading = signal<boolean>(false);
  showPassword = signal<boolean>(false);

  rolesList = [
    { value: 'ROLE_USER', label: 'User (Asset Owner)' },
    { value: 'ROLE_NOMINEE', label: 'Nominee (Successor)' },
    { value: 'ROLE_ADMIN', label: 'Administrator' }
  ];

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private toastr: ToastrService
  ) {
    this.registerForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      fullName: ['', [Validators.required]],
      phoneNumber: [''],
      dob: [''],
      address: [''],
      heartbeatInterval: [180, [Validators.min(1)]],
      gracePeriod: [30, [Validators.min(1)]],
      role: ['ROLE_USER', [Validators.required]]
    });
  }

  onSubmit() {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    this.isLoading.set(true);
    this.authService.register(this.registerForm.value).subscribe({
      next: (response) => {
        this.isLoading.set(false);
        this.toastr.success('Registration successful! Please login.', 'Success');
        this.router.navigate(['/login']);
      },
      error: (err) => {
        this.isLoading.set(false);
        const errMsg = err.error?.message || 'Registration failed. Try again.';
        this.toastr.error(errMsg, 'Error');
      }
    });
  }

  togglePasswordVisibility() {
    this.showPassword.update(val => !val);
  }
}
