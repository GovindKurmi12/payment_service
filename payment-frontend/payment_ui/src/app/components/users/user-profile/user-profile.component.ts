import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSnackBar } from '@angular/material/snack-bar';
import { UserService } from '../../../services/user.service';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-user-profile',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatListModule
  ],
  templateUrl: './user-profile.component.html',
  styleUrls: ['./user-profile.component.scss']
})
export class UserProfileComponent implements OnInit {
  profileForm!: FormGroup;
  userProfile: any = null;
  isLoading = false;
  isEditing = false;
  currentUser: any;

  constructor(
    private fb: FormBuilder,
    private userService: UserService,
    private authService: AuthService,
    private snackBar: MatSnackBar
  ) { }

  ngOnInit(): void {
    this.initializeForm();
    this.authService.currentUser.subscribe(user => {
      this.currentUser = user;
      if (this.currentUser) {
        this.loadUserProfile();
      }
    });
  }

  initializeForm(): void {
    this.profileForm = this.fb.group({
      userId: ['', Validators.required],
      name: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      phone: ['']
    });
  }

  loadUserProfile(): void {
    if (!this.currentUser) return;

    this.isLoading = true;
    this.userService.getUser(this.currentUser.userId).subscribe({
      next: (response: any) => {
        this.isLoading = false;
        if (response.data) {
          this.userProfile = response.data;
          this.profileForm.patchValue(response.data);
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.snackBar.open('Error loading profile', 'Close', { duration: 3000 });
      }
    });
  }

  toggleEdit(): void {
    this.isEditing = !this.isEditing;
    if (!this.isEditing) {
      this.loadUserProfile();
    }
  }

  saveProfile(): void {
    if (this.profileForm.invalid) {
      this.snackBar.open('Please fill in all required fields', 'Close', { duration: 3000 });
      return;
    }

    // In a real app, you would call an update service
    this.snackBar.open('Profile updated successfully!', 'Close', { duration: 3000 });
    this.isEditing = false;
  }

  changePassword(): void {
    this.snackBar.open('Change password feature coming soon!', 'Close', { duration: 3000 });
  }

  enable2FA(): void {
    this.snackBar.open('2FA setup feature coming soon!', 'Close', { duration: 3000 });
  }
}
