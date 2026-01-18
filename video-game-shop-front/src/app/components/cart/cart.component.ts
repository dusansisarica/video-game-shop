import { Component, OnInit } from '@angular/core';
import { Observable } from 'rxjs';
import { CartService } from 'src/app/services/cart.service';
import { FeaturedGamesService } from 'src/app/services/featured-games.service';
import { OrderService } from 'src/app/services/order.service';
import { UserService } from 'src/app/services/user.service';
import {
  trigger,
  state,
  style,
  transition,
  animate
} from '@angular/animations';


@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: ['./cart.component.css'],
    animations: [
    trigger('fadeSlide', [
      state('hidden', style({
        opacity: 0,
        transform: 'translateX(50px)',
        display: 'none'
      })),
      state('visible', style({
        opacity: 1,
        transform: 'translateX(0)',
        display: 'block'
      })),
      transition('hidden => visible', [
        style({ display: 'block' }),
        animate('400ms ease-out')
      ]),
      transition('visible => hidden', [
        animate('300ms ease-in', style({
          opacity: 0,
          transform: 'translateX(50px)'
        }))
      ])
    ])
  ]

})
export class CartComponent implements OnInit {

  cart: any;
  user: any;
  map = new Map();
  changeInfo: any = null;
  showForm = false;
  showSuccessMessage = false;
  showConfirmModal = false;




  constructor(private cartService: CartService, private orderService: OrderService, private videoGameService: FeaturedGamesService, 
    private userService: UserService
  ) { }

  ngOnInit(): void {
    this.getCart();
    this.getUser();
  }

  getCart(): void {
    // Call your cart service to get the user's cart
    this.cartService.getCart().subscribe(cart => {
      this.cart = cart;
      console.log(this.cart);
    });
  }

  getUser(): void {
    this.userService.getLoggedInUser().subscribe(data => {
      this.user = data;
    })
  }

  removeItem(id : any) : void {
    console.log(id)
    this.cartService.removeItem(id).subscribe(cart => {
      this.cart = cart;
    });
  }

  getUserTier() {
    if (this.cart.userTier == "SILVER") {
      return "SILVER";
    }
    if (this.cart.userTier == "GOLD") {
      return "GOLD";
    }
    return "BRONZE"

  }

  getTotalPrice() {
    let total = this.cart.totalPrice;
    // for (const cartItem of this.cart.cartItems) {
    //   total += cartItem.game.price.price * cartItem.quantity;
    //   console.log(cartItem)
    // }
    if (this.cart.userTier == "SILVER") {
      total *= 0.95; // 5% popusta
    }
    if (this.cart.userTier == "GOLD") {
      total *= 0.90; // 10% popusta
    }

    return total.toFixed(2);
  }

  hasItems() {
    return this.cart.cartItems.length !== 0
  }

  buy() {
    if (this.checkUserData()){
    this.orderService.makeOrder().subscribe( data =>
      {
          this.showConfirmModal = false;
          this.showSuccessMessage = true;
          setTimeout(() => {
            this.showSuccessMessage = false;
          }, 3000);

        this.getCart();
      }
    );
    }
    else {
      console.log("POPUNI PODATKE")
      this.toggleForm();
    }
  }

  checkUserData() {
    if (this.user.name == null || this.user.name == "" || this.user.surname == null || this.user.surname == "" 
      || this.user.address.address == "" || this.user.address.city.name == "" || this.user.address.city.countryDto.name == ""
    ){
      this.changeInfo = false;
      return false;
    }
    this.changeInfo = true;
    return true;
  }

  saveUserData() {
    console.log(this.user)
    const body = {
      email: this.user.email,
      name: this.user.name,
      surname: this.user.surname,
      address: {
        address: this.user.address.address,
        city: {
          countryDto: {
            name: this.user.address.city.countryDto.name,
          },
          name: this.user.address.city.name,
        },
      },
      jwt: ""
    }
    this.userService.changeUserDetails(body).subscribe(data => {
      this.changeInfo = true;
          this.showForm = false;

    })
  }

  getTotalQuantity() {
    this.cart.cartItems.forEach((cartItem: { game: { ID: any; }; }) => {
      let quantity;
      this.videoGameService.getTotalQuantity(cartItem.game.ID).subscribe(data => {
        quantity = data;
      })
      this.map.set(cartItem.game.ID, quantity)
    });
    console.log(this.map);

  }

  toggleForm() {
    this.showForm = !this.showForm;
    console.log("ToggleForm")
  }

  openConfirmModal() {
  this.showConfirmModal = true;
}

closeModal() {
  this.showConfirmModal = false;
}



}
