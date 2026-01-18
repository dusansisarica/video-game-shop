import { Component, OnInit } from '@angular/core';
import { OrderService } from 'src/app/services/order.service';
import { ReviewService } from 'src/app/services/review.service';

@Component({
  selector: 'app-user-profile',
  templateUrl: './user-profile.component.html',
  styleUrls: ['./user-profile.component.css']
})
export class UserProfileComponent implements OnInit {

  constructor(private orderService : OrderService, private reviewService : ReviewService) { }

  newOrdersCount = 0;
  newCommentsCount = 0;

  ngOnInit(): void {
  this.orderService.newOrdersCount$.subscribe(count => {
    this.newOrdersCount = count;
  });
    this.reviewService.newCommentsCount$.subscribe(count => {
    this.newCommentsCount = count;
  });



  this.orderService.refreshNewOrdersCount();
  this.reviewService.refreshNewCommentsCount();
  // this.getReviewsNumber();
  }

  
  isUser() {
    return (localStorage.getItem("role") == "ROLE_USER")
  }

  isAdmin() {
    return (localStorage.getItem("role") == "ROLE_ADMIN")
  }

  isStaff() {
    return (localStorage.getItem("role") == "ROLE_STAFF")
  }

  isManager() {
    return (localStorage.getItem("role") == "ROLE_MANAGER")
  }
  isKurir() {
    return (localStorage.getItem("role") == "ROLE_KURIR")
  }


  checkUnshippedOrders() {
      this.orderService.getAll().subscribe(data => {
        this.newOrdersCount = data.filter((order: { orderStatus: string; }) => order.orderStatus === "PENDING").length;
      })
  }
  

}
