import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-user-card',
  templateUrl: './user-card.component.html',
  styleUrls: ['./user-card.component.css']
})
export class UserCardComponent {

  @Input() userTier : any;
  @Input() userEmail : any;
  @Input() userPoints : any;
  nextTierPoints : any;

  get progressPercentage(): number {
    if (this.userTier == "BRONZE") {
      const percent = (this.userPoints / 800) * 100;
      this.nextTierPoints = 800;
      return Math.min(percent, 100); // da ne pređe 100%
    }
    else if (this.userTier == "SILVER") {
      const percent = (this.userPoints / 2000) * 100;
      this.nextTierPoints = 2000;
      return Math.min(percent, 100); // da ne pređe 100%
    }
    else if (this.userTier == "GOLD") {
      const percent = (this.userPoints / this.userPoints) * 100;
      return Math.min(percent, 100); // da ne pređe 100%
    }
    return 0;
  }

  get progressColor(): string {
    switch (this.userTier.toLowerCase()) {
      case 'silver': return '#C0C0C0';
      case 'gold': return '#FFD700';
      case 'platinum': return '#E5E4E2';
      default: return '#cd7f32'; // bronze
    }
  }


}
