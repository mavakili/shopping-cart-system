export * from './category.model';
export * from './cart-item.model';
export * from './cart.model';

export interface HealthResponse {
  status: 'UP' | 'DOWN' | 'OUT_OF_SERVICE' | 'UNKNOWN';
}