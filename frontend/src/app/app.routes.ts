import { Routes } from '@angular/router';
import { signedIn } from './guards';
import { CatalogPage } from './pages/catalog';
import { DashboardPage } from './pages/dashboard';
import { InvoicePage } from './pages/invoice';
import { ReceivingPage } from './pages/receiving';
import { SalePage } from './pages/sale';
import { SalesPage } from './pages/sales';
import { SignInPage } from './pages/sign-in';

export const routes: Routes = [
  { path: 'sign-in', component: SignInPage },
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: 'dashboard', component: DashboardPage, canActivate: [signedIn] },
  { path: 'catalog', component: CatalogPage, canActivate: [signedIn] },
  { path: 'sales', component: SalesPage, canActivate: [signedIn] },
  { path: 'receiving', component: ReceivingPage, canActivate: [signedIn] },
  { path: 'sale', component: SalePage, canActivate: [signedIn] },
  { path: 'invoices', component: InvoicePage, canActivate: [signedIn] }
];
