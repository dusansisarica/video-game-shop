import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AdminService {

  private baseUrl = environment.baseUrl;
  constructor(private http: HttpClient) { }

  public getSoldGames(): Observable<any> {
    return this.http.get(this.baseUrl + `api/admin/sales`);
  }

  public getTopGenres(): Observable<any> {
    return this.http.get(this.baseUrl + `api/admin/genres`);
  }

  public getTopPlatforms(): Observable<any> {
    return this.http.get(this.baseUrl + `api/admin/platforms`);
  }

  public downloadSalesReport(from: any, to: any): Observable<Blob> {
    // from = '2025-01-01';
    // to = '2026-01-01';
    
    return this.http.get(this.baseUrl +`api/report/pdf?from=${from}&to=${to}`, { responseType: 'blob' });
  }



}
