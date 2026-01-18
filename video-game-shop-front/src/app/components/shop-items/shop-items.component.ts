import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { NzMessageService } from 'ng-zorro-antd/message';
import { CartService } from 'src/app/services/cart.service';
import { DiscountService } from 'src/app/services/discount.service';
import { FeaturedGamesService } from 'src/app/services/featured-games.service';
import { WishListService } from 'src/app/services/wish-list.service';
import { ActivatedRoute } from '@angular/router';


@Component({
  selector: 'app-shop-items',
  templateUrl: './shop-items.component.html',
  styleUrls: ['./shop-items.component.css']
})
export class ShopItemsComponent implements OnInit {
  games!: any[]
  totalNumber: any;
  genres!: String[];
  platforms!: String[];
  genresSelected: String[] = [];
  platformsSelected: String[] = [];
  gameId!: any;
  inputValue: string = "";
  totalQuantity!: any;
  platformMenuOpen = false;  // Koristi se za otvaranje/zatvaranje platform menija
  genreMenuOpen = false;     // Koristi se za otvaranje/zatvaranje žanrova
  sortMenuOpen = false;
  sortBy = 'title';
  sortDirection = 'asc';
  likedGames: number[] = [];



  constructor(private videoGameService: FeaturedGamesService,
    private wishListService: WishListService,
    private router: Router,
    private cartService: CartService,
    private message: NzMessageService,
    private discountService: DiscountService,
    private route: ActivatedRoute) { }

  ngOnInit(): void {
    // if (!window.location.hash) {
    //   window.location.href = window.location.href + '#loaded';
    //   window.location.reload();
    // }
    this.getGames([], []);
    this.getGenres();
    this.getPlatforms();
    this.getWishList();

  }

  getGenres() {
    this.videoGameService.getGenres().subscribe(data => {
      this.genres = data;
      console.log("GENRES: " + this.genres)
    })
  }

  getPlatforms() {
    this.videoGameService.getPlatforms().subscribe(data => {
      this.platforms = data;
    })
  }

  getWishList() {
    this.wishListService.getAllProducts().subscribe(data => {
      this.likedGames = data.map((item: any) => item.product.ID);
    });
  }

  checkLiked(gameId: number): boolean {
    return this.likedGames.includes(gameId);
  }


  toggleSortMenu() {
    this.sortMenuOpen = !this.sortMenuOpen;
    this.platformMenuOpen = false;  // Zatvara meni za platforme ako je otvoren
    this.genreMenuOpen = false;  // Zatvara meni za žanrove ako
  }


getGames(genres: String[], platforms: String[]) {
  this.route.queryParams.subscribe(params => {
    const discountId = params['discount'];

    if (discountId) {
      this.discountService.getGamesByDiscount(discountId).subscribe(games => {
        this.games = games;
      });
    } else {
      this.videoGameService
        .getAllWithParams(1, genres, platforms, this.inputValue, this.sortBy, this.sortDirection)
        .subscribe(data => {
          this.games = data.games;
          this.totalNumber = data.totalSize;
        });
    }
  });
}


  sortGames() {
    this.getGames(this.genresSelected, this.platformsSelected);
  }

  getSearch() {
    this.getData(1);
  }

  addGenre(genre: any) {
    const index = this.genresSelected.indexOf(genre);       // Find the index of the target item
    if (index !== -1) {
      this.genresSelected.splice(index, 1); // Remove one item at the found index
    }
    else {
      this.genresSelected.push(genre);
    }
    console.log(this.genresSelected);
    this.getGames(this.genresSelected, this.platformsSelected);
  }

  addPlatform(platform: any) {
    const index = this.platformsSelected.indexOf(platform);       // Find the index of the target item
    if (index !== -1) {
      this.platformsSelected.splice(index, 1); // Remove one item at the found index
    }
    else {
      this.platformsSelected.push(platform);
    }
    //console.log(this.genresSelected);
    this.getGames(this.genresSelected, this.platformsSelected)
  }

  getData(page: any) {
    console.log(page);
    this.videoGameService.getAllWithParams(page, this.genresSelected, this.platformsSelected, this.inputValue, this.sortBy, this.sortDirection).subscribe(data => {
      this.games = data.games;
      this.totalNumber = data.totalSize;
      window.scrollTo({ top: 0, behavior: 'smooth' });
    })
  }

  togglePlatformMenu(): void {
    this.platformMenuOpen = !this.platformMenuOpen;  // Menja stanje menija za platforme
    this.genreMenuOpen = false;  // Zatvara meni za žanrove ako je otvoren
    this.sortMenuOpen = false;  // Zatvara meni za sortiranje ako je
  }

  toggleGenreMenu(): void {
    this.genreMenuOpen = !this.genreMenuOpen;  // Menja stanje menija za žanrove
    this.platformMenuOpen = false;  // Zatvara meni za platforme ako je otvoren
    this.sortMenuOpen = false;  // Zatvara meni za sortiranje ako je
  }


  wishList(id: any) {
    if (this.likedGames.includes(id)) {
      this.message.create('warning', `Već ste dodali ovu igru u listu želja!`);
      return;
    }
    this.wishListService.addToWishList(id).subscribe( () => {
      this.getWishList();});
    this.message.create('success', `Uspešno dodato!`)

  }

  showDetails(id: any) {
    this.router.navigate([`games/${id}`])
  }

  isVisible = false;
  quantity!: any;


  buy(id: any) {
    this.gameId = id;
    this.isVisible = true
    this.getTotalQuantity();
  }

  handleCancel() {
    this.isVisible = false;
    this.quantity = ""
  }

  handleOk() {
    if (this.quantity != null && this.quantity != 0) {
      const body = {
        "game": {
          "id": this.gameId
        },
        "quantity": this.quantity
      }
      this.cartService.addToCart(body).subscribe()
    }
    this.isVisible = false;
    this.message.create('success', `Uspešno dodato!`)
    this.quantity = ""
  }

  isUser() {
    return (localStorage.getItem("role") == "ROLE_USER")
  }

  getTotalQuantity() {
    return this.videoGameService.getTotalQuantity(this.gameId).subscribe(data => {
      console.log(data);
      this.totalQuantity = data;
    });
  }

  isSelected(platform: String): boolean {
    console.log("Selektovano je " + this.platformsSelected.includes(platform))
    return this.platformsSelected.includes(platform);
  }

  isSelectedGenre(genre: String): boolean {
    console.log("Selektovano je " + this.genresSelected.includes(genre))
    return this.genresSelected.includes(genre);
  }

  checkForPercentageDiscount(game: any): boolean {
    if (game.discounts && game.discounts.length > 0) {
      return game.discounts[0].actionType === 'PERCENTAGE_DISCOUNT';
    }
    return false;
  }

  checkFor2Plus1Action(game: any): boolean {
    if (game.discounts && game.discounts.length > 0) {
      return game.discounts[0].actionType === 'BUY_ONE_GET_ONE_FREE';
    }
    return false;
  }

  getActiveDiscount(game: any) {
  const today = new Date();

  const active = game.discounts?.filter((discount: any) => {
    const start = new Date(discount.startDate);
    const end = new Date(discount.endDate);
    return start <= today && today <= end;
  });

  if (!active || active.length === 0) return null;

  return active.reduce((max: any, current: any) =>
    current.discountValue > max.discountValue ? current : max
  );
}


}
