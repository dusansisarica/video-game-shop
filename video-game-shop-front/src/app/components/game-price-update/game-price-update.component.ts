import { DatePipe } from '@angular/common';
import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { AbstractControl, UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { DiscountService } from 'src/app/services/discount.service';
import { FeaturedGamesService } from 'src/app/services/featured-games.service';
import { PriceService } from 'src/app/services/price.service';


@Component({
  selector: 'app-game-price-update',
  templateUrl: './game-price-update.component.html',
  styleUrls: ['./game-price-update.component.css']
})
export class GamePriceUpdateComponent implements OnInit {


  @Output() updateModalWidth = new EventEmitter<number>();
  @Input() gameId: any;
  validateForm!: UntypedFormGroup;
  price: any;
  activeDiscounts: any;
  activeDiscountsGame: any[] = [];


  constructor(private fb: UntypedFormBuilder, private discountService: DiscountService, private priceService: PriceService, private videoGameService: FeaturedGamesService) {
    // this.validateForm = this.fb.group({
    //   updateType: ['priceAndDiscount'],
    //   discountType: [null],
    //   price: [null],
    //   priceRange: [null],
    //   discountValidityRange: [null],
    //   discountValue: [null],
    // });
  }

  ngOnInit(): void {
    this.initForm();
    this.getPrice();
    this.getActiveDiscounts();
    const initialType = this.validateForm.get('updateType')?.value;
    this.updateModalWidth.emit(initialType === 'activeDiscounts' ? 1100 : 600);

    // Reaguj na promene
    this.validateForm.get('updateType')?.valueChanges.subscribe(value => {
      this.updateModalWidth.emit((value === 'activeDiscounts' && this.activeDiscountsGame.length > 0) ? 1100 : 600);
    });

  }

  initForm(): void {
    this.validateForm = this.fb.group({
      updateType: ['priceOnly'],
      discountType: [null],
      price: [null],
      priceRange: [null],
      discountValidityRange: [null],
      discountValue: [null],
    });
    this.validateForm.get('updateType')?.valueChanges.subscribe(value => {
      this.updateDateRangeValidation(value);
    });

    this.validateForm.get('priceRange')?.valueChanges.subscribe(() => {
      this.updateDateRangeValidation(this.validateForm.get('updateType')?.value);
    });

    this.discountService.getActiveDiscounts().subscribe(discounts => {
      console.log(discounts);
      this.activeDiscounts = discounts;
    });
  }

  updateDateRangeValidation(updateType: string): void {
  const discountRangeControl = this.validateForm.get('discountValidityRange');

  if (!discountRangeControl) return;

  if (updateType === 'discountOnly') {
    // Ograniči datume na osnovu trenutne cene (this.price)
    if (this.price?.startDate && this.price?.endDate) {
      discountRangeControl.setValidators([
        Validators.required,
        (control) => this.dateRangeValidator(control, this.price.startDate, this.price.endDate)
      ]);
    } else {
      discountRangeControl.setValidators([Validators.required]);
    }

  } else if (updateType === 'priceAndDiscount') {
    const priceRange = this.validateForm.get('priceRange')?.value;
    if (priceRange) {
      discountRangeControl.setValidators([
        Validators.required,
        // (control) => this.dateRangeValidator(control, priceRange[0], priceRange[1])
      ]);
    } else {
      discountRangeControl.setValidators([Validators.required]);
    }

  } else if (updateType === 'priceOnly') {
    // Ako je samo cena, popust nije relevantan – ukloni validatore
    discountRangeControl.clearValidators();
  }

  discountRangeControl.updateValueAndValidity();
}

  dateRangeValidator(control: AbstractControl, startDate: Date, endDate: Date): { [key: string]: any } | null {
    if (!control.value) {
      return null;
    }
    const [rangeStart, rangeEnd] = control.value;
    if (rangeStart < startDate || rangeEnd > endDate) {
      return { 'dateRangeInvalid': true };
    }
    return null;
  }

  disabledDate = (current: Date): boolean => {
    if (!this.price) {
      return false; // Ако цена није учитана, дозволи све датуме
    }
    if (this.validateForm.get('updateType')?.value === 'discountOnly' && this.price) {
      // Онемогућите датуме изван опсега this.price
      // return new Date(current).getTime() < new Date(this.price.startDate).getTime()
      //   || new Date(current).getTime() > new Date(this.price.endDate).getTime();
      console.log(this.price.startDate + this.price.endDate)
      return current < this.price.startDate || current > this.price.endDate;
    } else if (this.validateForm.get('updateType')?.value === 'priceAndDiscount') {
      const priceRange = this.validateForm.get('priceRange')?.value;
      if (priceRange && priceRange[0] && priceRange[1]) {
        // Онемогућите датуме изван опсега priceValidityRange
        return new Date(current).getTime() < new Date(priceRange[0]).getTime()
          || new Date(current).getTime() > new Date(priceRange[1]).getTime();
      }
    }
    return false;
  };

  submitForm() {
    console.log("AAAAAAAAAAAAAA22")
          console.log(this.validateForm.valid);

    if (this.validateForm.valid) {
      console.log("VALIDNOO");
      if (this.validateForm.value.updateType === 'discountOnly') {
        const discount = {
          id: this.validateForm.value.discountType,
          name: this.validateForm.value.discountType,
          // actionType: this.validateForm.value.discountType,
          discountValue: this.validateForm.value.discountValue,
          startDate: this.validateForm.value.discountValidityRange[0],
          endDate: this.validateForm.value.discountValidityRange[1],
        }
        console.log(discount);
        this.discountService.addDiscount(discount, this.gameId).subscribe();

      } else if (this.validateForm.value.updateType === 'priceAndDiscount') {
        let startDate: Date | null = null;
        let endDate: Date | null = null;
        if (this.validateForm.value.discountValidityRange) {
          [startDate, endDate] = this.validateForm.value.discountValidityRange;
          const price = {
            price: this.validateForm.value.price,
            startDate: this.validateForm.value.priceRange[0],
            // endDate: this.validateForm.value.priceValidityRange[1],
            action: {
              id: this.validateForm.value.discountType,
              name: this.validateForm.value.discountType,
              actionType: this.validateForm.value.discountType,
              discountValue: this.validateForm.value.discountValue,
              startDate: startDate,
              endDate: endDate,
            }
          }
          console.log(price);
          this.priceService.makePrice(price, this.gameId).subscribe();
        }
      }
        else {
          console.log("AAAAAAAAAAAAAAAAAAAA")
          const price = {
            price: this.validateForm.value.price,
            startDate: this.validateForm.value.priceRange,
            endDate: null,
            action: {
              id: this.validateForm.value.discountType,
              name: this.validateForm.value.discountType,
              actionType: null,
              discountValue: null,
              startDate: null,
              endDate: null,
            }
          }
          console.log(price);
          this.priceService.makePrice(price, this.gameId).subscribe();

        }

        console.log('Form is not valid');
      }

    }


  getPrice() {
    this.videoGameService.getGameById(this.gameId).subscribe(
      (game: any) => {
        this.price = game.price;
        // Осигурајте да су датуми правилно парсирани
        if (this.price) {
          this.price.startDate = new Date(this.price.startDate);
          this.price.endDate = new Date(this.price.endDate);
        }
        this.updateDateRangeValidation(this.validateForm.get('updateType')?.value);
      },
      (error: any) => {
        console.error('Greška pri dobijanju cene igre:', error);
      }
    );
  }

    disabledDate2 = (current: Date): boolean => {
    if (!current) return false;
    const today = new Date();
    today.setHours(0, 0, 0, 0); 
    return current.getTime() < today.getTime();
  };

  getActiveDiscounts() {
    this.discountService.getDiscountsByGame(this.gameId).subscribe({
      next: (data) => {
        console.log(data)
        this.activeDiscountsGame = data;
      },
      error: (err) => {
        console.error('Greška pri učitavanju popusta:', err);
      }
    });
  }

  getTagColor(type: string): string {
  switch (type) {
    case 'PERCENTAGE_DISCOUNT':
      return 'green';
    case 'BUY_TWO_GET_ONE_FREE':
      return 'blue';
    case 'NO_DISCOUNT':
      return 'default';
    default:
      return 'purple';
  }
}

deleteDiscount(id: number) {
  this.discountService.deleteDiscountForGame(this.gameId, id).subscribe({
    next: (data) => {
        this.activeDiscountsGame = data;
    },
    error: (err) => {
      console.error('Greška pri brisanju popusta:', err);
    }
  });

}
}


