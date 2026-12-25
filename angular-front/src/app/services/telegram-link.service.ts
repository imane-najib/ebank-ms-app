
import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface LinkCodeResponse {
  code: string;
  telegramUsername: string;
  expiresAt: string;
  message: string;
}

export interface TelegramLinkStatus {
  linked: boolean;
  clientId: string;
  telegramUserId: number | null;
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class TelegramLinkService {

  private http = inject(HttpClient);

  private readonly API_URL = 'http://localhost:8058/api/telegram';


  private readonly CLIENT_ID = 'client-001';

  private getHeaders(): HttpHeaders {
    return new HttpHeaders({
      'X-User-Id': this.CLIENT_ID
    });
  }

  generateCode(): Observable<LinkCodeResponse> {
    return this.http.post<LinkCodeResponse>(
      `${this.API_URL}/link-code`,
      {},
      { headers: this.getHeaders() }
    );
  }

  getStatus(): Observable<TelegramLinkStatus> {
    return this.http.get<TelegramLinkStatus>(
      `${this.API_URL}/status`,
      { headers: this.getHeaders() }
    );
  }
}
