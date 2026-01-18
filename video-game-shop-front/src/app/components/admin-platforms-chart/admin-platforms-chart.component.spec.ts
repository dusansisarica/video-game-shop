import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdminPlatformsChartComponent } from './admin-platforms-chart.component';

describe('AdminPlatformsChartComponent', () => {
  let component: AdminPlatformsChartComponent;
  let fixture: ComponentFixture<AdminPlatformsChartComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ AdminPlatformsChartComponent ]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AdminPlatformsChartComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
