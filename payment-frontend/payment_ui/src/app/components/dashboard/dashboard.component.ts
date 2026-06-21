import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatGridListModule } from '@angular/material/grid-list';
import { RouterModule } from '@angular/router';
import { PaymentService } from '../../services/payment.service';
import { AccountService } from '../../services/account.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatGridListModule,
    RouterModule
  ],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  currentUser: any;
  accountBalance = 0;
  totalTransactions = 0;
  successfulTransactions = 0;
  failedTransactions = 0;
  recentTransactions: any[] = [];
  analytics: any = {
    totalTransactions: 0,
    totalAmount: 0,
    successRate: 0,
    averageTransactionAmount: 0
  };
  currentDate = new Date();

  quickActions = [
    { label: 'Send Payment', icon: 'send', route: '/payments/send' },
    { label: 'Transfer Money', icon: 'compare_arrows', route: '/account/transfer' },
    { label: 'Check Balance', icon: 'trending_up', route: '/account/balance' },
    { label: 'View History', icon: 'history', route: '/payments/history' }
  ];

  constructor(
    private paymentService: PaymentService,
    private accountService: AccountService,
    private authService: AuthService
  ) { }

  ngOnInit(): void {
    this.authService.currentUser.subscribe(user => {
      this.currentUser = user;
      if (this.currentUser) {
        this.loadDashboardData();
      }
    });
  }

  loadDashboardData(): void {
    if (!this.currentUser) return;

    // Load analytics
    this.paymentService.getUserAnalytics(this.currentUser.userId).subscribe({
      next: (response: any) => {
        if (response.data) {
          this.analytics = response.data;
          this.totalTransactions = response.data.totalTransactions;
          this.successfulTransactions = Math.floor(response.data.totalTransactions * response.data.successRate / 100);
          this.failedTransactions = this.totalTransactions - this.successfulTransactions;
        }
      },
      error: (err) => console.error('Error loading analytics:', err)
    });

    // Load recent transactions
    this.paymentService.getPaymentsByUser(this.currentUser.userId).subscribe({
      next: (response: any) => {
        if (response.data && Array.isArray(response.data)) {
          this.recentTransactions = response.data.slice(0, 5);
        }
      },
      error: (err) => console.error('Error loading transactions:', err)
    });
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'SUCCESS':
      case 'COMPLETED':
        return 'status-success';
      case 'PENDING':
        return 'status-pending';
      case 'FAILED':
        return 'status-failed';
      default:
        return 'status-neutral';
    }
  }
}
