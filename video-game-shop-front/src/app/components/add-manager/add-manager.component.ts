import { Component, Input, OnInit } from '@angular/core';
import { UntypedFormBuilder, UntypedFormGroup } from '@angular/forms';
import { UserService } from 'src/app/services/user.service';

@Component({
  selector: 'app-add-manager',
  templateUrl: './add-manager.component.html',
  styleUrls: ['./add-manager.component.css']
})
export class AddManagerComponent implements OnInit {

  @Input() userType!: string;
  validateForm!: UntypedFormGroup;
  constructor(private fb: UntypedFormBuilder, private userService : UserService) { }

  ngOnInit(): void {
        console.log(this.userType)

    this.validateForm = this.fb.group({
      name: [null],
      surname: [null],
      email: [null],
    });
  }

  submitForm(): void {
    if (this.userType == "manager"){
      this.userService.registerManager(this.validateForm.value).subscribe();
    }
    if (this.userType == "courier"){
      this.userService.registerCourier(this.validateForm.value).subscribe();
    }
  }

}
