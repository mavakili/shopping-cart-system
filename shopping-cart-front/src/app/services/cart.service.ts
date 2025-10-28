import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { Cart, CartSummary, CartItem, Category, HealthResponse } from '../models';

/**
 * Shopping Cart Service
 */
@Injectable({
  providedIn: 'root'
})
export class CartService {
  
  // Backend API URL
  private readonly API_URL = 'http://localhost:8081/api/cart';
  private readonly BASE_URL = 'http://localhost:8081';
  
  private cartSubject = new BehaviorSubject<Cart>({ items: [] });
  public cart$ = this.cartSubject.asObservable();
  
  private summarySubject = new BehaviorSubject<CartSummary | null>(null);
  public summary$ = this.summarySubject.asObservable();

  constructor(private http: HttpClient) {}

  getCurrentCart(): Cart {
    return this.cartSubject.value;
  }
  addItem(item: CartItem): void {
    const currentCart = this.getCurrentCart();
    const existingItemIndex = currentCart.items.findIndex(
      existingItem => existingItem.name === item.name && existingItem.category === item.category
    );

    if (existingItemIndex >= 0) {
      currentCart.items[existingItemIndex].quantity += item.quantity;
    } else {
      currentCart.items.push({ ...item });
    }

    this.cartSubject.next({ ...currentCart });
    this.calculateCartTotal().subscribe();
  }

  updateItemQuantity(itemIndex: number, quantity: number): void {
    const currentCart = this.getCurrentCart();
    
    if (itemIndex >= 0 && itemIndex < currentCart.items.length) {
      if (quantity > 0) {
        currentCart.items[itemIndex].quantity = quantity;
      } else {
        currentCart.items.splice(itemIndex, 1);
      }
      
      this.cartSubject.next({ ...currentCart });
      this.calculateCartTotal().subscribe();
    }
  }

  removeItem(itemIndex: number): void {
    const currentCart = this.getCurrentCart();
    
    if (itemIndex >= 0 && itemIndex < currentCart.items.length) {
      currentCart.items.splice(itemIndex, 1);
      this.cartSubject.next({ ...currentCart });
      
      if (currentCart.items.length > 0) {
        this.calculateCartTotal().subscribe();
      } else {
        this.summarySubject.next(null);
      }
    }
  }

  clearCart(): void {
    this.cartSubject.next({ items: [] });
    this.summarySubject.next(null);
  }

  calculateCartTotal(): Observable<CartSummary> {
    const currentCart = this.getCurrentCart();
    
    return new Observable<CartSummary>(observer => {
      if (currentCart.items.length === 0) {
        const emptySummary: CartSummary = {
          items: [],
          originalSubtotal: 0,
          totalDiscount: 0,
          discountedSubtotal: 0,
          salesTaxAmount: 0,
          totalCost: 0,
          salesTaxRate: 0
        };
        this.summarySubject.next(emptySummary);
        observer.next(emptySummary);
        observer.complete();
        return;
      }

      this.http.post<CartSummary>(`${this.API_URL}/calculate`, currentCart)
        .subscribe({
          next: (summary) => {
            this.summarySubject.next(summary);
            observer.next(summary);
            observer.complete();
          },
          error: (error) => {
            observer.error(error);
          }
        });
    });
  }

  healthCheck(): Observable<HealthResponse> {
    return this.http.get<HealthResponse>(`${this.BASE_URL}/actuator/health`);
  }
}