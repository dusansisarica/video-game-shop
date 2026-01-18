import { Component } from '@angular/core';
import { OrderService } from 'src/app/services/order.service';

@Component({
  selector: 'app-delivery',
  templateUrl: './delivery.component.html',
  styleUrls: ['./delivery.component.css']
})
export class DeliveryComponent {

  items : any;
  inputValue: string = "";
  isModalVisible = false;
  selectedOrderId: number | null = null;
  failureReason: string = "";


  constructor(private orderService : OrderService){

  }


  ngOnInit(): void {
    this.getShippedOrders();
  }

  getShippedOrders() {
    
    this.orderService.getShippedOrders(this.inputValue).subscribe((data) => {
      this.items = data;
    })
  }

  setDelivered(orderId : any) {
    this.orderService.deliverOrder(orderId).subscribe((data) => {
      this.items = data;
    })
  }

  openFailedModal(orderId: number) {
  this.selectedOrderId = orderId;
  this.isModalVisible = true;
}

handleCancel() {
  this.isModalVisible = false;
  this.failureReason = "";
}

submitFailureReason() {
  if (!this.failureReason.trim()) {
    alert('Morate uneti razlog neuspešne dostave!');
    return;
  }

  this.orderService.failureOrder(this.selectedOrderId, this.failureReason).subscribe(() => {
    this.isModalVisible = false;
    this.failureReason = "";
    this.getShippedOrders();
  });
}



}
