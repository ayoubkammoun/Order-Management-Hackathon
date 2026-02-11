import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, FormArray, Validators, ReactiveFormsModule } from '@angular/forms';
import { OrderService } from '../../../services/order.service';
import { ProductService } from '../../../services/product.service';
import { CreateOrderRequest, OrderItem } from '../../../models/order.model';

@Component({
  selector: 'app-create-order',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './create-order.component.html',
  styleUrls: ['./create-order.component.css']
})
export class CreateOrderComponent implements OnInit {
  orderForm: FormGroup;
  loading$ = this.orderService.loading$;
  error$ = this.orderService.error$;
  products$ = this.productService.products$;
  successMessage: string | null = null;

  constructor(
    private fb: FormBuilder,
    private orderService: OrderService,
    private productService: ProductService
  ) {
    this.orderForm = this.fb.group({
      customerName: ['', [Validators.required, Validators.minLength(2)]],
      customerEmail: ['', [Validators.required, Validators.email]],
      items: this.fb.array([this.createItemFormGroup()])
    });
  }

  ngOnInit(): void {
    // Load products on component initialization
    this.productService.loadProducts().subscribe();
  }

  get items(): FormArray {
    return this.orderForm.get('items') as FormArray;
  }

  createItemFormGroup(): FormGroup {
    return this.fb.group({
      productId: ['', [Validators.required]],
      productName: ['', [Validators.required]],
      quantity: [1, [Validators.required, Validators.min(1)]],
      price: [0, [Validators.required, Validators.min(0)]]
    });
  }

  onProductChange(index: number, event: Event): void {
    const selectElement = event.target as HTMLSelectElement;
    const productId = selectElement.value;

    this.productService.products$.subscribe(products => {
      const selectedProduct = products.find(p => p.id === productId);
      if (selectedProduct) {
        const itemFormGroup = this.items.at(index) as FormGroup;
        itemFormGroup.patchValue({
          productId: selectedProduct.id,
          productName: selectedProduct.name,
          price: selectedProduct.price
        });
      }
    }).unsubscribe();
  }

  addItem(): void {
    this.items.push(this.createItemFormGroup());
  }

  removeItem(index: number): void {
    if (this.items.length > 1) {
      this.items.removeAt(index);
    }
  }

  onSubmit(): void {
    if (this.orderForm.valid) {
      const request: CreateOrderRequest = this.orderForm.value;

      this.orderService.createOrder(request).subscribe({
        next: (order) => {
          this.successMessage = "Order created successfully!";
          this.orderForm.reset();
          this.items.clear();
          this.items.push(this.createItemFormGroup());

          setTimeout(() => {
            this.successMessage = null;
          }, 5000);
        },
        error: (error) => {
          console.error('Error creating order:', error);
        }
      });
    } else {
      this.markFormGroupTouched(this.orderForm);
    }
  }

  private markFormGroupTouched(formGroup: FormGroup | FormArray): void {
    Object.keys(formGroup.controls).forEach(key => {
      const control = formGroup.get(key);
      control?.markAsTouched();

      if (control instanceof FormGroup || control instanceof FormArray) {
        this.markFormGroupTouched(control);
      }
    });
  }

  clearError(): void {
    this.orderService.clearError();
  }
}
