import { Component, Input } from '@angular/core';
import { UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { DiscountService } from 'src/app/services/discount.service';
import { FeaturedGamesService } from 'src/app/services/featured-games.service';
import { PriceService } from 'src/app/services/price.service';

@Component({
  selector: 'app-group-discount',
  templateUrl: './group-discount.component.html',
  styleUrls: ['./group-discount.component.css']
})
export class GroupDiscountComponent {

  selectedGames: number[] = [];
  games: any[] = [];
  validateForm!: UntypedFormGroup;

  constructor(private fb: UntypedFormBuilder, private gameService: FeaturedGamesService, private discountService: DiscountService) { }

  ngOnInit(): void {
    this.initForm();
  }

  initForm(): void {
    this.getGames();
    this.validateForm = this.fb.group({
      discountName: ['', Validators.required],
      discountType: ['discountOnly', Validators.required],
      priceRange: [null],
      discountValue: [null],
      selectedGames: [[]], 
      selectedGenres: [[]],
      selectedPlatforms: [[]],
      discountTarget: ['']
    });
  }

  genreOptions: string[] = [
    "ACTION",
    "ADVENTURE",
    "RPG",
    "FPS",
    "TPS",
    "SIMULATION",
    "STRATEGY",
    "SPORT",
    "HORROR",
    "PLATFORMER",
    "PUZZLE",
    "FIGHTING",
    "RACING",
    "MMO"
  ];

  platformOptions: string[] = [
    "PC",
    "PS5",
    "PS4",
    "XboxSeriesX",
    "XboxSeriesS",
    "XboxOne",
    "NintendoSwitch",
    "Nintendo3DS",
    "PSP",
    "VR"
  ];



  onGameSelectionChange(event: any) {
    const selectedGames = this.validateForm.value.selectedGames as number[];
    const value = +event.target.value;

    if (event.target.checked) {
      this.validateForm.patchValue({
        selectedGames: [...selectedGames, value]
      });
    } else {
      this.validateForm.patchValue({
        selectedGames: selectedGames.filter(id => id !== value)
      });
    }
  }

  onGenreSelectionChange(event: any) {
    const selectedGenres = this.validateForm.value.selectedGenres as string[];
    const value = event.target.value;

    if (event.target.checked) {
      this.validateForm.patchValue({
        selectedGenres: [...selectedGenres, value]
      });
    } else {
      this.validateForm.patchValue({
        selectedGenres: selectedGenres.filter(id => id !== value)
      });
    }
  }

  onPlatformSelectionChange(event: any) {
    const selectedPlatforms = this.validateForm.value.selectedPlatforms as string[];
    const value = event.target.value;

    if (event.target.checked) {
      this.validateForm.patchValue({
        selectedPlatforms: [...selectedPlatforms, value]
      });
    } else {
      this.validateForm.patchValue({
        selectedPlatforms: selectedPlatforms.filter(id => id !== value)
      });
    }
  }

  saveDiscount() {
    // Logic to save the discount
  }

  closeModal() {
  }

  getGames() {
    this.gameService.getAllGames(1).subscribe(data => {
      this.games = data.games;
      console.log(this.games);
    });
  }

  submitForm() {
    if (this.validateForm.invalid) {
      console.log('Form is invalid');
      return;
    }
    const groupActionDto = {
      discountDto : {
        name: this.validateForm.value.discountName,
        actionType: this.validateForm.value.discountType,
        discountValue: this.validateForm.value.discountValue,
        startDate: this.validateForm.value.priceRange ? this.validateForm.value.priceRange[0] : null,
        endDate: this.validateForm.value.priceRange ? this.validateForm.value.priceRange[1] : null,
      },
      gameIds: this.validateForm.value.selectedGames,
      platforms: this.validateForm.value.selectedPlatforms,
      genres: this.validateForm.value.selectedGenres
    }
    this.discountService.makeGroupAction(groupActionDto).subscribe(response => {
      console.log('Group action created successfully:', response);
    }, error => {
      console.error('Error creating group action:', error);
    });
    console.log(groupActionDto);
  }

}
