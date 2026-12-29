import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { catchError, forkJoin, of } from 'rxjs';
import { AuthService } from '../../../services/auth.service';
import { DeliveryApiService } from '../../../services/delivery-api.service';
import { OrderApiService } from '../../../services/order-api.service';
import { UserApiService } from '../../../services/user-api.service';
import { UserResponse } from '../../../models/user.model';
import { OrderStatus, PendingDeliveryOrderResponse } from '../../../models/order.model';
import {
  CreateDeliveryRequest,
  DeliveryResponse,
  DeliveryStatus,
  TrackingEventResponse,
  UpdateDeliveryInfoRequest,
  UpdateDeliveryStatusRequest,
} from '../../../models/delivery.model';
import {
  ALL_DELIVERY_STATUSES,
  ALLOWED_STATUS_TRANSITIONS,
  EDITABLE_DELIVERY_STATUSES,
  UUID_PATTERN,
  formatDeliveryDateTime,
  getDeliveryStatusLabel,
  isTerminalDeliveryStatus,
  isValidUuid,
} from '../../../components/delivery/delivery-labels';
import { DeliveryStatusBadge } from '../../../components/delivery/delivery-status-badge/delivery-status-badge';
import { DeliveryDetails } from '../../../components/delivery/delivery-details/delivery-details';
import { DeliveryTrackingTimeline } from '../../../components/delivery/delivery-tracking-timeline/delivery-tracking-timeline';
import { DeliverySearchForm } from '../../../components/delivery/delivery-search-form/delivery-search-form';
import { DeliveryFeedback } from '../../../components/delivery/delivery-feedback/delivery-feedback';

export type AdminSearchMode = 'delivery' | 'order';

function futureDateTimeValidator(control: AbstractControl): ValidationErrors | null {
  const raw = typeof control.value === 'string' ? control.value.trim() : '';
  if (!raw) {
    return null;
  }
  const parsed = new Date(raw);
  if (Number.isNaN(parsed.getTime())) {
    return { invalidDate: true };
  }
  if (parsed.getTime() <= Date.now()) {
    return { pastDate: true };
  }
  return null;
}

function nonBlankValidator(control: AbstractControl): ValidationErrors | null {
  const raw = typeof control.value === 'string' ? control.value.trim() : '';
  return raw.length === 0 ? { blank: true } : null;
}

function toBackendLocalDateTime(value: string): string {
  const trimmed = value.trim();
  if (/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}$/.test(trimmed)) {
    return `${trimmed}:00`;
  }
  return trimmed;
}

function toDatetimeLocalInput(value: string | null | undefined): string {
  if (!value || !value.trim()) {
    return '';
  }
  const trimmed = value.trim();
  const match = /^(\d{4}-\d{2}-\d{2}T\d{2}:\d{2})/.exec(trimmed);
  return match ? match[1] : '';
}

@Component({
  selector: 'app-admin-delivery-management',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    DeliveryStatusBadge,
    DeliveryDetails,
    DeliveryTrackingTimeline,
    DeliverySearchForm,
    DeliveryFeedback,
  ],
  templateUrl: './admin-delivery-management.html',
  styleUrls: [
    '../../../components/delivery/delivery-shared.css',
    './admin-delivery-management.css',
  ],
})
export class AdminDeliveryManagement implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly deliveryApi = inject(DeliveryApiService);
  private readonly orderApi = inject(OrderApiService);
  private readonly userApi = inject(UserApiService);

  // Listes déroulantes utilisateurs MS1 (clients et transporteurs)
  readonly clients = signal<UserResponse[]>([]);
  readonly transporters = signal<UserResponse[]>([]);

  // Contrôle d'accès réservé au rôle ADMIN
  readonly isAdmin = computed<boolean>(() => this.authService.hasAnyRole(['ADMIN']));
  readonly adminName = computed<string>(() => {
    const s = this.session();
    return s?.fullName || s?.username || 'Administrateur AgriLink';
  });
  readonly session = this.authService.session;

  // Listing global & statistiques réelles
  readonly deliveries = signal<DeliveryResponse[]>([]);
  readonly listLoading = signal<boolean>(false);
  readonly listError = signal<string | null>(null);
  readonly filterQuery = signal<string>('');
  readonly statusFilter = signal<DeliveryStatus | 'ALL'>('ALL');
  readonly allStatuses = ALL_DELIVERY_STATUSES;

  readonly statusCounts = computed<Record<DeliveryStatus | 'ALL', number>>(() => {
    const counts: Record<DeliveryStatus | 'ALL', number> = {
      ALL: this.deliveries().length,
      PENDING: 0,
      ASSIGNED: 0,
      PICKED_UP: 0,
      IN_TRANSIT: 0,
      DELIVERED: 0,
      FAILED: 0,
      CANCELLED: 0,
    };
    for (const d of this.deliveries()) {
      counts[d.status] = (counts[d.status] ?? 0) + 1;
    }
    return counts;
  });

  readonly filteredDeliveries = computed<DeliveryResponse[]>(() => {
    const status = this.statusFilter();
    const query = this.filterQuery().trim().toLowerCase();
    return this.deliveries().filter((item) => {
      if (status !== 'ALL' && item.status !== status) {
        return false;
      }
      if (!query) {
        return true;
      }
      return (
        item.id.toLowerCase().includes(query) ||
        item.orderId.toLowerCase().includes(query) ||
        item.clientId.toLowerCase().includes(query) ||
        (item.transporterId ?? '').toLowerCase().includes(query) ||
        item.deliveryAddress.toLowerCase().includes(query)
      );
    });
  });

  // Création manuelle d'une livraison
  readonly creating = signal<boolean>(false);
  readonly createError = signal<string | null>(null);
  readonly createSuccess = signal<string | null>(null);
  readonly createdDeliveryId = signal<string | null>(null);
  readonly copiedDeliveryId = signal<boolean>(false);

  // Commandes MS3 non livrées et en attente de livraison
  readonly pendingOrders = signal<PendingDeliveryOrderResponse[]>([]);
  readonly pendingOrdersLoading = signal<boolean>(false);
  readonly pendingOrdersError = signal<string | null>(null);
  readonly selectedOrderId = signal<string>('');

  readonly availableOrders = computed<PendingDeliveryOrderResponse[]>(() => {
    const deliveriesByOrderId = new Map<string, DeliveryResponse>();
    for (const d of this.deliveries()) {
      deliveriesByOrderId.set(d.orderId.toLowerCase(), d);
    }

    const fromMs3 = this.pendingOrders().filter((order) => {
      if (
        !order.externalOrderId ||
        order.statut === 'DELIVERED' ||
        order.statut === 'CANCELLED' ||
        order.statut === 'PENDING'
      ) {
        return false;
      }
      const existing = deliveriesByOrderId.get(order.externalOrderId.toLowerCase());
      return !existing || (existing.status === 'PENDING' && existing.transporterId === null);
    });

    const seenOrderIds = new Set(fromMs3.map((o) => o.externalOrderId.toLowerCase()));
    const fromUnassignedDeliveries: PendingDeliveryOrderResponse[] = [];
    for (const d of this.deliveries()) {
      if (d.status !== 'PENDING' || d.transporterId !== null) {
        continue;
      }
      const key = d.orderId.toLowerCase();
      if (seenOrderIds.has(key)) {
        continue;
      }
      seenOrderIds.add(key);
      fromUnassignedDeliveries.push({
        id: 0,
        externalOrderId: d.orderId,
        clientId: 0,
        externalCustomerId: d.clientId,
        deliveryAddress: d.deliveryAddress,
        dateCommande: d.createdAt,
        montantTotal: 0,
        statut: 'CONFIRMED',
        deliveryId: d.id,
      });
    }

    return [...fromMs3, ...fromUnassignedDeliveries];
  });

  readonly selectedPendingOrder = computed<PendingDeliveryOrderResponse | null>(() => {
    const id = this.selectedOrderId().trim().toLowerCase();
    if (!id) {
      return null;
    }
    return (
      this.availableOrders().find(
        (order) => order.externalOrderId.toLowerCase() === id
      ) ?? null
    );
  });

  // Recherche d'une livraison (par UUID livraison ou UUID commande)
  readonly searchMode = signal<AdminSearchMode>('delivery');
  readonly hasSearched = signal<boolean>(false);
  readonly searchLoading = signal<boolean>(false);
  readonly searchError = signal<string | null>(null);
  readonly delivery = signal<DeliveryResponse | null>(null);

  // Historique de suivi
  readonly trackingEvents = signal<TrackingEventResponse[]>([]);
  readonly trackingLoading = signal<boolean>(false);
  readonly trackingError = signal<string | null>(null);

  // Affectation d'un transporteur (uniquement si PENDING et transporterId === null)
  readonly assigning = signal<boolean>(false);
  readonly assignError = signal<string | null>(null);
  readonly assignSuccess = signal<string | null>(null);

  // Édition d'adresse / date prévue (PENDING ou ASSIGNED uniquement)
  readonly editing = signal<boolean>(false);
  readonly editError = signal<string | null>(null);
  readonly editSuccess = signal<string | null>(null);

  // Mises à jour de statut ADMIN (inclut CANCELLED, exclut PENDING -> ASSIGNED via /status)
  readonly updatingStatus = signal<boolean>(false);
  readonly statusError = signal<string | null>(null);
  readonly statusSuccess = signal<string | null>(null);
  readonly showFailureForm = signal<boolean>(false);

  // Compteur actif d'un transporteur
  readonly activeCountTransporterId = signal<string | null>(null);
  readonly activeCountValue = signal<number | null>(null);
  readonly activeCountLoading = signal<boolean>(false);
  readonly activeCountError = signal<string | null>(null);

  readonly createForm = this.fb.nonNullable.group({
    orderId: ['', [Validators.required, Validators.pattern(UUID_PATTERN)]],
    clientId: ['', [Validators.required, Validators.pattern(UUID_PATTERN)]],
    deliveryAddress: [
      '',
      [Validators.required, nonBlankValidator, Validators.maxLength(255)],
    ],
    expectedDeliveryDate: ['', [Validators.required, futureDateTimeValidator]],
  });

  readonly assignForm = this.fb.nonNullable.group({
    transporterId: ['', [Validators.required, Validators.pattern(UUID_PATTERN)]],
  });

  readonly editForm = this.fb.nonNullable.group({
    deliveryAddress: ['', [Validators.maxLength(255)]],
    expectedDeliveryDate: ['', [futureDateTimeValidator]],
  });

  readonly failureForm = this.fb.nonNullable.group({
    failureReason: ['', [Validators.required, Validators.maxLength(255)]],
  });

  readonly activeCountForm = this.fb.nonNullable.group({
    transporterId: ['', [Validators.required, Validators.pattern(UUID_PATTERN)]],
  });

  readonly canAssignTransporter = computed<boolean>(() => {
    const current = this.delivery();
    return !!current && current.status === 'PENDING' && current.transporterId === null;
  });

  readonly canEditDelivery = computed<boolean>(() => {
    const current = this.delivery();
    return !!current && EDITABLE_DELIVERY_STATUSES.includes(current.status);
  });

  readonly isTerminalStatus = computed<boolean>(() => {
    const current = this.delivery();
    return current ? isTerminalDeliveryStatus(current.status) : false;
  });

  readonly adminAllowedTransitions = computed<DeliveryStatus[]>(() => {
    const current = this.delivery();
    if (!current) {
      return [];
    }
    return [...(ALLOWED_STATUS_TRANSITIONS[current.status] ?? [])];
  });

  readonly statusLabel = getDeliveryStatusLabel;
  readonly formatDate = formatDeliveryDateTime;

  ngOnInit(): void {
    if (this.isAdmin()) {
      this.loadAllDeliveries();
      this.loadPendingOrders();
      this.loadUsersForDropdowns();
    }
  }

  private loadUsersForDropdowns(): void {
    this.userApi
      .searchUsers('', 'CLIENT', 0, 100)
      .pipe(catchError(() => of(null)))
      .subscribe((page) => {
        this.clients.set(page?.content ?? []);
        const selected = this.selectedPendingOrder();
        if (selected && !this.createForm.controls.clientId.value) {
          this.resolveClientForOrder(selected);
        }
      });

    this.userApi
      .searchUsers('', 'TRANSPORTEUR', 0, 100)
      .pipe(catchError(() => of(null)))
      .subscribe((page) => {
        this.transporters.set(page?.content ?? []);
      });
  }

  formatUserOptionLabel(user: UserResponse): string {
    const fullName = [user.firstName, user.lastName].filter((p) => !!p?.trim()).join(' ');
    const display = fullName || user.phone || `Utilisateur #${user.id}`;
    const shortId = user.keycloakId ? `${user.keycloakId.slice(0, 8)}…` : '';
    return shortId ? `${display} (${shortId})` : display;
  }

  hasClientOption(keycloakId: string): boolean {
    if (!keycloakId) return true;
    return this.clients().some((c) => c.keycloakId === keycloakId);
  }

  loadPendingOrders(): void {
    if (!this.isAdmin()) {
      return;
    }

    this.pendingOrdersLoading.set(true);
    this.pendingOrdersError.set(null);

    this.orderApi.getPendingDeliveryOrders().subscribe({
      next: (items) => {
        this.pendingOrders.set(Array.isArray(items) ? items : []);
        this.pendingOrdersLoading.set(false);
        const currentOrderId = this.selectedOrderId();
        if (currentOrderId && !this.availableOrders().some((o) => o.externalOrderId === currentOrderId)) {
          this.selectedOrderId.set('');
          this.createForm.controls.orderId.setValue('');
        }
      },
      error: (err) => {
        this.pendingOrders.set([]);
        this.pendingOrdersLoading.set(false);
        this.pendingOrdersError.set(
          err instanceof Error
            ? err.message
            : 'Impossible de charger les commandes en attente de livraison.'
        );
      },
    });
  }

  onPendingOrderSelected(event: Event): void {
    const select = event.target as HTMLSelectElement;
    const orderUuid = select.value.trim();
    this.selectedOrderId.set(orderUuid);
    this.createForm.controls.orderId.setValue(orderUuid);
    this.createForm.controls.orderId.markAsTouched();

    if (!orderUuid) {
      this.createForm.patchValue({
        clientId: '',
        deliveryAddress: '',
      });
      return;
    }

    const order = this.availableOrders().find(
      (item) => item.externalOrderId.toLowerCase() === orderUuid.toLowerCase()
    );
    if (!order) {
      return;
    }

    this.resolveClientForOrder(order);
    if (order.deliveryAddress && order.deliveryAddress.trim()) {
      this.createForm.controls.deliveryAddress.setValue(
        order.deliveryAddress.trim().slice(0, 255)
      );
    } else {
      this.createForm.controls.deliveryAddress.setValue('');
    }

    const existingDelivery = this.deliveries().find(
      (d) => d.orderId.toLowerCase() === orderUuid.toLowerCase()
    );
    if (existingDelivery?.expectedDeliveryDate) {
      this.createForm.controls.expectedDeliveryDate.setValue(
        toDatetimeLocalInput(existingDelivery.expectedDeliveryDate)
      );
    }
  }

  private resolveClientForOrder(order: PendingDeliveryOrderResponse): void {
    const extCustomerId = order.externalCustomerId?.trim() ?? '';
    if (extCustomerId && isValidUuid(extCustomerId)) {
      const matchedByUuid = this.clients().find(
        (c) => c.keycloakId?.toLowerCase() === extCustomerId.toLowerCase()
      );
      if (matchedByUuid) {
        this.setSelectedClientId(matchedByUuid.keycloakId);
        return;
      }

      this.setSelectedClientId(extCustomerId);
      this.userApi
        .getUserSummaryByKeycloakId(extCustomerId)
        .pipe(catchError(() => of(null)))
        .subscribe((user) => {
          if (!user || !isValidUuid(user.keycloakId)) {
            return;
          }
          this.upsertClientOption(user);
          if (this.selectedOrderId().toLowerCase() === order.externalOrderId.toLowerCase()) {
            this.setSelectedClientId(user.keycloakId);
          }
        });
      return;
    }

    if (order.clientId != null) {
      const matchedById = this.clients().find((c) => c.id === order.clientId);
      if (matchedById && isValidUuid(matchedById.keycloakId)) {
        this.setSelectedClientId(matchedById.keycloakId);
        return;
      }

      this.setSelectedClientId('');
      this.userApi
        .getUserById(order.clientId)
        .pipe(catchError(() => of(null)))
        .subscribe((user) => {
          if (!user || !isValidUuid(user.keycloakId)) {
            return;
          }
          this.upsertClientOption(user);
          if (this.selectedOrderId().toLowerCase() === order.externalOrderId.toLowerCase()) {
            this.setSelectedClientId(user.keycloakId);
          }
        });
      return;
    }

    this.setSelectedClientId('');
  }

  private setSelectedClientId(clientUuid: string): void {
    this.createForm.controls.clientId.setValue(clientUuid);
    this.createForm.controls.clientId.markAsTouched();
    this.createForm.controls.clientId.updateValueAndValidity();
  }

  private upsertClientOption(user: UserResponse): void {
    this.clients.update((list) => {
      if (list.some((c) => c.id === user.id || c.keycloakId === user.keycloakId)) {
        return list;
      }
      return [user, ...list];
    });
  }

  formatOrderOptionLabel(order: PendingDeliveryOrderResponse): string {
    const shortUuid = `${order.externalOrderId.slice(0, 8)}...`;
    if (order.id > 0) {
      const amount = Number(order.montantTotal).toFixed(3);
      return `#${order.id} — ${shortUuid} — ${this.getOrderStatusLabel(order.statut)} — ${amount} TND`;
    }
    return `Commande ${shortUuid} — ${this.getOrderStatusLabel(order.statut)} (sans livreur)`;
  }

  getOrderStatusLabel(status: OrderStatus): string {
    switch (status) {
      case 'PENDING':
        return 'En attente';
      case 'CONFIRMED':
        return 'Confirmée';
      case 'IN_PREPARATION':
        return 'En préparation';
      case 'SHIPPED':
        return 'Expédiée';
      case 'DELIVERED':
        return 'Livrée';
      case 'CANCELLED':
        return 'Annulée';
    }
  }

  loadAllDeliveries(): void {
    if (!this.isAdmin()) {
      return;
    }

    this.listLoading.set(true);
    this.listError.set(null);

    this.deliveryApi.getAllDeliveries().subscribe({
      next: (items) => {
        this.deliveries.set(Array.isArray(items) ? items : []);
        this.listLoading.set(false);
      },
      error: (err) => {
        this.listLoading.set(false);
        this.listError.set(
          this.deliveryApi.formatErrorMessage(
            err,
            'Impossible de charger la liste globale des livraisons.'
          )
        );
      },
    });
  }

  onFilterQueryChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.filterQuery.set(input.value);
  }

  onStatusFilterChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.statusFilter.set(select.value as DeliveryStatus | 'ALL');
  }

  setStatusFilter(status: DeliveryStatus | 'ALL'): void {
    this.statusFilter.set(status);
  }

  resetFilters(): void {
    this.filterQuery.set('');
    this.statusFilter.set('ALL');
  }

  selectDeliveryFromList(item: DeliveryResponse): void {
    if (!this.isAdmin()) {
      return;
    }
    this.hasSearched.set(true);
    this.searchError.set(null);
    this.resetActionFeedback();
    this.setSelectedDelivery(item);
    this.loadTracking(item.id);
    if (item.transporterId && isValidUuid(item.transporterId)) {
      this.fetchTransporterActiveCount(item.transporterId);
    } else {
      this.activeCountTransporterId.set(null);
      this.activeCountValue.set(null);
      this.activeCountError.set(null);
    }
  }

  submitCreateDelivery(): void {
    if (!this.isAdmin() || this.creating()) {
      return;
    }

    const trimmedOrderId = this.createForm.controls.orderId.value.trim();
    const trimmedClientId = this.createForm.controls.clientId.value.trim();
    const trimmedAddress = this.createForm.controls.deliveryAddress.value.trim();

    this.createForm.patchValue({
      orderId: trimmedOrderId,
      clientId: trimmedClientId,
      deliveryAddress: trimmedAddress,
    });

    if (this.createForm.invalid) {
      this.createForm.markAllAsTouched();
      return;
    }

    const existingUnassigned = this.deliveries().find(
      (d) =>
        d.orderId.toLowerCase() === trimmedOrderId.toLowerCase() &&
        d.status === 'PENDING' &&
        d.transporterId === null
    );

    const expectedDate = toBackendLocalDateTime(
      this.createForm.controls.expectedDeliveryDate.value
    );

    this.creating.set(true);
    this.createError.set(null);
    this.createSuccess.set(null);
    this.copiedDeliveryId.set(false);
    this.resetActionFeedback();

    const save$ = existingUnassigned
      ? this.deliveryApi.updateDeliveryInfo(existingUnassigned.id, {
          deliveryAddress: trimmedAddress,
          expectedDeliveryDate: expectedDate,
        })
      : this.deliveryApi.createDelivery({
          orderId: trimmedOrderId,
          clientId: trimmedClientId,
          deliveryAddress: trimmedAddress,
          expectedDeliveryDate: expectedDate,
        });

    save$.subscribe({
      next: (saved) => {
        this.createdDeliveryId.set(saved.id);
        this.setSelectedDelivery(saved);
        this.hasSearched.set(true);
        this.searchError.set(null);
        this.assignForm.reset({ transporterId: '' });
        this.createForm.reset({
          orderId: '',
          clientId: '',
          deliveryAddress: '',
          expectedDeliveryDate: '',
        });
        this.selectedOrderId.set('');
        this.loadAllDeliveries();
        this.loadPendingOrders();
        this.refreshDeliveryAndTracking(saved.id, () => {
          this.creating.set(false);
          this.createSuccess.set(
            existingUnassigned
              ? `Livraison mise à jour (UUID : ${saved.id}). Vous pouvez maintenant affecter un transporteur.`
              : `Livraison créée avec succès (UUID : ${saved.id}).`
          );
        });
      },
      error: (err) => {
        this.creating.set(false);
        this.createError.set(this.deliveryApi.formatErrorMessage(err));
      },
    });
  }

  copyCreatedUuid(): void {
    const id = this.createdDeliveryId();
    if (!id || typeof navigator === 'undefined' || !navigator.clipboard) {
      return;
    }
    void navigator.clipboard.writeText(id).then(() => {
      this.copiedDeliveryId.set(true);
      setTimeout(() => this.copiedDeliveryId.set(false), 3000);
    });
  }

  setSearchMode(mode: AdminSearchMode): void {
    if (this.searchMode() === mode) {
      return;
    }
    this.searchMode.set(mode);
    this.searchError.set(null);
  }

  onSearch(uuid: string): void {
    if (!this.isAdmin()) {
      return;
    }

    this.hasSearched.set(true);
    this.searchLoading.set(true);
    this.searchError.set(null);
    this.trackingError.set(null);
    this.resetActionFeedback();
    this.assignForm.reset({ transporterId: '' });
    this.delivery.set(null);
    this.trackingEvents.set([]);

    const request$ =
      this.searchMode() === 'delivery'
        ? this.deliveryApi.getDeliveryById(uuid)
        : this.deliveryApi.getDeliveryByOrderId(uuid);

    request$.subscribe({
      next: (found) => {
        this.setSelectedDelivery(found);
        this.searchLoading.set(false);
        this.loadTracking(found.id);
        if (found.transporterId && isValidUuid(found.transporterId)) {
          this.fetchTransporterActiveCount(found.transporterId);
        }
      },
      error: (err) => {
        this.searchLoading.set(false);
        this.searchError.set(this.deliveryApi.formatErrorMessage(err));
      },
    });
  }

  clearSearch(): void {
    this.hasSearched.set(false);
    this.searchError.set(null);
    this.trackingError.set(null);
    this.resetActionFeedback();
    this.assignForm.reset({ transporterId: '' });
    this.delivery.set(null);
    this.trackingEvents.set([]);
  }

  refreshCurrentDelivery(): void {
    const current = this.delivery();
    if (!this.isAdmin() || !current || this.searchLoading()) {
      return;
    }
    this.searchLoading.set(true);
    this.searchError.set(null);
    this.refreshDeliveryAndTracking(current.id, () => {
      this.searchLoading.set(false);
    });
    if (current.transporterId && isValidUuid(current.transporterId)) {
      this.fetchTransporterActiveCount(current.transporterId);
    }
  }

  submitAssignTransporter(): void {
    const current = this.delivery();
    if (!this.isAdmin() || !current || !this.canAssignTransporter() || this.assigning()) {
      return;
    }

    const transporterId = this.assignForm.controls.transporterId.value.trim();
    this.assignForm.controls.transporterId.setValue(transporterId);

    if (this.assignForm.invalid) {
      this.assignForm.markAllAsTouched();
      return;
    }

    const confirmed = window.confirm(
      `Affecter le transporteur ${transporterId} à la livraison ${current.id} ?`
    );
    if (!confirmed) {
      return;
    }

    this.assigning.set(true);
    this.assignError.set(null);
    this.assignSuccess.set(null);

    this.deliveryApi.assignTransporter(current.id, { transporterId }).subscribe({
      next: (updated) => {
        this.assignForm.reset({ transporterId: '' });
        this.loadAllDeliveries();
        this.refreshDeliveryAndTracking(updated.id, () => {
          this.assigning.set(false);
          this.assignSuccess.set(
            `Transporteur ${updated.transporterId} affecté avec succès à la livraison.`
          );
          if (updated.transporterId) {
            this.fetchTransporterActiveCount(updated.transporterId);
          }
        });
      },
      error: (err) => {
        this.assigning.set(false);
        this.assignError.set(this.deliveryApi.formatErrorMessage(err));
      },
    });
  }

  submitUpdateDeliveryInfo(): void {
    const current = this.delivery();
    if (!this.isAdmin() || !current || !this.canEditDelivery() || this.editing()) {
      return;
    }

    const rawAddress = this.editForm.controls.deliveryAddress.value.trim();
    const rawDate = this.editForm.controls.expectedDeliveryDate.value.trim();

    this.editError.set(null);
    this.editSuccess.set(null);

    if (!rawAddress && !rawDate) {
      this.editError.set(
        'Veuillez renseigner une nouvelle adresse ou une nouvelle date prévue.'
      );
      return;
    }

    if (this.editForm.invalid) {
      this.editForm.markAllAsTouched();
      return;
    }

    const payload: UpdateDeliveryInfoRequest = {};
    if (rawAddress && rawAddress !== current.deliveryAddress) {
      payload.deliveryAddress = rawAddress;
    }
    if (rawDate) {
      const normalized = toBackendLocalDateTime(rawDate);
      if (normalized !== current.expectedDeliveryDate) {
        payload.expectedDeliveryDate = normalized;
      }
    }

    if (!payload.deliveryAddress && !payload.expectedDeliveryDate) {
      this.editError.set('Aucune modification détectée par rapport aux valeurs actuelles.');
      return;
    }

    this.editing.set(true);
    this.deliveryApi.updateDeliveryInfo(current.id, payload).subscribe({
      next: (updated) => {
        this.loadAllDeliveries();
        this.refreshDeliveryAndTracking(updated.id, () => {
          this.editing.set(false);
          this.editSuccess.set('Informations de livraison mises à jour avec succès.');
        });
      },
      error: (err) => {
        this.editing.set(false);
        this.editError.set(this.deliveryApi.formatErrorMessage(err));
      },
    });
  }

  triggerAdminStatusTransition(targetStatus: DeliveryStatus): void {
    const current = this.delivery();
    if (
      !this.isAdmin() ||
      !current ||
      this.updatingStatus() ||
      !this.adminAllowedTransitions().includes(targetStatus)
    ) {
      return;
    }

    if (targetStatus === 'FAILED') {
      this.statusError.set(null);
      this.statusSuccess.set(null);
      this.showFailureForm.set(true);
      this.failureForm.reset({ failureReason: '' });
      return;
    }

    const label = getDeliveryStatusLabel(targetStatus);
    const msg =
      targetStatus === 'CANCELLED'
        ? `Confirmer l'annulation définitive de la livraison ${current.id} ?`
        : targetStatus === 'DELIVERED'
          ? `Confirmer le passage définitif au statut « ${label} » pour la livraison ${current.id} ?`
          : `Confirmer le passage au statut « ${label} » ?`;

    if (!window.confirm(msg)) {
      return;
    }

    this.executeStatusUpdate(current.id, { status: targetStatus });
  }

  cancelFailureForm(): void {
    this.showFailureForm.set(false);
    this.failureForm.reset({ failureReason: '' });
    this.statusError.set(null);
  }

  submitFailureStatus(): void {
    const current = this.delivery();
    if (
      !this.isAdmin() ||
      !current ||
      this.updatingStatus() ||
      !this.adminAllowedTransitions().includes('FAILED')
    ) {
      return;
    }

    const reason = this.failureForm.controls.failureReason.value.trim();
    this.failureForm.controls.failureReason.setValue(reason);
    if (!reason) {
      this.failureForm.controls.failureReason.setErrors({ required: true });
      this.failureForm.markAllAsTouched();
      return;
    }
    if (this.failureForm.invalid) {
      this.failureForm.markAllAsTouched();
      return;
    }

    if (!window.confirm(`Confirmer l'échec de la livraison ${current.id} ?`)) {
      return;
    }

    this.executeStatusUpdate(current.id, {
      status: 'FAILED',
      failureReason: reason,
    });
  }

  submitActiveCountLookup(): void {
    if (!this.isAdmin()) {
      return;
    }
    const uuid = this.activeCountForm.controls.transporterId.value.trim();
    this.activeCountForm.controls.transporterId.setValue(uuid);
    if (this.activeCountForm.invalid) {
      this.activeCountForm.markAllAsTouched();
      return;
    }
    this.fetchTransporterActiveCount(uuid);
  }

  getStatusActionLabel(status: DeliveryStatus): string {
    switch (status) {
      case 'PICKED_UP':
        return 'Marquer Récupérée';
      case 'IN_TRANSIT':
        return 'Marquer En transit';
      case 'DELIVERED':
        return 'Marquer Livrée';
      case 'FAILED':
        return 'Signaler Échec';
      case 'CANCELLED':
        return 'Annuler la livraison';
      default:
        return getDeliveryStatusLabel(status);
    }
  }

  getStatusActionButtonClass(status: DeliveryStatus): string {
    if (status === 'CANCELLED' || status === 'FAILED') {
      return 'delivery-btn delivery-btn--danger';
    }
    return 'delivery-btn delivery-btn--primary';
  }

  getStatusActionIcon(status: DeliveryStatus): string {
    switch (status) {
      case 'PICKED_UP':
        return 'fa-box-open';
      case 'IN_TRANSIT':
        return 'fa-truck';
      case 'DELIVERED':
        return 'fa-check-circle';
      case 'FAILED':
        return 'fa-exclamation-triangle';
      case 'CANCELLED':
        return 'fa-times-circle';
      default:
        return 'fa-arrow-right';
    }
  }

  private executeStatusUpdate(
    deliveryId: string,
    request: UpdateDeliveryStatusRequest
  ): void {
    this.updatingStatus.set(true);
    this.statusError.set(null);
    this.statusSuccess.set(null);

    this.deliveryApi.updateDeliveryStatus(deliveryId, request).subscribe({
      next: (updated) => {
        this.showFailureForm.set(false);
        this.failureForm.reset({ failureReason: '' });
        this.loadAllDeliveries();
        this.refreshDeliveryAndTracking(updated.id, () => {
          this.updatingStatus.set(false);
          this.statusSuccess.set(
            `Statut mis à jour : ${getDeliveryStatusLabel(updated.status)}.`
          );
          if (updated.transporterId) {
            this.fetchTransporterActiveCount(updated.transporterId);
          }
        });
      },
      error: (err) => {
        this.updatingStatus.set(false);
        this.statusError.set(this.deliveryApi.formatErrorMessage(err));
      },
    });
  }

  private fetchTransporterActiveCount(transporterId: string): void {
    this.activeCountForm.controls.transporterId.setValue(transporterId);
    this.activeCountTransporterId.set(transporterId);
    this.activeCountLoading.set(true);
    this.activeCountError.set(null);

    this.deliveryApi.countActiveDeliveriesByTransporter(transporterId).subscribe({
      next: (count) => {
        this.activeCountValue.set(count);
        this.activeCountLoading.set(false);
      },
      error: (err) => {
        this.activeCountValue.set(null);
        this.activeCountLoading.set(false);
        this.activeCountError.set(
          this.deliveryApi.formatErrorMessage(
            err,
            'Impossible de récupérer le compteur actif du transporteur.'
          )
        );
      },
    });
  }

  private setSelectedDelivery(item: DeliveryResponse): void {
    this.delivery.set(item);
    this.editForm.reset({
      deliveryAddress: item.deliveryAddress,
      expectedDeliveryDate: toDatetimeLocalInput(item.expectedDeliveryDate),
    });
  }

  private resetActionFeedback(): void {
    this.assignError.set(null);
    this.assignSuccess.set(null);
    this.editError.set(null);
    this.editSuccess.set(null);
    this.statusError.set(null);
    this.statusSuccess.set(null);
    this.showFailureForm.set(false);
    this.failureForm.reset({ failureReason: '' });
  }

  private loadTracking(deliveryId: string): void {
    if (!this.isAdmin()) {
      return;
    }
    this.trackingLoading.set(true);
    this.trackingError.set(null);

    this.deliveryApi.getDeliveryTracking(deliveryId).subscribe({
      next: (events) => {
        this.trackingEvents.set(events);
        this.trackingLoading.set(false);
      },
      error: (err) => {
        this.trackingEvents.set([]);
        this.trackingLoading.set(false);
        this.trackingError.set(
          this.deliveryApi.formatErrorMessage(
            err,
            "Impossible de charger l'historique de suivi."
          )
        );
      },
    });
  }

  private refreshDeliveryAndTracking(deliveryId: string, onComplete: () => void): void {
    this.trackingLoading.set(true);
    this.trackingError.set(null);

    forkJoin({
      delivery: this.deliveryApi.getDeliveryById(deliveryId).pipe(
        catchError((err) => {
          this.searchError.set(
            this.deliveryApi.formatErrorMessage(
              err,
              'Impossible de recharger les détails de la livraison.'
            )
          );
          return of(null);
        })
      ),
      tracking: this.deliveryApi.getDeliveryTracking(deliveryId).pipe(
        catchError((err) => {
          this.trackingError.set(
            this.deliveryApi.formatErrorMessage(
              err,
              "Impossible de recharger l'historique de suivi."
            )
          );
          return of(null);
        })
      ),
    }).subscribe({
      next: ({ delivery, tracking }) => {
        if (delivery !== null) {
          this.setSelectedDelivery(delivery);
        }
        if (tracking !== null) {
          this.trackingEvents.set(tracking);
        }
        this.trackingLoading.set(false);
        onComplete();
      },
      error: () => {
        this.trackingLoading.set(false);
        onComplete();
      },
    });
  }
}
