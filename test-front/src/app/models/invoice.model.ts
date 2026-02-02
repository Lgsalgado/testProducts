import { Product } from './product.model';

export interface Invoice {
  id?: number;
  customer: string;
  items: InvoiceItem[];
  total: number;
}

export interface InvoiceItem {
  product: Product;
  quantity: number;
}