import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Affiliate, AffiliateLink, Campaign, Item } from '../../core/api.service';

@Component({
  selector: 'app-links-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <h2>Affiliate Links</h2>

      <form class="form" (ngSubmit)="loadContext()">
        <label>
          Tenant ID
          <input type="number" [(ngModel)]="tenantId" name="tenantId" required />
        </label>
        <button type="submit">Load Data</button>
      </form>

      <ng-container *ngIf="tenantId">
        <form class="form" (ngSubmit)="createLink()">
          <label>
            Affiliate
            <select [(ngModel)]="affiliateId" name="affiliateId" required>
              <option [ngValue]="null">Select...</option>
              <option *ngFor="let a of affiliates" [ngValue]="a.id">
                {{ a.id }} - {{ a.name }}
              </option>
            </select>
          </label>
          <label>
            Item
            <select [(ngModel)]="itemId" name="itemId" required>
              <option [ngValue]="null">Select...</option>
              <option *ngFor="let i of items" [ngValue]="i.id">
                {{ i.id }} - {{ i.name }} ({{ i.type }})
              </option>
            </select>
          </label>
          <label>
            Campaign
            <select [(ngModel)]="campaignId" name="campaignId">
              <option [ngValue]="null">None</option>
              <option *ngFor="let c of campaigns" [ngValue]="c.id">
                {{ c.id }} - {{ c.name }}
              </option>
            </select>
          </label>
          <button type="submit">Generate Link</button>
        </form>

        <div *ngIf="lastLink" class="result">
          <h3>Generated Link</h3>
          <p><strong>URL:</strong> {{ lastLink.fullUrl }}</p>
          <p><strong>UTM Source:</strong> {{ lastLink.utmSource }}</p>
          <p><strong>UTM Campaign:</strong> {{ lastLink.utmCampaign }}</p>
        </div>
      </ng-container>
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
export class LinksPageComponent {
  tenantId: number | null = null;
  affiliates: Affiliate[] = [];
  items: Item[] = [];
  campaigns: Campaign[] = [];

  affiliateId: number | null = null;
  itemId: number | null = null;
  campaignId: number | null = null;

  lastLink: AffiliateLink | null = null;

  constructor(private api: ApiService) {}

  loadContext(): void {
    if (!this.tenantId) return;
    this.api.getAffiliates(this.tenantId).subscribe((as) => (this.affiliates = as));
    this.api.getItems(this.tenantId).subscribe((is) => (this.items = is));
    this.api.getCampaigns(this.tenantId).subscribe((cs) => (this.campaigns = cs));
  }

  createLink(): void {
    if (!this.tenantId || !this.affiliateId || !this.itemId) return;
    this.api
      .createAffiliateLink({
        tenantId: this.tenantId,
        affiliateId: this.affiliateId,
        itemId: this.itemId,
        campaignId: this.campaignId ?? null,
      })
      .subscribe((link) => (this.lastLink = link));
  }
}

