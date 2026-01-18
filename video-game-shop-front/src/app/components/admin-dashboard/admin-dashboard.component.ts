import { Component } from '@angular/core';
import { ChartData, ChartOptions } from 'chart.js';
import { GameSalesDto } from 'src/app/dto/gamesalesdto';
import { AdminService } from 'src/app/services/admin.service';
import { FormsModule } from '@angular/forms';
import { NzModalModule } from 'ng-zorro-antd/modal';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { from } from 'rxjs';


@Component({
  selector: 'app-admin-dashboard',
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})

export class AdminDashboardComponent {
  topGamesData: ChartData<'bar'> = { labels: [], datasets: [{ data: [], label: 'Sold Copies', backgroundColor: '#4CAF50', borderColor: '#388E3C',     // boja ivice
      borderWidth: 1
 }] };
  options: ChartOptions = { responsive: true };
  selected = "";
  isVisible = false;
  fromDate!: Date;
  toDate!: Date;
  loading = false;



  constructor(private adminService : AdminService){}

  ngOnInit(): void {
    //this.getSoldGames();
  this.adminService.getSoldGames().subscribe((data: GameSalesDto[]) => {
    console.log(data); // proveri da li ima vrednosti
    this.topGamesData = {
      labels: data.map(g => g.title),
      datasets: [
        { data: data.map(g => g.totalSold), label: 'Sold Copies', backgroundColor: '#4CAF50', borderColor: '#388E3C', borderWidth: 1  }
      ]
    };
  });

  this.options = {
    responsive: true,
    plugins: {
      legend: { display: false },
    }
  };
  this.selected = "games";
}

  set(string : string) {
    this.selected = string;
  }

  getSoldGames() {
    this.adminService.getSoldGames().subscribe((data: GameSalesDto[]) => {
      console.log(data);
      this.topGamesData.labels = data.map(g => g.title);
      this.topGamesData.datasets[0].data = data.map(g => g.totalSold);
      console.log(this.topGamesData)
    });
  }

  showReportModal(): void {
    console.log("KLIK")
    this.isVisible = true;
  }

  handleCancel(): void {
    this.isVisible = false;
  }


  downloadReport() {
    if (!this.fromDate || !this.toDate) {
      alert('Molimo izaberite oba datuma.');
      return;
    }

      // const params = {
      //   from: this.fromDate.toISOString().split('T')[0], // 2025-10-01
      //   to: this.toDate.toISOString().split('T')[0]      // 2025-10-10
      // };
      const fromStr = this.formatDate(this.fromDate);
      const toStr = this.formatDate(this.toDate);


      console.log(fromStr, toStr)

    this.adminService.downloadSalesReport(fromStr, toStr).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'sales-report-2025-2026.pdf';
        a.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err) => {
        console.error(err);
        alert('Došlo je do greške pri preuzimanju izveštaja.');
      }

    });
  }

  private formatDate(date: Date): string {
  const year = date.getFullYear();
  const month = (date.getMonth() + 1).toString().padStart(2, '0');
  const day = date.getDate().toString().padStart(2, '0');
  return `${year}-${month}-${day}`;
}

}
