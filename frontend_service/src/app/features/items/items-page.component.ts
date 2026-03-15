import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Item, ItemType } from '../../core/api.service';

@Component({
  selector: 'app-items-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <h2>Items</h2>

      <form class="form" (ngSubmit)="loadItems()">
        <label>
          Tenant ID
          <input type="number" [(ngModel)]="tenantId" name="tenantId" required />
        </label>
        <button type="submit">Load Items</button>
      </form>

      <form class="form" (ngSubmit)="createItem()" *ngIf="tenantId">
        <label>
          Name
          <input [(ngModel)]="form.name" name="name" required />
        </label>
        <label>
          Type
          <select [(ngModel)]="form.type" name="type">
            <option value="PRODUCT">PRODUCT</option>
            <option value="SERVICE">SERVICE</option>
          </select>
        </label>
        <label>
          Category
          <input [(ngModel)]="form.category" name="category" required />
        </label>
        <label>
          Price
          <input type="number" step="0.01" [(ngModel)]="form.price" name="price" required />
        </label>
        <button type="submit">Create Item</button>
      </form>

      <table class="table" *ngIf="items.length">
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Type</th>
            <th>Category</th>
            <th>Price</th>
            <th>Created</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let i of items">
            <td>{{ i.id }}</td>
            <td>{{ i.name }}</td>
            <td>{{ i.type }}</td>
            <td>{{ i.category }}</td>
            <td>{{ i.price | currency }}</td>
            <td>{{ i.createdAt | date: 'short' }}</td>
          </tr>
        </tbody>
      </table>

      <p *ngIf="tenantId && !items.length">No items yet for this tenant.</p>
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
export class ItemsPageComponent implements OnInit {
  tenantId: number | null = null;
  items: Item[] = [];
  form: { name: string; type: ItemType; category: string; price: number | null } = {
    name: '',
    type: 'PRODUCT',
    category: '',
    price: null,
  };

  constructor(private api: ApiService) {}

  ngOnInit(): void {}

  loadItems(): void {
    if (!this.tenantId) return;
    this.api.getItems(this.tenantId).subscribe((is) => (this.items = is));
  }

  createItem(): void {
    if (!this.tenantId || !this.form.name || !this.form.category || this.form.price == null) return;
    this.api
      .createItem(this.tenantId, {
        name: this.form.name,
        type: this.form.type,
        category: this.form.category,
        price: this.form.price,
      })
      .subscribe(() => {
        this.form = { name: '', type: 'PRODUCT', category: '', price: null };
        this.loadItems();
      });
  }
}

