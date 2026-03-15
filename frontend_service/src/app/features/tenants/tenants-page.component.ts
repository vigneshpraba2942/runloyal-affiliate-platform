import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Tenant } from '../../core/api.service';

@Component({
  selector: 'app-tenants-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <h2>Tenants</h2>

      <form class="form" (ngSubmit)="createTenant()">
        <label>
          Name
          <input [(ngModel)]="form.name" name="name" required />
        </label>
        <label>
          Domain
          <input [(ngModel)]="form.domain" name="domain" required />
        </label>
        <label>
          Status
          <select [(ngModel)]="form.status" name="status">
            <option value="ACTIVE">ACTIVE</option>
            <option value="INACTIVE">INACTIVE</option>
          </select>
        </label>
        <button type="submit">Create Tenant</button>
      </form>

      <table class="table" *ngIf="tenants.length">
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Domain</th>
            <th>Status</th>
            <th>Created</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let t of tenants">
            <td>{{ t.id }}</td>
            <td>{{ t.name }}</td>
            <td>{{ t.domain }}</td>
            <td>{{ t.status }}</td>
            <td>{{ t.createdAt | date: 'short' }}</td>
          </tr>
        </tbody>
      </table>

      <p *ngIf="!tenants.length">No tenants yet.</p>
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
export class TenantsPageComponent implements OnInit {
  tenants: Tenant[] = [];
  form: { name: string; domain: string; status: 'ACTIVE' | 'INACTIVE' } = {
    name: '',
    domain: '',
    status: 'ACTIVE',
  };

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.loadTenants();
  }

  loadTenants(): void {
    this.api.getTenants().subscribe((ts) => (this.tenants = ts));
  }

  createTenant(): void {
    if (!this.form.name || !this.form.domain) return;
    this.api.createTenant(this.form).subscribe(() => {
      this.form.name = '';
      this.form.domain = '';
      this.form.status = 'ACTIVE';
      this.loadTenants();
    });
  }
}

