import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormArray, Validators, ReactiveFormsModule } from '@angular/forms';
import { DropdownModule } from 'primeng/dropdown';
import { InputNumberModule } from 'primeng/inputnumber';
import { ButtonModule } from 'primeng/button';
import { TableModule } from 'primeng/table';
import { CardModule } from 'primeng/card';
import { ToastModule } from 'primeng/toast';
import { MessageService } from 'primeng/api';
import { ProductService } from '../../services/product.service';
import { InvoiceService } from '../../services/invoice.service';
import { Product } from '../../models/product.model';
import { Invoice, InvoiceItem } from '../../models/invoice.model';

@Component({
  selector: 'app-invoice-create',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    DropdownModule,
    InputNumberModule,
    ButtonModule,
    TableModule,
    CardModule,
    ToastModule
  ],
  templateUrl: './invoice-create.component.html',
  styleUrls: ['./invoice-create.component.scss']
})
export class InvoiceCreateComponent implements OnInit {
  invoiceForm: FormGroup;
  products: Product[] = [];
  loading: boolean = false;

  constructor(
    private fb: FormBuilder,
    private productService: ProductService,
    private invoiceService: InvoiceService,
    private messageService: MessageService
  ) {
    this.invoiceForm = this.fb.group({
      customer: ['', Validators.required],
      items: this.fb.array([])
    });
  }

  ngOnInit(): void {
    this.loadProducts();
    this.addItem();
  }

  get items(): FormArray {
    return this.invoiceForm.get('items') as FormArray;
  }

  get totalAmount(): number {
    let total = 0;
    this.items.controls.forEach(control => {
      const product = control.get('product')?.value;
      const quantity = control.get('quantity')?.value;
      if (product && quantity) {
        total += product.price * quantity;
      }
    });
    return total;
  }

  loadProducts() {
    this.productService.getProducts().subscribe({
      next: (data) => (this.products = data),
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Error al cargar productos' })
    });
  }

  createItem(): FormGroup {
    return this.fb.group({
      product: [null, Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]]
    });
  }

  addItem() {
    this.items.push(this.createItem());
  }

  removeItem(index: number) {
    this.items.removeAt(index);
  }

  printInvoice() {
    window.print();
  }

  createInvoice() {
    if (this.invoiceForm.invalid) {
      this.messageService.add({ severity: 'warn', summary: 'Atención', detail: 'Por favor completa todos los campos requeridos', life: 5000 });
      return;
    }

    this.loading = true;
    const formValue = this.invoiceForm.value;
    
    const items: InvoiceItem[] = formValue.items.map((item: any) => {
      return {
        product: item.product,
        quantity: item.quantity
      };
    });

    const invoice: Invoice = {
      customer: formValue.customer,
      items: items,
      total: this.totalAmount
    };

    this.invoiceService.createInvoice(invoice).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Éxito', detail: 'Factura creada correctamente', life: 5000 });
        this.invoiceForm.reset();
        this.items.clear();
        this.addItem();
        this.loading = false;
      },
      error: (err) => {
        console.error(err);
        let errorDetail = 'Error al crear la factura';
        if (err.error && err.error.message) {
            errorDetail = err.error.message;
        }
        this.messageService.add({ severity: 'error', summary: 'Error', detail: errorDetail, life: 5000 });
        this.loading = false;
      }
    });
  }
}