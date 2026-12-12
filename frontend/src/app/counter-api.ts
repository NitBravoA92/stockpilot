import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface CounterSession {
  username: string;
  password: string;
  tenantCode: string;
}

export interface Product {
  id: number;
  sku: string;
  productName: string;
  unitPriceMinor: number;
  isActive: boolean;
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
  paymentMethod: string | null;
  totalMinor: number;
  lines: SaleLine[];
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

  listProducts(session: CounterSession): Observable<Product[]> {
    return this.http.get<Product[]>('/api/v1/products', { headers: this.headers(session) });
  }

  createProduct(session: CounterSession, body: Omit<Product, 'id'>): Observable<Product> {
    return this.http.post<Product>('/api/v1/products', body, { headers: this.headers(session) });
  }

  receiveStock(session: CounterSession, productId: number, quantityReceived: number): Observable<{ quantityOnHand: number }> {
    return this.http.post<{ quantityOnHand: number }>(`/api/v1/products/${productId}/receipts`, { quantityReceived }, { headers: this.headers(session) });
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

  createInvoice(session: CounterSession, saleId: number): Observable<Invoice> {
    return this.http.post<Invoice>(`/api/v1/sales/${saleId}/invoice`, null, { headers: this.headers(session) });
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
    if (body?.code && body.detail) {
      return `${body.code}: ${body.detail}`;
    }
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
