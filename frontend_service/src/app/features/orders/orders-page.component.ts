import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Item } from '../../core/api.service';

@Component({
  selector: 'app-orders-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <h2>Orders / Conversions</h2>

      <form class="form" (ngSubmit)="loadItems()">
        <label>
          Tenant ID
          <input type="number" [(ngModel)]="tenantId" name="tenantId" required />
        </label>
        <button type="submit">Load Items</button>
      </form>

      <form class="form" (ngSubmit)="createOrder()" *ngIf="tenantId">
        <label>
          Item
          <select [(ngModel)]="itemId" name="itemId" required>
            <option [ngValue]="null">Select...</option>
            <option *ngFor="let i of items" [ngValue]="i.id">
              {{ i.id }} - {{ i.name }} ({{ i.type }}) - {{ i.price | currency }}
            </option>
          </select>
        </label>
        <label>
          Order Value
          <input type="number" step="0.01" [(ngModel)]="orderValue" name="orderValue" required />
        </label>
        <label>
          UTM Source
          <input [(ngModel)]="utmSource" name="utmSource" placeholder="e.g. affiliate_12" required />
        </label>
        <label>
          UTM Campaign
          <input [(ngModel)]="utmCampaign" name="utmCampaign" placeholder="e.g. campaign_5" required />
        </label>
        <button type="submit">Create Order</button>
      </form>

      <div *ngIf="lastOrder" class="result">
        <h3>Last Order</h3>
        <p><strong>Order ID:</strong> {{ lastOrder.id }}</p>
        <p><strong>Tenant:</strong> {{ lastOrder.tenantId }}</p>
        <p><strong>Item:</strong> {{ lastOrder.itemId }}</p>
        <p><strong>Affiliate:</strong> {{ lastOrder.affiliateId || 'N/A' }}</p>
        <p><strong>Order Value:</strong> {{ lastOrder.orderValue | currency }}</p>
        <p><strong>Commission:</strong> {{ lastOrder.commission | currency }}</p>
      </div>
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
      input,
      select {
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
      .result {
        padding: 1rem;
        border-radius: 10px;
        background: #f9fafb;
        border: 1px solid #e5e7eb;
      }
      .result h3 {
        margin-top: 0;
      }
    `,
  ],
})
export class OrdersPageComponent {
  tenantId: number | null = null;
  items: Item[] = [];
  itemId: number | null = null;
  orderValue: number | null = null;
  utmSource = '';
  utmCampaign = '';
  lastOrder: any = null;

  constructor(private api: ApiService) {}

  loadItems(): void {
    if (!this.tenantId) return;
    this.api.getItems(this.tenantId).subscribe((is) => (this.items = is));
  }

  createOrder(): void {
    if (!this.tenantId || !this.itemId || this.orderValue == null || !this.utmSource || !this.utmCampaign) {
      return;
    }
    this.api
      .createOrder({
        tenantId: this.tenantId,
        itemId: this.itemId,
        orderValue: this.orderValue,
        utmSource: this.utmSource,
        utmCampaign: this.utmCampaign,
      })
      .subscribe((order) => (this.lastOrder = order));
  }
}

