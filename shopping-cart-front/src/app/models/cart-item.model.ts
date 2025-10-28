import { Category } from './category.model';

/**
 * Cart item model matching backend CartItem
 */
export interface CartItem {
  name: string;
  price: number;
  quantity: number;
  category: Category;
}