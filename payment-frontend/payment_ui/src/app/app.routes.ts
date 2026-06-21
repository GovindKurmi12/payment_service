import { Routes } from '@angular/router';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { PaymentHistoryComponent } from './components/payments/payment-history/payment-history.component';
import { SendPaymentComponent } from './components/payments/send-payment/send-payment.component';
import { AccountBalanceComponent } from './components/account/account-balance/account-balance.component';
import { TransferMoneyComponent } from './components/account/transfer-money/transfer-money.component';
import { AnalyticsDashboardComponent } from './components/analytics/analytics-dashboard/analytics-dashboard.component';
import { UserProfileComponent } from './components/users/user-profile/user-profile.component';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'payments/history', component: PaymentHistoryComponent },
  { path: 'payments/send', component: SendPaymentComponent },
  { path: 'account/balance', component: AccountBalanceComponent },
  { path: 'account/transfer', component: TransferMoneyComponent },
  { path: 'analytics', component: AnalyticsDashboardComponent },
  { path: 'profile', component: UserProfileComponent },
  { path: '**', redirectTo: '/dashboard' }
];
