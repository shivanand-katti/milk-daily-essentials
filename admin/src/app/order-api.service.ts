import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';

export type AdminOrder = {
  id: number; order_number: string; status: string; subtotal: number;
  delivery_fee: number; discount_amount: number; total_amount: number;
  customer_note: string | null; placed_at: string;
  customer_name: string; customer_phone: string; customer_email: string | null;
  address_line1: string; address_line2: string | null; area: string;
  city: string; state: string; postal_code: string; delivery_instructions: string | null;
};
export type AdminOrderItem = {
  product_name: string; sku: string; unit: string; unit_price: number;
  quantity: number; line_total: number;
};

@Injectable({ providedIn: 'root' })
export class OrderApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiBaseUrl + '/admin/orders';

  list(username: string, password: string): Observable<AdminOrder[]> {
    return this.http.get<AdminOrder[]>(this.baseUrl, { headers: this.headers(username, password) });
  }
  items(username: string, password: string, id: number): Observable<AdminOrderItem[]> {
    return this.http.get<AdminOrderItem[]>(this.baseUrl + '/' + id + '/items', { headers: this.headers(username, password) });
  }
  updateStatus(username: string, password: string, id: number, status: string): Observable<unknown> {
    return this.http.patch(this.baseUrl + '/' + id + '/status', { status }, { headers: this.headers(username, password) });
  }
  private headers(username: string, password: string): HttpHeaders {
    return new HttpHeaders({ Authorization: 'Basic ' + btoa(username + ':' + password) });
  }
}
