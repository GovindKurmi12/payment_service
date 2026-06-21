import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  AddAmountRequest,
  AccountResponse,
  BalanceResponse,
  TransferRequest,
  TransferResponse
} from '../models/account.model';

@Injectable({
  providedIn: 'root'
})
export class AccountService {
  private apiUrl = 'http://localhost:8080/api/v1/accounts';

  constructor(private http: HttpClient) { }

  // Add amount to account
  addAmount(request: AddAmountRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}/amount`, request);
  }

  // Transfer funds
  transfer(request: TransferRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}/transfer`, request);
  }

  // Check account balance
  checkBalance(accountNumber: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/${accountNumber}/balance`);
  }
}
