import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from 'src/app/services/auth.service';

@Component({
  selector: 'app-password-reset',
  templateUrl: './password-reset.component.html',
  styleUrls: ['./password-reset.component.css']
})
export class PasswordResetComponent {
  token: string = '';
  newPassword: string = '';
  confirmPassword: string = '';
  message: string = '';
  success = false;
  registrationForm: FormGroup;


  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private fb: FormBuilder
  ) {
    this.registrationForm = this.fb.group({
      newPassword: ['', Validators.required],
      confirmPassword: ['', Validators.required]
    });

  }

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      this.token = params['token'];
      console.log(this.token)
    });
  }

  resetPassword(): void {
    this.newPassword = this.registrationForm.get('newPassword')?.value
      this.confirmPassword = this.registrationForm.get('confirmPassword')?.value

    if (this.newPassword !== this.confirmPassword) {
      this.message = 'Lozinke se ne poklapaju.';
      this.success = false;
      return;
    }

    this.authService.resetPassword(this.token, this.newPassword).subscribe({
      next: () => {
        this.message = 'Lozinka je uspešno promenjena!';
        this.success = true;
          this.router.navigate(['login']);;
      },
      error: (err) => {
        this.message = err.error || 'Nevažeći ili istekao token.';
        this.success = false;
      }
    });
  }

}
