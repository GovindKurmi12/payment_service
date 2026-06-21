import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatGridListModule } from '@angular/material/grid-list';
import { MatTabsModule } from '@angular/material/tabs';
import { PaymentService } from '../../../services/payment.service';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-analytics-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatGridListModule,
    MatTabsModule
  ],
  templateUrl: './analytics-dashboard.component.html',
  styleUrls: ['./analytics-dashboard.component.scss']
})
export class AnalyticsDashboardComponent implements OnInit {
  isLoading = false;
  currentUser: any;
  globalAnalytics: any = {
    totalTransactions: 0,
    totalAmount: 0,
    successRate: 0,
    averageTransactionAmount: 0,
    transactionsByStatus: {}
  };
  userAnalytics: any = {
    totalTransactions: 0,
    totalAmount: 0,
    successRate: 0,
    averageTransactionAmount: 0,
    transactionsByStatus: {}
  };

  chartData: any = {
    labels: [],
    datasets: []
  };

  constructor(
    private paymentService: PaymentService,
    private authService: AuthService
  ) { }

  ngOnInit(): void {
    this.authService.currentUser.subscribe(user => {
      this.currentUser = user;
      if (this.currentUser) {
        this.loadAnalytics();
      }
    });
  }

  loadAnalytics(): void {
    this.isLoading = true;

    // Load global analytics
    this.paymentService.getAnalytics().subscribe({
      next: (response: any) => {
        if (response.data) {
          this.globalAnalytics = response.data;
        }
      },
      error: (err) => console.error('Error loading global analytics:', err)
    });

    // Load user analytics
    this.paymentService.getUserAnalytics(this.currentUser.userId).subscribe({
      next: (response: any) => {
        this.isLoading = false;
        if (response.data) {
          this.userAnalytics = response.data;
          this.prepareChartData();
        }
      },
      error: (err) => {
        this.isLoading = false;
        console.error('Error loading user analytics:', err);
      }
    });
  }

  prepareChartData(): void {
    if (this.userAnalytics.transactionsByStatus) {
      this.chartData.labels = Object.keys(this.userAnalytics.transactionsByStatus);
      this.chartData.datasets = [
        {
          label: 'Transactions by Status',
          data: Object.values(this.userAnalytics.transactionsByStatus),
          backgroundColor: [
            '#11998e',
            '#38ef7d',
            '#667eea',
            '#764ba2'
          ]
        }
      ];
    }
  }

  get userAnalyticsEntries(): Array<{status: string, count: number}> {
    if (!this.userAnalytics.transactionsByStatus) return [];
    return Object.entries(this.userAnalytics.transactionsByStatus).map(([status, count]) => ({
      status,
      count: count as number
    }));
  }

  get globalAnalyticsEntries(): Array<{status: string, count: number}> {
    if (!this.globalAnalytics.transactionsByStatus) return [];
    return Object.entries(this.globalAnalytics.transactionsByStatus).map(([status, count]) => ({
      status,
      count: count as number
    }));
  }

  getStatusColor(status: string): string {
    switch (status) {
      case 'SUCCESS':
      case 'COMPLETED':
        return '#11998e';
      case 'PENDING':
        return '#f5a623';
      case 'FAILED':
        return '#d0021b';
      default:
        return '#999';
    }
  }

  downloadReport(): void {
    console.log('Downloading report...');
    // Implement download functionality
  }
}
