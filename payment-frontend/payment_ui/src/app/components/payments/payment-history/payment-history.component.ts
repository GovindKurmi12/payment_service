import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatSelectModule } from '@angular/material/select';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar } from '@angular/material/snack-bar';
import { PaymentService } from '../../../services/payment.service';
import { AuthService } from '../../../services/auth.service';
import any = jasmine.any;

@Component({
  selector: 'app-payment-history',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatTableModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatFormFieldModule,
    MatInputModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatSelectModule,
    MatPaginatorModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './payment-history.component.html',
  styleUrls: ['./payment-history.component.scss']
})
export class PaymentHistoryComponent implements OnInit {
  displayedColumns: string[] = ['date', 'id', 'recipient', 'amount', 'status', 'actions'];
  payments: any[] = [];
  filteredPayments: any[] = [];
  filterForm!: FormGroup;
  currentUser: any;
  isLoading = false;
  totalCount = 0;
  pageSize = 10;
  currentPage = 0;

  statusOptions = [
    { value: '', label: 'All Status' },
    { value: 'PENDING', label: 'Pending' },
    { value: 'COMPLETED', label: 'Completed' },
    { value: 'FAILED', label: 'Failed' },
    { value: 'REFUNDED', label: 'Refunded' }
  ];

  constructor(
    private fb: FormBuilder,
    private paymentService: PaymentService,
    private authService: AuthService,
    private snackBar: MatSnackBar
  ) { }

  ngOnInit(): void {
    this.initializeForm();
    this.authService.currentUser.subscribe(user => {
      this.currentUser = user;
      if (this.currentUser) {
        this.loadPayments();
      }
    });
  }

  initializeForm(): void {
    this.filterForm = this.fb.group({
      status: [''],
      minAmount: [''],
      maxAmount: [],
      fromDate: [],
      toDate: []
    });

    this.filterForm.valueChanges.subscribe(() => {
      this.currentPage = 0;
      this.loadPayments();
    });
  }

  loadPayments(): void {
    if (!this.currentUser) return;

    this.isLoading = true;
    const filters = this.filterForm.getRawValue();
    const searchRequest = {
      userId: this.currentUser.userId,
      status: filters.status || undefined,
      minAmount: filters.minAmount || undefined,
      maxAmount: filters.maxAmount || undefined,
      fromDate: filters.fromDate || undefined,
      toDate: filters.toDate || undefined,
      page: this.currentPage,
      pageSize: this.pageSize
    };

    this.paymentService.searchPayments(searchRequest).subscribe({
      next: (response: any) => {
        this.isLoading = false;
        if (response.data) {
          this.payments = response.data.payments || [];
          this.totalCount = response.data.totalCount || 0;
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.snackBar.open('Error loading payments', 'Close', { duration: 3000 });
      }
    });
  }

  onPageChange(event: PageEvent): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadPayments();
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'COMPLETED':
        return 'status-completed';
      case 'PENDING':
        return 'status-pending';
      case 'FAILED':
        return 'status-failed';
      case 'REFUNDED':
        return 'status-refunded';
      default:
        return '';
    }
  }

  viewDetails(payment: any): void {
    this.paymentService.getAuditTrail(payment.transactionId).subscribe({
      next: (response: any) => {
        console.log('Audit trail:', response.data);
        this.snackBar.open('Audit trail loaded', 'Close', { duration: 2000 });
      },
      error: (err) => {
        this.snackBar.open('Error loading audit trail', 'Close', { duration: 3000 });
      }
    });
  }

  retryPayment(payment: any): void {
    if (payment.status === 'FAILED') {
      this.paymentService.retryPayment(payment.transactionId).subscribe({
        next: (response: any) => {
          if (response.success) {
            this.snackBar.open('Payment retry initiated', 'Close', { duration: 3000 });
            this.loadPayments();
          }
        },
        error: (err) => {
          this.snackBar.open('Error retrying payment', 'Close', { duration: 3000 });
        }
      });
    }
  }

  refundPayment(payment: any): void {
    if (confirm('Are you sure you want to refund this payment?')) {
      this.paymentService.refundPayment(payment.transactionId).subscribe({
        next: (response: any) => {
          if (response.success) {
            this.snackBar.open('Payment refunded successfully', 'Close', { duration: 3000 });
            this.loadPayments();
          }
        },
        error: (err) => {
          this.snackBar.open('Error refunding payment', 'Close', { duration: 3000 });
        }
      });
    }
  }

  reset(): void {
    this.filterForm.reset();
    this.currentPage = 0;
  }
}
  displayedColumns: string[] = ['date', 'id', 'recipient', 'amount', 'status', 'actions'];
  payments: any[] = [];
  filteredPayments: any[] = [];
  filterForm!: FormGroup;
  currentUser: any;
  isLoading = false;
  totalCount = 0;
  pageSize = 10;
  currentPage = 0;

  statusOptions = [
    { value: '', label: 'All Status' },
    { value: 'PENDING', label: 'Pending' },
    { value: 'COMPLETED', label: 'Completed' },
    { value: 'FAILED', label: 'Failed' },
    { value: 'REFUNDED', label: 'Refunded' }
  ];

  constructor(
    private fb: FormBuilder,
    private paymentService: PaymentService,
    private authService: AuthService,
    private snackBar: MatSnackBar
  ) { }

  ngOnInit(): void {
    this.initializeForm();
    this.authService.currentUser.subscribe(user => {
      this.currentUser = user;
      if (this.currentUser) {
        this.loadPayments();
      }
    });
  }

  initializeForm(): void {
    this.filterForm = this.fb.group({
      status: [''],
      minAmount: [''],
      maxAmount: [],
      fromDate: [],
      toDate: []
    });

    this.filterForm.valueChanges.subscribe(() => {
      this.currentPage = 0;
      this.loadPayments();
    });
  }

  loadPayments(): void {
    if (!this.currentUser) return;

    this.isLoading = true;
    const filters = this.filterForm.getRawValue();
    const searchRequest = {
      userId: this.currentUser.userId,
      status: filters.status || undefined,
      minAmount: filters.minAmount || undefined,
      maxAmount: filters.maxAmount || undefined,
      fromDate: filters.fromDate || undefined,
      toDate: filters.toDate || undefined,
      page: this.currentPage,
      pageSize: this.pageSize
    };

    this.paymentService.searchPayments(searchRequest).subscribe({
      next: (response: any) => {
        this.isLoading = false;
        if (response.data) {
          this.payments = response.data.payments || [];
          this.totalCount = response.data.totalCount || 0;
        }
      },
      error: (err) => {
        this.isLoading = false;
        this.snackBar.open('Error loading payments', 'Close', { duration: 3000 });
      }
    });
  }

  onPageChange(event: PageEvent): void {
    this.currentPage = event.pageIndex;
    this.pageSize = event.pageSize;
    this.loadPayments();
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'COMPLETED':
        return 'status-completed';
      case 'PENDING':
        return 'status-pending';
      case 'FAILED':
        return 'status-failed';
      case 'REFUNDED':
        return 'status-refunded';
      default:
        return '';
    }
  }

  viewDetails(payment: any): void {
    this.paymentService.getAuditTrail(payment.transactionId).subscribe({
      next: (response: any) => {
        console.log('Audit trail:', response.data);
        this.snackBar.open('Audit trail loaded', 'Close', { duration: 2000 });
      },
      error: (err) => {
        this.snackBar.open('Error loading audit trail', 'Close', { duration: 3000 });
      }
    });
  }

  retryPayment(payment: any): void {
    if (payment.status === 'FAILED') {
      this.paymentService.retryPayment(payment.transactionId).subscribe({
        next: (response: any) => {
          if (response.success) {
            this.snackBar.open('Payment retry initiated', 'Close', { duration: 3000 });
            this.loadPayments();
          }
        },
        error: (err) => {
          this.snackBar.open('Error retrying payment', 'Close', { duration: 3000 });
        }
      });
    }
  }

  refundPayment(payment: any): void {
    if (confirm('Are you sure you want to refund this payment?')) {
      this.paymentService.refundPayment(payment.transactionId).subscribe({
        next: (response: any) => {
          if (response.success) {
            this.snackBar.open('Payment refunded successfully', 'Close', { duration: 3000 });
            this.loadPayments();
          }
        },
        error: (err) => {
          this.snackBar.open('Error refunding payment', 'Close', { duration: 3000 });
        }
      });
    }
  }

  reset(): void {
    this.filterForm.reset();
    this.currentPage = 0;
  }
}
