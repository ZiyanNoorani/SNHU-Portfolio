import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthenticationService } from '../services/authentication.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css',
})
export class NavbarComponent implements OnInit {

  constructor(
    private authenticationService: AuthenticationService,
    private router: Router
  ) { }

  ngOnInit() { }

  public isLoggedIn(): boolean {
    return this.authenticationService.isLoggedIn();
  }

  // Shown next to Log Out so it's clear who is signed in
  public currentUserEmail(): string {
    return this.authenticationService.getCurrentUser().email;
  }

  // Clear the token and send the user back to the trip list,
  // where the Add/Edit buttons are now hidden
  public onLogout(event?: Event): void {
    event?.preventDefault();
    this.authenticationService.logout();
    this.router.navigate(['']);
  }
}
