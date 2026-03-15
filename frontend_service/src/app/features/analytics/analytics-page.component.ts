import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, AnalyticsSummary } from '../../core/api.service';

@Component({
  selector: 'app-analytics-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <h2>Analytics</h2>

      <form class="form" (ngSubmit)="load()">
        <label>
          Tenant ID
          <input type="number" [(ngModel)]="tenantId" name="tenantId" required />
        </label>
        <label>
          From
          <input type="datetime-local" [(ngModel)]="from" name="from" required />
        </label>
        <label>
          To
          <input type="datetime-local" [(ngModel)]="to" name="to" required />
        </label>
        <label>
          Affiliate ID
          <input type="number" [(ngModel)]="affiliateId" name="affiliateId" />
        </label>
        <label>
          Campaign ID
          <input type="number" [(ngModel)]="campaignId" name="campaignId" />
        </label>
        <label>
          Item ID
          <input type="number" [(ngModel)]="itemId" name="itemId" />
        </label>
        <button type="submit">Load</button>
      </form>

      <div *ngIf="summary" class="cards">
        <div class="card">
          <h3>Clicks</h3>
          <p>{{ summary.clicks }}</p>
        </div>
        <div class="card">
          <h3>Orders</h3>
          <p>{{ summary.orders }}</p>
        </div>
        <div class="card">
          <h3>Revenue</h3>
          <p>{{ summary.revenue | currency }}</p>
        </div>
        <div class="card">
          <h3>Commission</h3>
          <p>{{ summary.commission | currency }}</p>
        </div>
      </div>

      <p *ngIf="!summary">Run a query to see metrics.</p>
    </div>
  `,
  styles: [
    `
      .page {
        max-width: 900px;
        margin: 1.5rem auto;
        padding: 1.5rem;
        background: #ffffff;
        border-radius: 12px;
        box-shadow: 0 8px 24px rgba(15, 23, 42, 0.12);
      }
      h2 {
        margin-top: 0;
        margin-bottom: 1rem;
      }
      .form {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
        gap: 1rem;
        margin-bottom: 1.5rem;
        align-items: end;
      }
      label {
        display: flex;
        flex-direction: column;
        font-size: 0.9rem;
        gap: 0.25rem;
      }
      input {
        padding: 0.5rem 0.65rem;
        border-radius: 6px;
        border: 1px solid #cbd5f5;
        font: inherit;
      }
      button {
        padding: 0.6rem 1rem;
        border-radius: 6px;
        border: none;
        background: #2563eb;
        color: #fff;
        font-weight: 500;
        cursor: pointer;
      }
      button:hover {
        background: #1d4ed8;
      }
      .cards {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
        gap: 1rem;
      }
      .card {
        padding: 1rem;
        border-radius: 10px;
        background: #f9fafb;
        border: 1px solid #e5e7eb;
      }
      .card h3 {
        margin: 0 0 0.5rem;
        font-size: 0.95rem;
        color: #6b7280;
      }
      .card p {
        margin: 0;
        font-size: 1.3rem;
        font-weight: 600;
      }
    `,
  ],
})
export class AnalyticsPageComponent {
  tenantId = 1;
  from = '';
  to = '';
  affiliateId: number | null = null;
  campaignId: number | null = null;
  itemId: number | null = null;
  summary: AnalyticsSummary | null = null;

  constructor(private api: ApiService) {}

  load(): void {
    if (!this.tenantId || !this.from || !this.to) return;
    const fromIso = new Date(this.from).toISOString();
    const toIso = new Date(this.to).toISOString();
    this.api
      .getAnalyticsSummary({
        tenantId: this.tenantId,
        from: fromIso,
        to: toIso,
        affiliateId: this.affiliateId ?? undefined,
        campaignId: this.campaignId ?? undefined,
        itemId: this.itemId ?? undefined,
      })
      .subscribe((s) => (this.summary = s));
  }
}

