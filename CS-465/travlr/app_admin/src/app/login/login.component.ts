import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthenticationService } from '../services/authentication.service';
import { User } from '../models/user';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent implements OnInit {

  // Signals hold the error message and the button's disabled state
  public formError = signal('');
  public submitted = signal(false);

  // Only email and password are needed to log in
  credentials = {
    email: '',
    password: ''
  }

  constructor(
    private router: Router,
    private authenticationService: AuthenticationService
  ) { }

  ngOnInit(): void {
  }

  public onLoginSubmit(): void {
    this.formError.set('');
    if (!this.credentials.email || !this.credentials.password) {
      this.formError.set('Email and password are required, please try again');
    } else {
      this.doLogin();
    }
  }

  private doLogin(): void {
    let newUser = {
      name: '',
      email: this.credentials.email
    } as User;

    this.submitted.set(true);
    this.authenticationService.login(newUser, this.credentials.password)
      .subscribe({
        next: () => {
          // Token is saved; go back to the trip list
          this.router.navigate(['']);
        },
        error: (error: any) => {
          // 401 = wrong email or password, anything else = server problem
          this.submitted.set(false);
          this.credentials.password = '';
          this.formError.set(error.status === 401
            ? 'Incorrect email or password'
            : 'Login failed, is the Express server running?');
        }
      });
  }
}
