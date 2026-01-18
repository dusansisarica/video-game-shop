import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdminGenresChartComponent } from './admin-genres-chart.component';

describe('AdminGenresChartComponent', () => {
  let component: AdminGenresChartComponent;
  let fixture: ComponentFixture<AdminGenresChartComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ AdminGenresChartComponent ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AdminGenresChartComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
