import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, BehaviorSubject, throwError } from 'rxjs';
import { catchError, tap, map } from 'rxjs/operators';
import { Order, CreateOrderRequest, UpdateOrderStatusRequest, OrderStatus } from '../models/order.model';
import { ORDERS_ENDPOINT } from '../config/var';


@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private readonly API_URL = ORDERS_ENDPOINT;

  private ordersSubject = new BehaviorSubject<Order[]>([]);
  public orders$ = this.ordersSubject.asObservable();

  private loadingSubject = new BehaviorSubject<boolean>(false);
  public loading$ = this.loadingSubject.asObservable();

  private errorSubject = new BehaviorSubject<string | null>(null);
  public error$ = this.errorSubject.asObservable();

  constructor(private http: HttpClient) {}

  /**
   * Load all orders and update the state
   */
  loadOrders(): Observable<Order[]> {
    this.loadingSubject.next(true);
    this.errorSubject.next(null);

    return this.http.get<Order[]>(this.API_URL).pipe(
      tap(orders => {
        this.ordersSubject.next(orders);
        this.loadingSubject.next(false);
      }),
      catchError(error => {
        this.handleError(error);
        this.loadingSubject.next(false);
        return throwError(() => error);
      })
    );
  }

  /**
   * Get a single order by ID
   */
  getOrderById(id: string): Observable<Order> {
    return this.http.get<Order>(`${this.API_URL}/${id}`).pipe(
      catchError(this.handleError.bind(this))
    );
  }

  /**
   * Create a new order
   */
  createOrder(request: CreateOrderRequest): Observable<Order> {
    this.loadingSubject.next(true);
    this.errorSubject.next(null);

    return this.http.post<Order>(this.API_URL, request).pipe(
      tap(order => {
        const currentOrders = this.ordersSubject.value;
        this.ordersSubject.next([order, ...currentOrders]);
        this.loadingSubject.next(false);
      }),
      catchError(error => {
        this.handleError(error);
        this.loadingSubject.next(false);
        return throwError(() => error);
      })
    );
  }

  /**
   * Update order status
   */
  updateOrderStatus(id: string, status: OrderStatus): Observable<Order> {
    this.loadingSubject.next(true);
    this.errorSubject.next(null);

    const request: UpdateOrderStatusRequest = { status };

    return this.http.patch<Order>(`${this.API_URL}/${id}/status`, request).pipe(
      tap(updatedOrder => {
        const currentOrders = this.ordersSubject.value;
        const updatedOrders = currentOrders.map(order =>
          order.id === id ? updatedOrder : order
        );
        this.ordersSubject.next(updatedOrders);
        this.loadingSubject.next(false);
      }),
      catchError(error => {
        this.handleError(error);
        this.loadingSubject.next(false);
        return throwError(() => error);
      })
    );
  }

  /**
   * Get orders filtered by status (client-side filtering from cache)
   */
  getOrdersByStatus(status: OrderStatus): Observable<Order[]> {
    return this.orders$.pipe(
      map(orders => orders.filter(order => order.status === status))
    );
  }

  /**
   * Get orders by customer email
   */
  getOrdersByCustomer(email: string): Observable<Order[]> {
    return this.http.get<Order[]>(`${this.API_URL}/customer/${email}`).pipe(
      catchError(this.handleError.bind(this))
    );
  }

  /**
   * Clear the error state
   */
  clearError(): void {
    this.errorSubject.next(null);
  }

  /**
   * Handle HTTP errors
   */
  private handleError(error: HttpErrorResponse): Observable<never> {
    let errorMessage = 'An error occurred';

    if (error.error instanceof ErrorEvent) {
      // Client-side error
      errorMessage = `Error: ${error.error.message}`;
    } else {
      // Server-side error
      errorMessage = error.error?.message || `Error Code: ${error.status}\nMessage: ${error.message}`;
    }

    this.errorSubject.next(errorMessage);
    return throwError(() => new Error(errorMessage));
  }
}
