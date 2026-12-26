import { Injectable, inject } from '@angular/core';

import { HttpClient, HttpParams } from '@angular/common/http';

import { Observable } from 'rxjs';

import { CreditRequest, CreateCreditRequest, DecisionCreditRequest } from '../models/credit.model';

import { CreditDashboard } from '../models/credit-dashboard.model';

@Injectable({
  providedIn: 'root',
})
export class CreditService {
  private http = inject(HttpClient);

  private readonly API_URL = 'http://localhost:8059/api/credits';

  createCreditRequest(request: CreateCreditRequest): Observable<CreditRequest> {
    return this.http.post<CreditRequest>(this.API_URL, request);
  }

  getMyCredits(): Observable<CreditRequest[]> {
    return this.http.get<CreditRequest[]>(`${this.API_URL}/my-requests`);
  }

  getMyCreditByReference(reference: string): Observable<CreditRequest> {
    return this.http.get<CreditRequest>(`${this.API_URL}/my-requests/${reference}`);
  }

  getAllCredits(from?: string, to?: string): Observable<CreditRequest[]> {
    let params = new HttpParams();

    if (from) {
      params = params.set('from', from);
    }

    if (to) {
      params = params.set('to', to);
    }

    return this.http.get<CreditRequest[]>(this.API_URL, { params });
  }

  makeDecision(reference: string, decision: DecisionCreditRequest): Observable<CreditRequest> {
    return this.http.put<CreditRequest>(`${this.API_URL}/${reference}/decision`, decision);
  }

  getDashboard(from?: string, to?: string): Observable<CreditDashboard> {
    let params = new HttpParams();

    if (from) {
      params = params.set('from', from);
    }

    if (to) {
      params = params.set('to', to);
    }

    return this.http.get<CreditDashboard>(`${this.API_URL}/dashboard`, { params });
  }
}
