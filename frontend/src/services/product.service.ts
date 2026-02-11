import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, BehaviorSubject, throwError } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { Product } from '../models/product.model';
import { PRODUCTS_ENDPOINT } from '../config/var';


@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private readonly API_URL = PRODUCTS_ENDPOINT;

  private productsSubject = new BehaviorSubject<Product[]>([]);
  public products$ = this.productsSubject.asObservable();

  private loadingSubject = new BehaviorSubject<boolean>(false);
  public loading$ = this.loadingSubject.asObservable();

  private errorSubject = new BehaviorSubject<string | null>(null);
  public error$ = this.errorSubject.asObservable();

  constructor(private http: HttpClient) {}

  /**
   * Load all products and update the state
   */
  loadProducts(): Observable<Product[]> {
    this.loadingSubject.next(true);
    this.errorSubject.next(null);

    return this.http.get<Product[]>(this.API_URL).pipe(
      tap(products => {
        this.productsSubject.next(products);
        this.loadingSubject.next(false);
      }),
      catchError(error => {
        this.handleError(error);
        this.loadingSubject.next(false);
        return throwError(() => error);
      })
    );
  }
  clearError(): void {
    this.errorSubject.next(null);
  }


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
