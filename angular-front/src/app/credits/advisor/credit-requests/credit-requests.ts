import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { CreditService } from '../../services/credit.service';
import { CreditRequest, CreditStatus, DecisionCreditRequest } from '../../models/credit.model';

@Component({
  selector: 'app-credit-requests',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './credit-requests.html',
  styleUrl: './credit-requests.css',
})
export class CreditRequestsComponent implements OnInit {
  private creditService = inject(CreditService);
  private cdr = inject(ChangeDetectorRef);

  credits: CreditRequest[] = [];

  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';

  fromDate = '';
  toDate = '';

  selectedCredit: CreditRequest | null = null;

  decision: 'ACCEPTED' | 'REJECTED' = 'ACCEPTED';
  reason = '';

  ngOnInit(): void {
    this.loadCredits();
  }

  loadCredits(): void {
    this.loading = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.creditService
      .getAllCredits(this.fromDate || undefined, this.toDate || undefined)
      .subscribe({
        next: (data) => {
          this.credits = data;
          this.loading = false;

          this.cdr.detectChanges();
        },

        error: (error) => {
          console.error('Erreur chargement demandes :', error);

          this.errorMessage =
            error.error?.message || 'Impossible de charger les demandes de crédit.';

          this.loading = false;

          this.cdr.detectChanges();
        },
      });
  }

  applyFilters(): void {
    if (this.fromDate && this.toDate && this.fromDate > this.toDate) {
      this.errorMessage = 'La date de début doit être antérieure à la date de fin.';
      return;
    }

    this.loadCredits();
  }

  resetFilters(): void {
    this.fromDate = '';
    this.toDate = '';
    this.loadCredits();
  }

  openDecision(credit: CreditRequest, decision: 'ACCEPTED' | 'REJECTED'): void {
    this.selectedCredit = credit;
    this.decision = decision;
    this.reason = '';
    this.errorMessage = '';
    this.successMessage = '';

    this.cdr.detectChanges();
  }

  closeDecision(): void {
    if (this.saving) {
      return;
    }

    this.selectedCredit = null;
    this.reason = '';

    this.cdr.detectChanges();
  }

  confirmDecision(): void {
    if (!this.selectedCredit) {
      return;
    }

    if (this.decision === 'REJECTED' && !this.reason.trim()) {
      this.errorMessage = 'Veuillez saisir un motif pour le refus de la demande.';
      return;
    }

    const body: DecisionCreditRequest = {
      status: this.decision,
      reason: this.decision === 'REJECTED' ? this.reason.trim() : undefined,
    };

    this.saving = true;
    this.errorMessage = '';

    this.creditService.makeDecision(this.selectedCredit.reference, body).subscribe({
      next: () => {
        this.saving = false;
        this.selectedCredit = null;
        this.reason = '';

        this.successMessage =
          this.decision === 'ACCEPTED'
            ? 'La demande a été acceptée avec succès.'
            : 'La demande a été refusée avec succès.';

        this.cdr.detectChanges();

        this.loadCredits();
      },

      error: (error) => {
        console.error('Erreur décision :', error);

        this.saving = false;

        this.errorMessage =
          error.error?.message || 'Une erreur est survenue lors du traitement de la demande.';

        this.cdr.detectChanges();
      },
    });
  }

  getStatusLabel(status: CreditStatus): string {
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

  getChannelLabel(channel: string): string {
    return channel === 'TELEGRAM' ? 'Telegram' : 'Application Web';
  }

  get pendingCount(): number {
    return this.credits.filter((c) => c.status === 'PENDING').length;
  }

  get acceptedCount(): number {
    return this.credits.filter((c) => c.status === 'ACCEPTED').length;
  }

  get rejectedCount(): number {
    return this.credits.filter((c) => c.status === 'REJECTED').length;
  }
}
