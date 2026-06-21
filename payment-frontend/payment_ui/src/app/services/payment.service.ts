import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  PaymentRequest,
  PaymentResponse,
  PaymentSummary,
  PaymentSearchRequest,
  PaymentSearchResponse,
  BulkPaymentRequest,
  PaymentAnalytics,
  PartialRefundRequest,
  PaymentAudit
} from '../models/payment.model';

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  private apiUrl = 'http://localhost:8080/api/v1/payments';

  constructor(private http: HttpClient) { }

  // Create a new payment
  createPayment(request: PaymentRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}`, request);
  }

  // Get payment by transaction ID
  getPayment(transactionId: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/${transactionId}`);
  }

  // Get all payments for a user
  getPaymentsByUser(userId: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/user/${userId}`);
  }

  // Process a payment
  processPayment(transactionId: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/${transactionId}/process`, {});
  }

  // Refund a payment
  refundPayment(transactionId: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/${transactionId}/refund`, {});
  }

  // Get payment summary for a user
  getPaymentSummary(userId: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/summary/${userId}`);
  }

  // Partial refund
  partialRefund(request: PartialRefundRequest): Observable<any> {
    return this.http.put(`${this.apiUrl}/refund/partial`, request);
  }

  // Search payments
  searchPayments(request: PaymentSearchRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}/search`, request);
  }

  // Bulk payments
  bulkPayments(request: BulkPaymentRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}/bulk`, request);
  }

  // Retry failed payment
  retryPayment(transactionId: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/${transactionId}/retry`, {});
  }

  // Get analytics
  getAnalytics(): Observable<any> {
    return this.http.get(`${this.apiUrl}/analytics/dashboard`);
  }

  // Get user analytics
  getUserAnalytics(userId: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/analytics/user/${userId}`);
  }

  // Register webhook
  registerWebhook(userId: string, webhookUrl: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/webhooks/${userId}`, { url: webhookUrl });
  }

  // Get audit trail
  getAuditTrail(transactionId: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/${transactionId}/audit`);
  }

  // Health check
  healthCheck(): Observable<any> {
    return this.http.get(`${this.apiUrl}/health`);
  }
}
