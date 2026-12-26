import { Injectable, inject } from '@angular/core';

import { HttpClient } from '@angular/common/http';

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
  providedIn: 'root',
})
export class TelegramLinkService {
  private http = inject(HttpClient);

  private readonly API_URL = 'http://localhost:8058/api/telegram';

  generateCode(): Observable<LinkCodeResponse> {
    return this.http.post<LinkCodeResponse>(`${this.API_URL}/link-code`, {});
  }

  getStatus(): Observable<TelegramLinkStatus> {
    return this.http.get<TelegramLinkStatus>(`${this.API_URL}/status`);
  }
  unlinkTelegram(): Observable<any> {
    return this.http.delete(`${this.API_URL}/unlink`, { responseType: 'text' });
  }
}
