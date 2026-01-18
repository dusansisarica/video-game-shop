import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from 'src/environments/environment';

@Injectable({
  providedIn: 'root'
})
export class DiscountService {
  private baseUrl = environment.baseUrl;
  constructor(private http: HttpClient) { }

  public addDiscount(discount: any, id: any): Observable<any> {
    return this.http.post(this.baseUrl + `api/discount/${id}`, discount);
  }

  public makeGroupAction(discountData: any): Observable<any> {
    return this.http.post(this.baseUrl + 'api/discount', discountData);
  }

  public getActiveDiscounts(): Observable<any> {
    return this.http.get(this.baseUrl + 'api/discount');
  }

  public getGamesByDiscount(id: any): Observable<any> {
    return this.http.get(this.baseUrl + `api/discount/${id}/games`);
  }

  public getDiscountsByGame(id: any): Observable<any> {
    return this.http.get(this.baseUrl + `api/games/${id}/active-discounts`);
  }

  public deleteDiscountForGame(gameId: any, discountId: any): Observable<any> {
    return this.http.delete(this.baseUrl + `api/games/${gameId}/${discountId}`);
  }

}
