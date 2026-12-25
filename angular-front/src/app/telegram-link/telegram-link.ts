import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';

import {
  TelegramLinkService,
  LinkCodeResponse,
  TelegramLinkStatus,
} from '../services/telegram-link.service';

@Component({
  selector: 'app-telegram-link',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './telegram-link.html',
  styleUrl: './telegram-link.css',
})
export class TelegramLinkComponent implements OnInit {
  private telegramService = inject(TelegramLinkService);

  loading = false;
  linked = false;

  code: string | null = null;
  expiresAt: string | null = null;

  message = '';
  error = '';

  ngOnInit(): void {
    this.loadStatus();
  }

  loadStatus(): void {
    this.telegramService.getStatus().subscribe({
      next: (response: TelegramLinkStatus) => {
        this.linked = response.linked;
        this.message = response.message;
      },
      error: () => {
        this.error = 'Impossible de vérifier le statut Telegram.';
      },
    });
  }

  generateCode(): void {
    this.loading = true;
    this.error = '';
    this.code = null;

    this.telegramService.generateCode().subscribe({
      next: (response: LinkCodeResponse) => {
        this.code = response.code;
        this.expiresAt = response.expiresAt;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.error?.message || 'Erreur lors de la génération du code.';

        this.loading = false;
      },
    });
  }

  checkStatus(): void {
    this.loadStatus();
  }
}
