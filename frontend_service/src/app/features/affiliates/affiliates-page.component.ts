import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Affiliate } from '../../core/api.service';

@Component({
  selector: 'app-affiliates-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <h2>Affiliates</h2>

      <form class="form" (ngSubmit)="loadAffiliates()">
        <label>
          Tenant ID
          <input type="number" [(ngModel)]="tenantId" name="tenantId" required />
        </label>
        <button type="submit">Load Affiliates</button>
      </form>

      <form class="form" (ngSubmit)="createAffiliate()" *ngIf="tenantId">
        <label>
          Name
          <input [(ngModel)]="form.name" name="name" required />
        </label>
        <label>
          Email
          <input [(ngModel)]="form.email" name="email" required />
        </label>
        <label>
          Status
          <select [(ngModel)]="form.status" name="status">
            <option value="ACTIVE">ACTIVE</option>
            <option value="INACTIVE">INACTIVE</option>
          </select>
        </label>
        <button type="submit">Create Affiliate</button>
      </form>

      <table class="table" *ngIf="affiliates.length">
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Email</th>
            <th>Status</th>
            <th>Created</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let a of affiliates">
            <td>{{ a.id }}</td>
            <td>{{ a.name }}</td>
            <td>{{ a.email }}</td>
            <td>{{ a.status }}</td>
            <td>{{ a.createdAt | date: 'short' }}</td>
          </tr>
        </tbody>
      </table>

      <p *ngIf="tenantId && !affiliates.length">No affiliates yet for this tenant.</p>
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
export class AffiliatesPageComponent implements OnInit {
  tenantId: number | null = null;
  affiliates: Affiliate[] = [];
  form: { name: string; email: string; status: 'ACTIVE' | 'INACTIVE' } = {
    name: '',
    email: '',
    status: 'ACTIVE',
  };

  constructor(private api: ApiService) {}

  ngOnInit(): void {}

  loadAffiliates(): void {
    if (!this.tenantId) return;
    this.api.getAffiliates(this.tenantId).subscribe((as) => (this.affiliates = as));
  }

  createAffiliate(): void {
    if (!this.tenantId || !this.form.name || !this.form.email) return;
    this.api.createAffiliate(this.tenantId, this.form).subscribe(() => {
      this.form.name = '';
      this.form.email = '';
      this.form.status = 'ACTIVE';
      this.loadAffiliates();
    });
  }
}

