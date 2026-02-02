import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { InputNumberModule } from 'primeng/inputnumber';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { MessageService, ConfirmationService } from 'primeng/api';
import { ProductService } from '../../services/product.service';
import { Product } from '../../models/product.model';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    TableModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    InputNumberModule,
    ToastModule,
    ConfirmDialogModule
  ],
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.scss']
})
export class ProductListComponent implements OnInit {
  products: Product[] = [];
  productDialog: boolean = false;
  productForm: FormGroup;
  submitted: boolean = false;
  isEdit: boolean = false;
  currentProductId?: number;

  constructor(
    private productService: ProductService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private fb: FormBuilder
  ) {
    this.productForm = this.fb.group({
      name: ['', Validators.required],
      price: [0, [Validators.required, Validators.min(0)]],
      stock: [0, [Validators.required, Validators.min(0)]]
    });
  }

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts() {
    this.productService.getProducts().subscribe({
      next: (data) => (this.products = data),
      error: (err) => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Error al cargar productos' })
    });
  }

  openNew() {
    this.productForm.reset();
    this.submitted = false;
    this.productDialog = true;
    this.isEdit = false;
  }

  editProduct(product: Product) {
    this.productForm.patchValue(product);
    this.currentProductId = product.id;
    this.productDialog = true;
    this.isEdit = true;
  }

  deleteProduct(product: Product) {
    this.confirmationService.confirm({
      message: '¿Estás seguro de que quieres eliminar ' + product.name + '?',
      header: 'Confirmar',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        if (product.id) {
          this.productService.deleteProduct(product.id).subscribe({
            next: () => {
              this.products = this.products.filter((val) => val.id !== product.id);
              this.messageService.add({ severity: 'success', summary: 'Éxito', detail: 'Producto Eliminado' });
            },
            error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Error al eliminar producto' })
          });
        }
      }
    });
  }

  saveProduct() {
    this.submitted = true;

    if (this.productForm.valid) {
      const productData: Product = this.productForm.value;

      if (this.isEdit && this.currentProductId) {
        this.productService.updateProduct(this.currentProductId, productData).subscribe({
          next: (updatedProduct) => {
            const index = this.products.findIndex((p) => p.id === this.currentProductId);
            this.products[index] = updatedProduct;
            this.messageService.add({ severity: 'success', summary: 'Éxito', detail: 'Producto Actualizado' });
            this.productDialog = false;
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Error al actualizar producto' })
        });
      } else {
        this.productService.createProduct(productData).subscribe({
          next: (newProduct) => {
            this.products.push(newProduct);
            this.messageService.add({ severity: 'success', summary: 'Éxito', detail: 'Producto Creado' });
            this.productDialog = false;
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'Error al crear producto' })
        });
      }
    }
  }

  hideDialog() {
    this.productDialog = false;
    this.submitted = false;
  }
}