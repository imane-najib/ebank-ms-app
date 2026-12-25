import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Notification,
  UnreadCountResponse,
  MarkAllReadResponse,
} from '../models/notification.model';

@Injectable({
  providedIn: 'root',
})
export class NotificationService {
  private http = inject(HttpClient);

  private readonly API_URL = 'http://localhost:8060/api/notifications';

  private readonly CLIENT_ID = 'client-001';

  private getHeaders(): HttpHeaders {
    return new HttpHeaders({
      'X-User-Id': this.CLIENT_ID,
    });
  }

  getMyNotifications(): Observable<Notification[]> {
    return this.http.get<Notification[]>(`${this.API_URL}/myNotification`, { headers: this.getHeaders() });
  }

  getUnreadCount(): Observable<UnreadCountResponse> {
    return this.http.get<UnreadCountResponse>(`${this.API_URL}/unread-count`, {
      headers: this.getHeaders(),
    });
  }

  markAsRead(id: number): Observable<Notification> {
    return this.http.patch<Notification>(
      `${this.API_URL}/${id}/read`,
      {},
      { headers: this.getHeaders() },
    );
  }

  markAllAsRead(): Observable<MarkAllReadResponse> {
    return this.http.patch<MarkAllReadResponse>(
      `${this.API_URL}/read-all`,
      {},
      { headers: this.getHeaders() },
    );
  }
}
