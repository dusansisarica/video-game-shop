import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { environment } from 'src/environments/environment';

@Injectable({
  providedIn: 'root'
})
export class OrderService {

  private baseUrl = environment.baseUrl;

  private newOrdersCountSource = new BehaviorSubject<number>(0);
  newOrdersCount$ = this.newOrdersCountSource.asObservable();

  constructor(private http: HttpClient) { }

  public makeOrder(): Observable<any> {
    return this.http.post(this.baseUrl + `api/order`, {});
  }

  public getUsersOrders(): Observable<any> {
    return this.http.get(this.baseUrl + `api/order`);
  }

  public getAll(filterStatus? : string): Observable<any> {
    let queryParams = new HttpParams();
  
    if (filterStatus){
      queryParams = queryParams.append('sortBy', filterStatus);

    }

    return this.http.get(this.baseUrl + `api/order/all`, {params: queryParams});
  }

  public ship(body : any): Observable<any> {
    return this.http.put(this.baseUrl + `api/order/ship`, body);
  }

  updateNewOrdersCount(count: number) {
    this.newOrdersCountSource.next(count);
  }


  refreshNewOrdersCount() {
    this.getAll().subscribe((orders) => {
      const count = orders.filter((o: { orderStatus: string; }) => o.orderStatus === "PENDING").length;
      this.updateNewOrdersCount(count);
    });
  }

  public getShippedOrders(searchQuery : any): Observable<any> {
     let queryParams = new HttpParams();
  
    queryParams = queryParams.append('searchQuery', searchQuery);

    return this.http.get(this.baseUrl + `api/order/shipped`, {params: queryParams});
  }

  public deliverOrder(id : any): Observable<any>{
     return this.http.put(this.baseUrl + `api/order/deliver/${id}`, {});

  }

  public failureOrder(id : any, failureReason : string): Observable<any> {
         return this.http.put(this.baseUrl + `api/order/failed/${id}`, {failureReason});

  }

}
