import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject, takeUntil } from 'rxjs';

import { CartService } from '../../services/cart.service';
import { Cart, CartSummary, CartItem, Category, CATEGORY_DATA } from '../../models';
import { CartItemComponent } from '../cart-item/cart-item.component';
import { CartSummaryComponent } from '../cart-summary/cart-summary.component';

@Component({
  selector: 'app-shopping-cart',
  standalone: true,
  imports: [CommonModule, FormsModule, CartItemComponent, CartSummaryComponent],
  templateUrl: './shopping-cart.component.html',
  styleUrls: ['./shopping-cart.component.css']
})
export class ShoppingCartComponent implements OnInit, OnDestroy {
  
  cart: Cart = { items: [] };
  cartSummary: CartSummary | null = null;
  isBackendConnected = false;
  
  newItem: CartItem = {
    name: '',
    price: 0.01,
    quantity: 1,
    category: Category.ELECTRONICS
  };
  
  categories = CATEGORY_DATA;
  
  private destroy$ = new Subject<void>();

  constructor(private cartService: CartService) {}

  ngOnInit(): void {
    this.cartService.cart$
      .pipe(takeUntil(this.destroy$))
      .subscribe(cart => {
        this.cart = cart;
      });

    this.cartService.summary$
      .pipe(takeUntil(this.destroy$))
      .subscribe(summary => {
        this.cartSummary = summary;
      });

    this.checkBackendHealth();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  checkBackendHealth(): void {
    this.cartService.healthCheck()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (response) => {
          this.isBackendConnected = response && response.status === 'UP';
        },
        error: (error) => {
          this.isBackendConnected = false;
        }
      });
  }

  addItemToCart(): void {
    if (this.isValidNewItem()) {
      const itemToAdd: CartItem = {
        name: this.newItem.name.trim(),
        price: Number(this.newItem.price),
        quantity: Number(this.newItem.quantity),
        category: this.newItem.category
      };

      this.cartService.addItem(itemToAdd);
      this.resetNewItemForm();
    }
  }

  private isValidNewItem(): boolean {
    return this.newItem.name.trim() !== '' &&
           this.newItem.price > 0 &&
           this.newItem.quantity > 0;
  }

  private resetNewItemForm(): void {
    this.newItem = {
      name: '',
      price: 0.01,
      quantity: 1,
      category: Category.ELECTRONICS
    };
  }

  onItemQuantityChange(index: number, quantity: number): void {
    this.cartService.updateItemQuantity(index, quantity);
  }

  onItemRemove(index: number): void {
    this.cartService.removeItem(index);
  }

  clearCart(): void {
    if (confirm('Are you sure you want to clear the entire cart?')) {
      this.cartService.clearCart();
    }
  }

  recalculateCart(): void {
    if (this.cart.items.length > 0) {
      this.cartService.calculateCartTotal()
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          error: (error) => {
            alert('Error connecting to backend. Please check if the server is running.');
          }
        });
    } else {
      alert('Cart is empty. Add some items first.');
    }
  }
}