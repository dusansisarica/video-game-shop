import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';

@Component({
  selector: 'app-pagination',
  templateUrl: './pagination.component.html',
  styleUrls: ['./pagination.component.css']
})
export class PaginationComponent implements OnInit {
  @Input() totalNumber : any;
  @Input() currentPage : any;
  @Output() dataEvent = new EventEmitter<any>();
  @Input() pageSize : any;

  constructor() { }

  ngOnInit(): void {
    if (this.pageSize == null) {
      this.pageSize = 10;
    }
  }

  changePage(page : any){
    this.dataEvent.emit(page);
  }

}
