import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { CreditService } from '../../services/credit.service';
import { CreditRequest } from '../../models/credit.model';

@Component({
  selector: 'app-credit-request',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './credit-request.html',
  styleUrl: './credit-request.css',
})

export class CreditRequestComponent {

  private creditService = inject(CreditService);
  private cdr = inject(ChangeDetectorRef);

  amount: number | null = null;
  durationMonths: number | null = null;

  showConfirmation = false;
  loading = false;

  createdCredit: CreditRequest | null = null;

  errorMessage = '';

  prepareConfirmation(): void {
    this.errorMessage = '';

    if (
      this.amount === null ||
      this.durationMonths === null ||
      this.amount <= 0 ||
      this.durationMonths <= 0
    ) {
      this.errorMessage =
        'Veuillez saisir un montant et une durée valides.';
      return;
    }

    this.showConfirmation = true;
    this.cdr.detectChanges();
  }

  cancelConfirmation(): void {
    this.showConfirmation = false;
    this.cdr.detectChanges();
  }

  confirmRequest(): void {

    if (this.amount === null || this.durationMonths === null) {
      this.errorMessage =
        'Les informations de la demande sont incomplètes.';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    const request = {
      amount: this.amount,
      durationMonths: this.durationMonths
    };

    this.creditService.createCreditRequest(request).subscribe({

      next: (response: CreditRequest) => {

        this.createdCredit = response;
        this.loading = false;
        this.showConfirmation = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Erreur lors de la création du crédit :', error);

        this.loading = false;

        this.errorMessage =
          error.error?.message ||
          'Une erreur est survenue lors de l’enregistrement de votre demande.';

        this.cdr.detectChanges();
      }

    });
  }

  newRequest(): void {

    this.amount = null;
    this.durationMonths = null;

    this.createdCredit = null;

    this.showConfirmation = false;
    this.loading = false;

    this.errorMessage = '';

    this.cdr.detectChanges();
  }
}
