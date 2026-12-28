import { Component, HostListener, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs';
import { CartService } from '../../services/cart.service';
import { AuthService } from '../../services/auth.service';
import { NotificationService } from '../../services/notification.service';
import { UserRole } from '../../models/user.model';

interface NavLinkItem {
  label: string;
  href: string;
  isFarmer?: boolean;
  isCoop?: boolean;
  isAdmin?: boolean;
  roles?: UserRole[];
}

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css'
})
export class Navbar {
  private router = inject(Router);
  readonly cart = inject(CartService);
  readonly auth = inject(AuthService);
  private readonly notificationService = inject(NotificationService);

  isScrolled = signal(false);
  mobileMenuOpen = signal(false);
  userMenuOpen = signal(false);
  isHomePage = signal(true);
  showNotifications = signal(false);

  readonly notifications = this.notificationService.notifications;
  readonly unreadCount = this.notificationService.unreadCount;
  readonly isLoading = this.notificationService.isLoading;
  readonly error = this.notificationService.error;

  navLinks: NavLinkItem[] = [
    { label: 'Accueil', href: '/' },
    { label: 'Marketplace', href: '/marketplace' },
    { label: 'Espace Agriculteur', href: '/espace-agriculteur', isFarmer: true, isCoop: false },
    { label: 'Espace Coopérative', href: '/espace-cooperative', isFarmer: false, isCoop: true },
    { label: 'Offres Producteurs', href: '/product/orange-maltaise-succulente', isFarmer: false, isCoop: false },
    { label: 'Mes livraisons', href: '/espace-transporteur', roles: ['TRANSPORTEUR'] },
    { label: 'Suivi de livraison', href: '/suivi-livraison', roles: ['CLIENT'] },
    { label: 'Admin', href: '/admin/users', isFarmer: false, isCoop: false, isAdmin: true },
    { label: 'Gestion des livraisons', href: '/admin/deliveries', roles: ['ADMIN'] },
    { label: 'Qualité & Certifications', href: '/espace-qualite', isFarmer: false, isCoop: false },
  ];

  constructor() {
    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe((event: any) => {
        const url = event.urlAfterRedirects || event.url;
        this.isHomePage.set(url === '/' || url === '');
        this.mobileMenuOpen.set(false);
        this.userMenuOpen.set(false);
        this.showNotifications.set(false);
      });

    // Load notifications for farmers
    if (this.auth.hasAnyRole(['AGRICULTEUR'])) {
      this.notificationService.loadNotifications();
    }
  }

  @HostListener('window:scroll')
  onScroll() {
    this.isScrolled.set(window.scrollY > 40);
  }

  toggleMobile() {
    this.mobileMenuOpen.update(v => !v);
  }

  toggleUserMenu() {
    this.userMenuOpen.update(v => !v);
  }

  toggleNotifications() {
    this.showNotifications.update(v => !v);
    if (this.showNotifications()) {
      this.notificationService.loadNotifications();
    }
  }

  markAsRead(id: string) {
    this.notificationService.markAsRead(id);
  }

  markAllAsRead() {
    this.notificationService.markAllAsRead();
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now.getTime() - date.getTime();
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 1) return 'À l\'instant';
    if (diffMins < 60) return `Il y a ${diffMins} min`;
    if (diffHours < 24) return `Il y a ${diffHours} h`;
    if (diffDays < 7) return `Il y a ${diffDays} j`;
    return date.toLocaleDateString('fr-FR');
  }

  getProfileRoute(): string {
    switch (this.auth.currentRole()) {
      case 'CLIENT':
        return '/profil/client';
      case 'AGRICULTEUR':
        return '/profil/agriculteur';
      case 'TRANSPORTEUR':
        return '/profil/transporteur';
      case 'RESPONSABLE_COOPERATIVE':
        return '/profil/responsable-cooperative';
      case 'RESPONSABLE_QUALITE':
        return '/profil/responsable-qualite';
      default:
        return '/profil';
    }
  }

  logout() {
    this.userMenuOpen.set(false);
    this.auth.logout(true);
  }
}
