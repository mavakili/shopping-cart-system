import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CartItem } from '../../models';

/**
 * Cart Item Component
 * Displays individual cart item with edit/remove functionality
 */
@Component({
  selector: 'app-cart-item',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './cart-item.component.html',
  styleUrls: ['./cart-item.component.css']
})
export class CartItemComponent {
  @Input() item!: CartItem;
  @Input() index!: number;
  
  @Output() quantityChange = new EventEmitter<{index: number, quantity: number}>();
  @Output() remove = new EventEmitter<number>();

  /**
   * Handle quantity change
   */
  onQuantityChange(event: Event): void {
    const target = event.target as HTMLInputElement;
    const newQuantity = Number(target.value);
    if (newQuantity > 0) {
      this.quantityChange.emit({ index: this.index, quantity: newQuantity });
    }
  }

  /**
   * Handle item removal
   */
  onRemove(): void {
    if (confirm(`Remove ${this.item.name} from cart?`)) {
      this.remove.emit(this.index);
    }
  }

  /**
   * Calculate item total (client-side helper)
   */
  getItemTotal(): number {
    return this.item.price * this.item.quantity;
  }

  /**
   * Format currency display
   */
  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(amount);
  }
}