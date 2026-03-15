import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Campaign } from '../../core/api.service';

@Component({
  selector: 'app-campaigns-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <h2>Campaigns</h2>

      <form class="form" (ngSubmit)="loadCampaigns()">
        <label>
          Tenant ID
          <input type="number" [(ngModel)]="tenantId" name="tenantId" required />
        </label>
        <button type="submit">Load Campaigns</button>
      </form>

      <form class="form" (ngSubmit)="createCampaign()" *ngIf="tenantId">
        <label>
          Name
          <input [(ngModel)]="form.name" name="name" required />
        </label>
        <label class="full">
          Description
          <textarea [(ngModel)]="form.description" name="description" rows="2" required></textarea>
        </label>
        <button type="submit">Create Campaign</button>
      </form>

      <table class="table" *ngIf="campaigns.length">
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Description</th>
            <th>Created</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let c of campaigns">
            <td>{{ c.id }}</td>
            <td>{{ c.name }}</td>
            <td>{{ c.description }}</td>
            <td>{{ c.createdAt | date: 'short' }}</td>
          </tr>
        </tbody>
      </table>

      <p *ngIf="tenantId && !campaigns.length">No campaigns yet for this tenant.</p>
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
      .form .full {
        grid-column: 1 / -1;
      }
      label {
        display: flex;
        flex-direction: column;
        font-size: 0.9rem;
        gap: 0.25rem;
      }
      input,
      textarea {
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
      .table {
        width: 100%;
        border-collapse: collapse;
        font-size: 0.9rem;
      }
      th,
      td {
        padding: 0.5rem 0.75rem;
        border-bottom: 1px solid #e5e7eb;
        text-align: left;
      }
      th {
        background: #f3f4f6;
        font-weight: 600;
      }
    `,
  ],
})
export class CampaignsPageComponent implements OnInit {
  tenantId: number | null = null;
  campaigns: Campaign[] = [];
  form: { name: string; description: string } = {
    name: '',
    description: '',
  };

  constructor(private api: ApiService) {}

  ngOnInit(): void {}

  loadCampaigns(): void {
    if (!this.tenantId) return;
    this.api.getCampaigns(this.tenantId).subscribe((cs) => (this.campaigns = cs));
  }

  createCampaign(): void {
    if (!this.tenantId || !this.form.name || !this.form.description) return;
    this.api.createCampaign(this.tenantId, this.form).subscribe(() => {
      this.form = { name: '', description: '' };
      this.loadCampaigns();
    });
  }
}

