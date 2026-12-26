import { Component, signal } from '@angular/core';

import { RouterLink, RouterOutlet } from '@angular/router';

import { KeycloakService } from 'keycloak-angular';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly title = signal('angular-front');

  constructor(public keycloak: KeycloakService) {}

  async login() {
    await this.keycloak.login({
      redirectUri: window.location.origin,
    });
  }

  async logout() {
    await this.keycloak.logout(window.location.origin);
  }
  isLoggedIn(): boolean {
    return this.keycloak.isLoggedIn();
  }

  getUserRole(): string | null {
    const roles = this.keycloak.getUserRoles();

    if (roles.includes('ADVISOR')) {
      return 'ADVISOR';
    }

    if (roles.includes('CLIENT')) {
      return 'CLIENT';
    }

    if (roles.includes('ADMIN')) {
      return 'ADMIN';
    }

    return null;
  }

  isClient(): boolean {
    return this.getUserRole() === 'CLIENT';
  }

  isAdvisor(): boolean {
    return this.getUserRole() === 'ADVISOR';
  }

  isAdmin(): boolean {
    return this.getUserRole() === 'ADMIN';
  }
}
