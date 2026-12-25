import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface CounterSession {
  username: string;
  password: string;
  tenantCode: string;
}

export interface CodedLabel {
  code: string;
  label: string;
}

export interface CounterProfile {
  username: string;
  tenantLabel: string;
}

export interface Product {
  id: number;
  sku: string;
  productName: string;
  unitPriceMinor: number;
  isActive: boolean;
  availabilityCode: string;
  availabilityLabel: string;
}

export interface SaleLine {
  productId: number;
  sku: string;
  quantity: number;
  unitPriceMinor: number;
}

export interface Sale {
  id: number;
  status: string;
  statusLabel: string;
  paymentMethod: string | null;
  paymentMethodLabel: string | null;
  totalMinor: number;
  lines: SaleLine[];
}

export interface CountBucket {
  code: string;
  label: string;
  count: number;
}

export interface CounterSummary {
  salesByStatus: CountBucket[];
  completedTotalMinor: number;
  stockOnHand: CountBucket[];
  invoiceCount: number;
}

export interface StockLevel {
  productId: number;
  sku: string;
  productName: string;
  quantityOnHand: number;
  availabilityCode: string;
  availabilityLabel: string;
}

export interface Invoice {
  id: number;
  invoiceNumber: string;
  saleId: number;
  totalMinor: number;
}

@Injectable({ providedIn: 'root' })
export class CounterApi {
  private readonly http = inject(HttpClient);

  sessionProfile(session: CounterSession): Observable<CounterProfile> {
    return this.http.get<CounterProfile>('/api/v1/session', { headers: this.headers(session) });
  }

  paymentMethods(session: CounterSession): Observable<CodedLabel[]> {
    return this.http.get<CodedLabel[]>('/api/v1/payment-methods', { headers: this.headers(session) });
  }

  listProducts(session: CounterSession): Observable<Product[]> {
    return this.http.get<Product[]>('/api/v1/products', { headers: this.headers(session) });
  }

  createProduct(session: CounterSession, body: Omit<Product, 'id' | 'availabilityCode' | 'availabilityLabel'>): Observable<Product> {
    return this.http.post<Product>('/api/v1/products', body, { headers: this.headers(session) });
  }

  reviseProduct(session: CounterSession, productId: number, productName: string, unitPriceMinor: number): Observable<Product> {
    return this.http.put<Product>(`/api/v1/products/${productId}`, { productName, unitPriceMinor }, { headers: this.headers(session) });
  }

  changeAvailability(session: CounterSession, productId: number, isActive: boolean): Observable<Product> {
    return this.http.post<Product>(`/api/v1/products/${productId}/availability`, { isActive }, { headers: this.headers(session) });
  }

  listStock(session: CounterSession): Observable<StockLevel[]> {
    return this.http.get<StockLevel[]>('/api/v1/stock', { headers: this.headers(session) });
  }

  receiveStock(session: CounterSession, productId: number, quantityReceived: number): Observable<{ quantityOnHand: number }> {
    return this.http.post<{ quantityOnHand: number }>(`/api/v1/products/${productId}/receipts`, { quantityReceived }, { headers: this.headers(session) });
  }

  listSales(session: CounterSession): Observable<Sale[]> {
    return this.http.get<Sale[]>('/api/v1/sales', { headers: this.headers(session) });
  }

  openSale(session: CounterSession): Observable<Sale> {
    return this.http.post<Sale>('/api/v1/sales', null, { headers: this.headers(session) });
  }

  addLine(session: CounterSession, saleId: number, productId: number, quantity: number): Observable<Sale> {
    return this.http.post<Sale>(`/api/v1/sales/${saleId}/lines`, { productId, quantity }, { headers: this.headers(session) });
  }

  completeSale(session: CounterSession, saleId: number, paymentMethod: string): Observable<Sale> {
    return this.http.post<Sale>(`/api/v1/sales/${saleId}/completion`, { paymentMethod }, { headers: this.headers(session) });
  }

  cancelSale(session: CounterSession, saleId: number): Observable<Sale> {
    return this.http.post<Sale>(`/api/v1/sales/${saleId}/cancellation`, null, { headers: this.headers(session) });
  }

  createInvoice(session: CounterSession, saleId: number): Observable<Invoice> {
    return this.http.post<Invoice>(`/api/v1/sales/${saleId}/invoice`, null, { headers: this.headers(session) });
  }

  listInvoices(session: CounterSession): Observable<Invoice[]> {
    return this.http.get<Invoice[]>('/api/v1/invoices', { headers: this.headers(session) });
  }

  dashboard(session: CounterSession): Observable<CounterSummary> {
    return this.http.get<CounterSummary>('/api/v1/dashboard', { headers: this.headers(session) });
  }

  downloadPdf(session: CounterSession, invoiceId: number): Observable<Blob> {
    return this.http.get(`/api/v1/invoices/${invoiceId}/pdf`, {
      headers: this.headers(session),
      responseType: 'blob'
    });
  }

  private headers(session: CounterSession): HttpHeaders {
    const token = btoa(`${session.username}:${session.password}`);
    return new HttpHeaders({
      Authorization: `Basic ${token}`,
      'X-Tenant-Id': session.tenantCode
    });
  }
}

export function readCounterFailure(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as { detail?: string; code?: string } | null;
    if (body?.detail) {
      return body.detail;
    }
    if (error.status === 401) {
      return 'Those credentials were rejected.';
    }
    if (error.status === 403) {
      return 'That account does not belong to this tenant.';
    }
    if (error.status === 404) {
      return 'That record is not in this tenant.';
    }
  }
  return 'The counter could not complete that.';
}

export function formatMoney(totalMinor: number): string {
  return (totalMinor / 100).toFixed(2);
}
