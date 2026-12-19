import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';

import { CreditService } from '../../services/credit.service';
import { CreditRequest } from '../../models/credit.model';

@Component({
  selector: 'app-my-credits',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './my-credits.html',
  styleUrl: './my-credits.css',
})
export class MyCreditsComponent implements OnInit {
  private creditService = inject(CreditService);
  private cdr = inject(ChangeDetectorRef);

  credits: CreditRequest[] = [];

  loading = false;
  errorMessage = '';

  ngOnInit(): void {
    this.loadCredits();
  }

  loadCredits(): void {
    this.loading = true;
    this.errorMessage = '';

    this.creditService.getMyCredits().subscribe({
      next: (data) => {
        this.credits = data;
        this.loading = false;

        // Forcer Angular à actualiser la vue
        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Erreur de chargement des crédits :', error);

        this.errorMessage =
          error.error?.message || 'Impossible de récupérer vos demandes de crédit.';

        this.loading = false;

        this.cdr.detectChanges();
      },
    });
  }

  getStatusLabel(status: string): string {
    switch (status) {
      case 'PENDING':
        return 'En attente';
      case 'ACCEPTED':
        return 'Acceptée';
      case 'REJECTED':
        return 'Refusée';
      default:
        return status;
    }
  }

  getStatusClass(status: string): string {
    switch (status) {
      case 'PENDING':
        return 'status-pending';
      case 'ACCEPTED':
        return 'status-accepted';
      case 'REJECTED':
        return 'status-rejected';
      default:
        return '';
    }
  }

  getChannelLabel(channel: string): string {
    return channel === 'TELEGRAM' ? 'Telegram' : 'Angular';
  }

  getPendingCount(): number {
    return this.credits.filter((c) => c.status === 'PENDING').length;
  }
}
