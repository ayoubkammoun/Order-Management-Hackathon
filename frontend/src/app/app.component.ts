import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { OrderListComponent } from './components/order-list/order-list.component';
import { CreateOrderComponent } from './components/create-order/create-order.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, OrderListComponent, CreateOrderComponent],
  template: `
    <div class="min-vh-100 d-flex flex-column">
      <!-- Navbar -->
      <nav class="navbar navbar-expand-lg navbar-dark bg-dark shadow-lg">
        <div class="container-fluid">
          <a class="navbar-brand fw-bold" href="#">
            <i class="bi bi-box-seam me-2"></i>
            Order Management
          </a>
        </div>
      </nav>

      <!-- Hero Header -->
      <div class="bg-white shadow-sm py-4">
        <div class="container">
          <h1 class="display-6 fw-bold text-center mb-2" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent;">
            Order Management System
          </h1>
        </div>
      </div>

      <!-- Main Content -->
      <main class="flex-grow-1 py-4">
        <div class="container-fluid px-4">
          <div class="row g-4">
            <!-- Create Order Section -->
            <div class="col-12 col-lg-4">
              <app-create-order></app-create-order>
            </div>

            <!-- Orders List Section -->
            <div class="col-12 col-lg-8">
              <app-order-list></app-order-list>
            </div>
          </div>
        </div>
      </main>

      <!-- Footer -->
      <footer class="bg-dark text-white py-3 mt-auto">
        <div class="container text-center">
          2026 &copy; Order Management System. All rights reserved.
        </div>
      </footer>
    </div>
  `,
  styles: [`
    /* Minimal component-specific styles - Bootstrap handles most styling */
  `]
})
export class AppComponent {
  title = 'Order Management';
}
