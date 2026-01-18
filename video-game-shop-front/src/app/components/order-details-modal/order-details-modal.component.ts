import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { OrderService } from 'src/app/services/order.service';

@Component({
  selector: 'app-order-details-modal',
  templateUrl: './order-details-modal.component.html',
  styleUrls: ['./order-details-modal.component.css']
})
export class OrderDetailsModalComponent implements OnInit {

  @Input() order!: any;
  @Output() dataEvent = new EventEmitter<any>();
  @Output() loadingStart = new EventEmitter<any>();
  @Output() loadingDone = new EventEmitter<any>();


  constructor(private orderService: OrderService) { }

  ngOnInit(): void {
  }

  getTotalPrice() {

    return this.order.totalPrice.toFixed(2);
  }

  getTotalForItem(quantity: any, price: any) {
    return (price * quantity).toFixed(2);
  }

  ship() {
    this.loadingStart.emit()
    this.orderService.ship(this.order).subscribe({
          next: () => {
      // Kada ship uspe, osveži broj novih porudžbina
      this.orderService.refreshNewOrdersCount();
    },

      complete: () => this.dataEvent.emit()
    }
    );

  }

  getTier() {
    if (this.order.user.loyaltyPoints.tier == "SILVER"){
      return "Ostvareni popust 5%"
    }
        if (this.order.user.loyaltyPoints.tier == "GOLD"){
      return "Ostvareni popust 10%"
    }
    return ""
  }

}
