import { Component, computed, inject, input, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ProductService } from '../../../services/product.service';
import { getFarmerInitial } from '../../../services/farmer-display';
import { FarmerProfile } from '../../../models/product.model';
import { NotificationService } from '../../../services/notification.service';

@Component({
  selector: 'app-farmer-header',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './farmer-header.html',
  styleUrl: './farmer-header.css'
})
export class FarmerHeader {
  private productService = inject(ProductService);
  private notificationService = inject(NotificationService);

  pageTitle = input<string>('Espace Producteur');
  currentPage = input<string>('Tableau de Bord');

  farmer = computed<FarmerProfile>(() => this.productService.getCurrentFarmer());
  farmerInitial = computed<string>(() => getFarmerInitial(this.farmer().name));

  offersCount = computed(() => this.productService.getOffersByFarmer(this.farmer().id).length);
  harvestsCount = computed(() => this.productService.getHarvestsByFarmer(this.farmer().id).length);

  readonly notifications = this.notificationService.notifications;
  readonly unreadCount = this.notificationService.unreadCount;
  readonly isLoading = this.notificationService.isLoading;
  readonly error = this.notificationService.error;
  readonly showNotifications = signal(false);

  constructor() {
    this.notificationService.loadNotifications();
  }

  toggleNotifications(): void {
    this.showNotifications.update(v => !v);
    if (this.showNotifications()) {
      this.notificationService.loadNotifications();
    }
  }

  markAsRead(id: string): void {
    this.notificationService.markAsRead(id);
  }

  markAllAsRead(): void {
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
}
