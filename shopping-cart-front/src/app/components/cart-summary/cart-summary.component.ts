import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CartSummary } from '../../models';

/**
 * Cart Summary Component
 * Displays detailed breakdown of cart totals, discounts, and taxes
 */
@Component({
  selector: 'app-cart-summary',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './cart-summary.component.html',
  styleUrls: ['./cart-summary.component.css']
})
export class CartSummaryComponent {
  @Input() summary!: CartSummary;

  /**
   * Format currency display
   */
  formatCurrency(amount: number): string {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(amount);
  }

  /**
   * Format percentage display
   * Backend sends rate as 8.500 for 8.5%, so we don't multiply by 100
   */
  formatPercentage(rate: number): string {
    return rate.toFixed(1) + '%';
  }

  /**
   * Check if there are any discounts applied
   */
  hasDiscounts(): boolean {
    return this.summary.totalDiscount > 0;
  }
}