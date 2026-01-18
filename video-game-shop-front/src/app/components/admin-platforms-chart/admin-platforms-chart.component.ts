import { Component, OnInit } from '@angular/core';
import { ChartData, ChartOptions, ChartType } from 'chart.js';
import { GenrePlatformSalesDto } from 'src/app/dto/genrePlatformSalesdto';
import { AdminService } from 'src/app/services/admin.service';

@Component({
  selector: 'app-admin-platforms-chart',
  templateUrl: './admin-platforms-chart.component.html',
  styleUrls: ['./admin-platforms-chart.component.css']
})
export class AdminPlatformsChartComponent implements OnInit {

  // platformsData: ChartData<'pie'> = { labels: [], datasets: [{ data: [], backgroundColor: [] }] };
  // options: ChartOptions<'pie'> = { responsive: true };

  platformsData?: ChartData<'pie', number[], string>; // ⚠ jasno naglašavamo number[] i string za labels
  chartType: ChartType = 'pie';
  options: ChartOptions<'pie'> = { responsive: true, maintainAspectRatio: false };
  
  constructor(private adminService: AdminService) {}

  ngOnInit() {
    this.adminService.getTopPlatforms().subscribe((data: GenrePlatformSalesDto[]) => {
      this.platformsData = {
        labels: data.map(p => p.name),
        datasets: [
          {
            data: data.map(p => p.totalSold),
            backgroundColor: data.map((_, i) => `hsl(${i * 50}, 70%, 50%)`)
          }
        ]
      };
    });
  }
}
