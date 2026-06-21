import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatGridListModule } from '@angular/material/grid-list';
import { MatSnackBar } from '@angular/material/snack-bar';
import { AccountService } from '../../../services/account.service';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-account-balance',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatGridListModule
  ],
  templateUrl: './account-balance.component.html',
  styleUrls: ['./account-balance.component.scss']
})
export class AccountBalanceComponent implements OnInit {
  balanceForm!: FormGroup;
  balance: any = null;
  isLoading = false;
  currentUser: any;

  constructor(
    private fb: FormBuilder,
    private accountService: AccountService,
    private authService: AuthService,
    private snackBar: MatSnackBar
  ) { }

  ngOnInit(): void {
    this.initializeForm();
    this.authService.currentUser.subscribe(user => {
      this.currentUser = user;
    });
  }

  initializeForm(): void {
    this.balanceForm = this.fb.group({
      accountNumber: ['', Validators.required]
    });
  }

  checkBalance(): void {
    if (this.balanceForm.invalid) {
      this.snackBar.open('Please enter account number', 'Close', { duration: 3000 });
      return;
    }

    this.isLoading = true;
    const accountNumber = this.balanceForm.get('accountNumber')?.value;

    this.accountService.checkBalance(accountNumber).subscribe({
      next: (response: any) => {
        this.isLoading = false;
        if (response.data) {
          this.balance = response.data;
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.snackBar.open('Error retrieving balance', 'Close', { duration: 3000 });
      }
    });
  }

  addFunds(): void {
    // Navigate to add funds form or show dialog
    this.snackBar.open('Add funds feature coming soon!', 'Close', { duration: 3000 });
  }
}
