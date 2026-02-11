import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { OrderService } from '../../../services/order.service';
import { Order, OrderStatus } from '../../../models/order.model';
import { Subject, takeUntil } from 'rxjs';

@Component({
  selector: 'app-order-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './order-list.component.html',
  styleUrls: ['./order-list.component.css']
})
export class OrderListComponent implements OnInit, OnDestroy {
  orders$ = this.orderService.orders$;
  loading$ = this.orderService.loading$;
  error$ = this.orderService.error$;

  selectedStatus: string = 'ALL';
  filteredOrders: Order[] = [];
  orderStatuses = Object.values(OrderStatus);

  private destroy$ = new Subject<void>();

  constructor(private orderService: OrderService) {}

  ngOnInit(): void {
    this.loadOrders();

    // Subscribe to orders and apply filtering
    this.orders$.pipe(takeUntil(this.destroy$)).subscribe(orders => {
      this.applyFilter(orders);
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadOrders(): void {
    this.orderService.loadOrders().subscribe();
  }

  onStatusFilterChange(): void {
    this.orders$.pipe(takeUntil(this.destroy$)).subscribe(orders => {
      this.applyFilter(orders);
    });
  }

  private applyFilter(orders: Order[]): void {
    if (this.selectedStatus === 'ALL') {
      this.filteredOrders = orders;
    } else {
      this.filteredOrders = orders.filter(
        order => order.status === this.selectedStatus
      );
    }
  }

  updateOrderStatus(order: Order, newStatus: OrderStatus): void {
    if (order.id && confirm(`Change order status to ${newStatus}?`)) {
      this.orderService.updateOrderStatus(order.id, newStatus).subscribe({
        next: () => {
          console.log('Order status updated successfully');
        },
        error: (error) => {
          console.error('Error updating order status:', error);
        }
      });
    }
  }

  getStatusClass(status?: OrderStatus): string {
    switch (status) {
      case OrderStatus.PENDING:
        return 'status-pending';
      case OrderStatus.CONFIRMED:
        return 'status-confirmed';
      case OrderStatus.PROCESSING:
        return 'status-processing';
      case OrderStatus.SHIPPED:
        return 'status-shipped';
      case OrderStatus.DELIVERED:
        return 'status-delivered';
      case OrderStatus.CANCELLED:
        return 'status-cancelled';
      default:
        return '';
    }
  }

  getAvailableStatusTransitions(currentStatus?: OrderStatus): OrderStatus[] {
    if (!currentStatus) return [];

    switch (currentStatus) {
      case OrderStatus.PENDING:
        return [OrderStatus.CONFIRMED, OrderStatus.CANCELLED];
      case OrderStatus.CONFIRMED:
        return [OrderStatus.PROCESSING, OrderStatus.CANCELLED];
      case OrderStatus.PROCESSING:
        return [OrderStatus.SHIPPED, OrderStatus.CANCELLED];
      case OrderStatus.SHIPPED:
        return [OrderStatus.DELIVERED];
      case OrderStatus.DELIVERED:
      case OrderStatus.CANCELLED:
        return []; // Terminal states
      default:
        return [];
    }
  }

  trackByOrderId(index: number, order: Order): string {
    return order.id || index.toString();
  }

  formatDate(dateString?: string): string {
    if (!dateString) return 'N/A';
    return new Date(dateString).toLocaleString();
  }

  getTotalItems(order: Order): number {
    return order.items.reduce((sum, item) => sum + item.quantity, 0);
  }
}
