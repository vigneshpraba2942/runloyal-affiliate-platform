import { Routes } from '@angular/router';
import { TenantsPageComponent } from './features/tenants/tenants-page.component';
import { AnalyticsPageComponent } from './features/analytics/analytics-page.component';
import { AffiliatesPageComponent } from './features/affiliates/affiliates-page.component';
import { ItemsPageComponent } from './features/items/items-page.component';
import { CampaignsPageComponent } from './features/campaigns/campaigns-page.component';
import { LinksPageComponent } from './features/links/links-page.component';
import { OrdersPageComponent } from './features/orders/orders-page.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'tenants' },
  { path: 'tenants', component: TenantsPageComponent },
  { path: 'affiliates', component: AffiliatesPageComponent },
  { path: 'items', component: ItemsPageComponent },
  { path: 'campaigns', component: CampaignsPageComponent },
  { path: 'links', component: LinksPageComponent },
  { path: 'orders', component: OrdersPageComponent },
  { path: 'analytics', component: AnalyticsPageComponent },
];
