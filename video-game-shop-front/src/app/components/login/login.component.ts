import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Route, Router } from '@angular/router';
import { ActivatedRoute } from '@angular/router';

import { AuthService } from 'src/app/services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {

  loginForm: FormGroup;
  message: String = "";
  messageType: String = "";
  forgotPasswordMode = false;

  constructor(private fb: FormBuilder, private authService: AuthService, private router: Router, private route: ActivatedRoute) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }

  ngOnInit(): void {
      this.route.queryParams.subscribe(params => {
      if (params['verified'] === 'true') {
      this.message = 'Uspešno ste verifikovali nalog. Sada se možete prijaviti.';
      this.messageType = "success";
      } else if (params['verified'] === 'false') {
      this.message = 'Verifikacija nije uspela. Pokušajte ponovo ili kontaktirajte podršku.';
      this.messageType = "error";
      }
      else {
        this.message = '';
        this.messageType = '';
      }
    });

    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['']
    });
  }

  onLoginSubmit() {
    if (this.loginForm.valid) {
      if (!this.forgotPasswordMode) {
          const emailValue = this.loginForm.get('email')?.value;
        const passwordValue = this.loginForm.get('password')?.value;
        const body = {
          email: emailValue,
          password: passwordValue,
        }
        this.authService.login(body).subscribe(data => {
          localStorage.setItem('jwt', data.accessToken);
          localStorage.setItem('role', data.role[0].name);
          console.log(localStorage.getItem('jwt'));
          if (data.role[0].name == "ROLE_USER") {
            this.router.navigate(['home']);;
          }
          if (data.role[0].name == "ROLE_ADMIN") {
            this.router.navigate(['profile/game-settings']);
          }
          if (data.role[0].name == "ROLE_MANAGER") {
            this.router.navigate(['profile/central-inventory']);
          }
          if (data.role[0].name == "ROLE_STAFF") {
            this.router.navigate(['profile/inventory-settings']);
          }
          if (data.role[0].name == "ROLE_KURIR") {
            this.router.navigate(['profile/kurir'])
          }

        });
      }
      else {
        console.log("AAAAAAAAAAA")
        this.authService.resetPasswordLink(this.loginForm.get('email')?.value).subscribe();
      }
    }
  }

  toggleForgotPassword() {
    this.forgotPasswordMode = !this.forgotPasswordMode;
  }


}

