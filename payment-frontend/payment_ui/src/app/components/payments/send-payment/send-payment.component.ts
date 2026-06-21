import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBarModule, MatSnackBar } from '@angular/material/snack-bar';
import { MatSelectModule } from '@angular/material/select';
import { PaymentService } from '../../../services/payment.service';
import { AuthService } from '../../../services/auth.service';
import { AccountService } from '../../../services/account.service';

@Component({
  selector: 'app-send-payment',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
    MatSelectModule
  ],
  templateUrl: './send-payment.component.html',
  styleUrls: ['./send-payment.component.scss']
})
export class SendPaymentComponent implements OnInit {
  paymentForm!: FormGroup;
  isLoading = false;
  currentUser: any;
  accountBalance = 0;
  showAdvanced = false;

  paymentMethods = [
    { value: 'instant', label: 'Instant Transfer (Free)' },
    { value: 'scheduled', label: 'Scheduled Transfer' },
    { value: 'recurring', label: 'Recurring Payment' }
  ];

  constructor(
    private fb: FormBuilder,
    private paymentService: PaymentService,
    private authService: AuthService,
    private accountService: AccountService,
    private snackBar: MatSnackBar
  ) { }

  ngOnInit(): void {
    this.initializeForm();
    this.authService.currentUser.subscribe(user => {
      this.currentUser = user;
      if (this.currentUser && this.paymentForm) {
        this.paymentForm.patchValue({ userId: this.currentUser.userId });
      }
    });
  }

  initializeForm(): void {
    this.paymentForm = this.fb.group({
      userId: ['', Validators.required],
      accountNumber: ['', Validators.required],
      recipientAccount: ['', Validators.required],
      amount: ['', [Validators.required, Validators.min(0.01)]],
      description: [''],
      paymentMethod: ['instant']
    });
  }

  checkBalance(): void {
    const accountNumber = this.paymentForm.get('accountNumber')?.value;
    if (accountNumber) {
      this.accountService.checkBalance(accountNumber).subscribe({
        next: (response: any) => {
          if (response.data) {
            this.accountBalance = response.data.balance;
            this.snackBar.open(`Balance: ${response.data.balance}`, 'Close', { duration: 3000 });
          }
        },
        error: (err) => {
          this.snackBar.open('Error retrieving balance', 'Close', { duration: 3000 });
        }
      });
    }
  }

  submitPayment(): void {
    if (this.paymentForm.invalid) {
      this.snackBar.open('Please fill in all required fields', 'Close', { duration: 3000 });
      return;
    }

    const amount = this.paymentForm.get('amount')?.value;
    if (amount > this.accountBalance) {
      this.snackBar.open('Insufficient balance', 'Close', { duration: 3000 });
      return;
    }

    this.isLoading = true;
    const paymentData = this.paymentForm.getRawValue();

    this.paymentService.createPayment(paymentData).subscribe({
      next: (response: any) => {
        this.isLoading = false;
        if (response.success) {
          this.snackBar.open('Payment sent successfully!', 'Close', { duration: 5000 });
          this.paymentForm.reset();
          this.paymentForm.patchValue({ userId: this.currentUser.userId });
        }
      },
      error: (err) => {
        this.isLoading = false;
        const errorMsg = err.error?.message || 'Error sending payment';
        this.snackBar.open(errorMsg, 'Close', { duration: 5000 });
      }
    });
  }

  toggleAdvanced(): void {
    this.showAdvanced = !this.showAdvanced;
  }

  hasError(fieldName: string, errorType: string): boolean {
    const field = this.paymentForm.get(fieldName);
    return !!(field && field.hasError(errorType) && (field.dirty || field.touched));
  }
}
