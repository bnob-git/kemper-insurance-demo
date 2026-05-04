import { CommonModule } from '@angular/common';
import { Component, HostListener, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink } from '@angular/router';
import { filter } from 'rxjs/operators';
import { AppStateService } from '../../../core/services/app-state.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './navbar.component.html',
})
export class NavbarComponent {
  private readonly auth = inject(AuthService);
  readonly state = inject(AppStateService);
  private readonly router = inject(Router);

  readonly isCollapsed = signal<boolean>(true);
  readonly isUserMenuOpen = signal<boolean>(false);

  constructor() {
    this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe(() => {
        this.isCollapsed.set(true);
        this.isUserMenuOpen.set(false);
      });
  }

  isActive(path: string): boolean {
    return this.router.isActive(path, {
      paths: 'subset',
      queryParams: 'ignored',
      fragment: 'ignored',
      matrixParams: 'ignored',
    });
  }

  isPoliciesActive(): boolean {
    return this.isActive('/policies');
  }

  isClaimsActive(): boolean {
    return this.isActive('/claims');
  }

  toggleNav(): void {
    this.isCollapsed.update((v) => !v);
  }

  toggleUserMenu(event: Event): void {
    event.preventDefault();
    event.stopPropagation();
    this.isUserMenuOpen.update((v) => !v);
  }

  @HostListener('document:click')
  closeUserMenu(): void {
    if (this.isUserMenuOpen()) {
      this.isUserMenuOpen.set(false);
    }
  }

  logout(event?: Event): void {
    event?.preventDefault();
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
