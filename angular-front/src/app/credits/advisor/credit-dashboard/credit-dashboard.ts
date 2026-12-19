import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';

import { CreditService } from '../../services/credit.service';
import { CreditDashboard } from '../../models/credit-dashboard.model';

@Component({
  selector: 'app-credit-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './credit-dashboard.html',
  styleUrl: './credit-dashboard.css',
})
export class CreditDashboardComponent implements OnInit {
  private creditService = inject(CreditService);
  private cdr = inject(ChangeDetectorRef);

  dashboard: CreditDashboard | null = null;

  loading = false;
  errorMessage = '';

  fromDate = '';
  toDate = '';

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    if (this.fromDate && this.toDate && this.fromDate > this.toDate) {
      this.errorMessage = 'La date de début doit être antérieure à la date de fin.';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.creditService
      .getDashboard(this.fromDate || undefined, this.toDate || undefined)
      .subscribe({
        next: (data) => {
          this.dashboard = data;
          this.loading = false;

          // Actualiser automatiquement l'affichage
          this.cdr.detectChanges();
        },

        error: (error) => {
          console.error('Erreur dashboard :', error);

          this.errorMessage = error.error?.message || 'Impossible de charger les statistiques.';

          this.loading = false;

          this.cdr.detectChanges();
        },
      });
  }

  resetFilters(): void {
    this.fromDate = '';
    this.toDate = '';
    this.loadDashboard();
  }

  get acceptedPercentage(): number {
    if (!this.dashboard || this.dashboard.totalCount === 0) {
      return 0;
    }

    return Math.round((this.dashboard.acceptedCount / this.dashboard.totalCount) * 100);
  }

  get rejectedPercentage(): number {
    if (!this.dashboard || this.dashboard.totalCount === 0) {
      return 0;
    }

    return Math.round((this.dashboard.rejectedCount / this.dashboard.totalCount) * 100);
  }

  get pendingPercentage(): number {
    if (!this.dashboard || this.dashboard.totalCount === 0) {
      return 0;
    }

    return Math.round((this.dashboard.pendingCount / this.dashboard.totalCount) * 100);
  }
}
