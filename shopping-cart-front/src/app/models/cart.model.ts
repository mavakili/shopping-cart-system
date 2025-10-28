import { CartItem } from './cart-item.model';

export interface Cart {
  items: CartItem[];
}

export interface ItemSummary {
  name: string;
  category: string;
  price: number;
  quantity: number;
  itemTotal: number;
  discountPercentage: number;
  discountAmount: number;
  discountedTotal: number;
}

export interface CartSummary {
  items: ItemSummary[];
  originalSubtotal: number;
  totalDiscount: number;
  discountedSubtotal: number;
  salesTaxAmount: number;
  totalCost: number;
  salesTaxRate: number;
}