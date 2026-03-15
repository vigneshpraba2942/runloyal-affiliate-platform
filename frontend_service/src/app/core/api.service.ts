import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Tenant {
  id: number;
  name: string;
  domain: string;
  status: 'ACTIVE' | 'INACTIVE';
  createdAt: string;
}

export interface Affiliate {
  id: number;
  tenantId: number;
  name: string;
  email: string;
  status: 'ACTIVE' | 'INACTIVE';
  createdAt: string;
}

export type ItemType = 'PRODUCT' | 'SERVICE';

export interface Item {
  id: number;
  tenantId: number;
  name: string;
  type: ItemType;
  category: string;
  price: number;
  createdAt: string;
}

export interface Campaign {
  id: number;
  tenantId: number;
  name: string;
  description: string;
  createdAt: string;
}

export interface AffiliateLink {
  id: number;
  tenantId: number;
  affiliateId: number;
  itemId: number;
  campaignId: number | null;
  utmSource: string;
  utmCampaign: string;
  targetPath: string;
  fullUrl: string;
  shortCode: string | null;
  createdAt: string;
}

export interface AnalyticsSummary {
  clicks: number;
  orders: number;
  revenue: number;
  commission: number;
}

@Injectable({
  providedIn: 'root',
})
export class ApiService {
  // Adjust this if the backend runs on a different host/port
  private readonly baseUrl = 'http://localhost:8080';

  constructor(private http: HttpClient) {}

  // Tenants
  getTenants(): Observable<Tenant[]> {
    return this.http.get<Tenant[]>(`${this.baseUrl}/tenants`);
  }

  createTenant(payload: { name: string; domain: string; status: 'ACTIVE' | 'INACTIVE' }): Observable<Tenant> {
    return this.http.post<Tenant>(`${this.baseUrl}/tenants`, payload);
  }

  // Affiliates
  getAffiliates(tenantId: number): Observable<Affiliate[]> {
    return this.http.get<Affiliate[]>(`${this.baseUrl}/tenants/${tenantId}/affiliates`);
  }

  createAffiliate(
    tenantId: number,
    payload: { name: string; email: string; status: 'ACTIVE' | 'INACTIVE' },
  ): Observable<Affiliate> {
    return this.http.post<Affiliate>(`${this.baseUrl}/tenants/${tenantId}/affiliates`, payload);
  }

  // Items
  getItems(tenantId: number): Observable<Item[]> {
    return this.http.get<Item[]>(`${this.baseUrl}/tenants/${tenantId}/items`);
  }

  createItem(
    tenantId: number,
    payload: { name: string; type: ItemType; category: string; price: number },
  ): Observable<Item> {
    return this.http.post<Item>(`${this.baseUrl}/tenants/${tenantId}/items`, payload);
  }

  // Campaigns
  getCampaigns(tenantId: number): Observable<Campaign[]> {
    return this.http.get<Campaign[]>(`${this.baseUrl}/tenants/${tenantId}/campaigns`);
  }

  createCampaign(tenantId: number, payload: { name: string; description: string }): Observable<Campaign> {
    return this.http.post<Campaign>(`${this.baseUrl}/tenants/${tenantId}/campaigns`, payload);
  }

  // Affiliate links
  createAffiliateLink(payload: {
    tenantId: number;
    affiliateId: number;
    itemId: number;
    campaignId?: number | null;
  }): Observable<AffiliateLink> {
    return this.http.post<AffiliateLink>(`${this.baseUrl}/affiliate-links`, payload);
  }

  // Orders
  createOrder(payload: {
    tenantId: number;
    itemId: number;
    orderValue: number;
    utmSource: string;
    utmCampaign: string;
  }): Observable<any> {
    return this.http.post(`${this.baseUrl}/orders`, payload);
  }

  // Analytics summary
  getAnalyticsSummary(params: {
    tenantId: number;
    from: string;
    to: string;
    affiliateId?: number;
    campaignId?: number;
    itemId?: number;
  }): Observable<AnalyticsSummary> {
    const query = new URLSearchParams({
      from: params.from,
      to: params.to,
    });
    if (params.affiliateId) query.set('affiliateId', String(params.affiliateId));
    if (params.campaignId) query.set('campaignId', String(params.campaignId));
    if (params.itemId) query.set('itemId', String(params.itemId));
    return this.http.get<AnalyticsSummary>(
      `${this.baseUrl}/tenants/${params.tenantId}/analytics/summary?${query.toString()}`,
    );
  }
}

