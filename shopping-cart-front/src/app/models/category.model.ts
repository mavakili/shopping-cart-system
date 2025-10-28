export enum Category {
  ELECTRONICS = 'ELECTRONICS',
  CLOTHING = 'CLOTHING',
  GROCERIES = 'GROCERIES',
  BOOKS = 'BOOKS',
  TOYS = 'TOYS'
}

export interface CategoryInfo {
  name: Category;
  displayName: string;
  discountPercentage: number;
}

export const CATEGORY_DATA: CategoryInfo[] = [
  { name: Category.ELECTRONICS, displayName: 'Electronics', discountPercentage: 10.0 },
  { name: Category.CLOTHING, displayName: 'Clothing', discountPercentage: 15.0 },
  { name: Category.GROCERIES, displayName: 'Groceries', discountPercentage: 5.0 },
  { name: Category.BOOKS, displayName: 'Books', discountPercentage: 12.0 },
  { name: Category.TOYS, displayName: 'Toys', discountPercentage: 8.0 }
];