import { Component, OnInit } from '@angular/core';
import { ChartData, ChartOptions, ChartType } from 'chart.js';
import { GenrePlatformSalesDto } from 'src/app/dto/genrePlatformSalesdto';
import { AdminService } from 'src/app/services/admin.service';

@Component({
  selector: 'app-admin-genres-chart',
  templateUrl: './admin-genres-chart.component.html',
  styleUrls: ['./admin-genres-chart.component.css']
})
export class AdminGenresChartComponent implements OnInit {

  // genresData: ChartData<'pie'> = { labels: [], datasets: [{ data: [], backgroundColor: [] }] };
  // options: ChartOptions<'pie'> = { responsive: true };
genresData?: ChartData<'pie', number[], string>; 
chartType: ChartType = 'pie';
options: ChartOptions<'pie'> = { responsive: true,
  maintainAspectRatio: false,
  
  

// layout: {
//     padding: {
//       top: 10,
//       bottom: 10,
//       left: 10,
//       right: 10
//     }
//   }
 };

  constructor(private adminService: AdminService) {}

ngOnInit(): void {
  this.adminService.getTopGenres().subscribe((data: GenrePlatformSalesDto[]) => {
    this.genresData = {
      labels: data.map(g => g.name),
      datasets: [
        {
          data: data.map(g => g.totalSold), // number[]
          backgroundColor: data.map((_, i) => `hsl(${i * 50}, 70%, 50%)`)
        }
      ],

    };
  });
}



//   ngOnInit() {
//   this.adminService.getTopGenres().subscribe((data: GenrePlatformSalesDto[]) => {
//     this.genresData = {
//       labels: data.map(g => g.name),
//       datasets: [{
//         data: data.map(g => g.totalSold),
//         backgroundColor: data.map((_, i) => `hsl(${i * 50}, 70%, 50%)`)
//       }]
//     };
//   });
// }

}
