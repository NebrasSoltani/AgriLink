import { Injectable, inject, signal } from '@angular/core';
import { FarmerNotification } from '../models/customer-relations.model';
import { CustomerRelationsApiService } from './customer-relations-api.service';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly api = inject(CustomerRelationsApiService);
  private readonly auth = inject(AuthService);

  readonly notifications = signal<FarmerNotification[]>([]);
  readonly unreadCount = signal(0);
  readonly isLoading = signal(false);
  readonly error = signal<string | null>(null);

  loadNotifications(): void {
    console.log('NotificationService: loadNotifications called');
    console.log('Is authenticated:', this.auth.isAuthenticated());
    console.log('Has AGRICULTEUR role:', this.auth.hasAnyRole(['AGRICULTEUR']));
    console.log('Keycloak ID:', this.auth.keycloakId());

    if (!this.auth.isAuthenticated() || !this.auth.hasAnyRole(['AGRICULTEUR'])) {
      console.log('NotificationService: User not authenticated or not AGRICULTEUR');
      return;
    }

    this.isLoading.set(true);
    this.error.set(null);

    this.api.getFarmerNotifications().subscribe({
      next: (notifs) => {
        console.log('NotificationService: Received notifications:', notifs);
        this.notifications.set(notifs);
        this.unreadCount.set(notifs.filter(n => !n.lu).length);
        this.isLoading.set(false);
      },
      error: (err) => {
        console.error('NotificationService: Error loading notifications:', err);
        this.error.set('Erreur lors du chargement des notifications');
        this.isLoading.set(false);
      }
    });
  }

  markAsRead(id: string): void {
    this.api.markNotificationAsRead(id).subscribe({
      next: () => {
        this.notifications.update(list =>
          list.map(n => n._id === id ? { ...n, lu: true } : n)
        );
        this.unreadCount.update(count => Math.max(0, count - 1));
      },
      error: (err) => {
        console.error('Error marking notification as read:', err);
      }
    });
  }

  markAllAsRead(): void {
    this.api.markAllNotificationsAsRead().subscribe({
      next: () => {
        this.notifications.update(list =>
          list.map(n => ({ ...n, lu: true }))
        );
        this.unreadCount.set(0);
      },
      error: (err) => {
        console.error('Error marking all notifications as read:', err);
      }
    });
  }
}
