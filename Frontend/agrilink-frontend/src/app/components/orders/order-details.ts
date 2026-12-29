import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { OrderResponse } from '../../models/order.model';
import { OrderApiService } from '../../services/order-api.service';
import { OrderReviewModal } from './order-review-modal/order-review-modal';
import { DELIVERY_STAGES, ORDER_STATUS_LABELS, lineName, canCancelOrder, canConfirmOrder, orderDate, orderMoney, orderStageIndex } from './order-view';

const REVIEW_PROMPT_PREFIX = 'agrilink.ms7.review-prompted.';
const REVIEW_SUBMITTED_PREFIX = 'agrilink.ms7.review-submitted.';

@Component({
  selector: 'app-order-details',
  standalone: true,
  imports: [RouterLink, OrderReviewModal],
  templateUrl: './order-details.html',
  styleUrl: './order-details.css',
})
export class OrderDetails {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(OrderApiService);

  readonly order = signal<OrderResponse | null>(null);
  readonly productNames = signal<Record<number, string>>({});
  readonly loading = signal(true);
  readonly pending = signal(false);
  readonly error = signal('');
  readonly actionError = signal('');
  readonly showReviewModal = signal(false);
  readonly reviewSubmitted = signal(false);
  readonly stages = DELIVERY_STAGES;
  readonly labels = ORDER_STATUS_LABELS;
  readonly date = orderDate;
  readonly money = orderMoney;
  readonly canConfirm = canConfirmOrder;
  readonly canCancel = canCancelOrder;

  constructor() {
    this.route.paramMap.pipe(takeUntilDestroyed()).subscribe(params => {
      const raw = params.get('id');
      const id = raw && /^\d+$/.test(raw) ? Number(raw) : NaN;
      if (!Number.isSafeInteger(id) || id <= 0) {
        this.order.set(null);
        this.error.set('Numéro de commande invalide.');
        this.loading.set(false);
      } else {
        this.order.set(null);
        this.load(id);
      }
    });
  }

  productName(id: number): string { return lineName(this.productNames(), id); }
  stageIndex(order: OrderResponse): number { return orderStageIndex(order.statut); }

  refresh(): void {
    const id = this.order()?.id;
    if (id && !this.pending()) this.load(id);
  }

  private load(id: number): void {
    this.loading.set(true);
    this.error.set('');
    this.actionError.set('');
    this.api.getOrder(id).subscribe({
      next: order => {
        this.order.set(order);
        this.loading.set(false);
        this.reviewSubmitted.set(
          typeof localStorage !== 'undefined' &&
          !!localStorage.getItem(`${REVIEW_SUBMITTED_PREFIX}${order.id}`)
        );
        this.maybeOpenDeliveryReviewModal(order);
        this.api.productNames([order]).subscribe(names => {
          if (this.order()?.id === id) this.productNames.set(names);
        });
      },
      error: error => {
        this.error.set(/^Order \d+ not found/.test(error.message) ? 'Commande introuvable.' : error.message);
        this.loading.set(false);
      },
    });
  }

  confirm(): void {
    const current = this.order();
    if (!current || !canConfirmOrder(current.statut) || this.pending()) return;
    this.pending.set(true);
    this.actionError.set('');
    this.api.confirmOrder(current.id).subscribe({
      next: order => { this.order.set(order); this.pending.set(false); },
      error: error => { this.actionError.set(error.message); this.pending.set(false); },
    });
  }

  cancel(): void {
    const current = this.order();
    if (!current || !canCancelOrder(current.statut) || this.pending()) return;
    if (!window.confirm(`Annuler la commande n° ${current.id} ?`)) return;
    this.pending.set(true);
    this.actionError.set('');
    this.api.cancelOrder(current.id).subscribe({
      next: order => { this.order.set(order); this.pending.set(false); },
      error: error => { this.actionError.set(error.message); this.pending.set(false); },
    });
  }

  openReviewModal(): void {
    if (this.order()?.statut === 'DELIVERED' && !this.reviewSubmitted()) {
      this.showReviewModal.set(true);
    }
  }

  closeReviewModal(): void {
    const id = this.order()?.id;
    if (id && typeof localStorage !== 'undefined') {
      localStorage.setItem(`${REVIEW_PROMPT_PREFIX}${id}`, '1');
    }
    this.showReviewModal.set(false);
  }

  onReviewSubmitted(): void {
    const id = this.order()?.id;
    if (id && typeof localStorage !== 'undefined') {
      localStorage.setItem(`${REVIEW_PROMPT_PREFIX}${id}`, '1');
      localStorage.setItem(`${REVIEW_SUBMITTED_PREFIX}${id}`, '1');
    }
    this.reviewSubmitted.set(true);
  }

  private maybeOpenDeliveryReviewModal(order: OrderResponse): void {
    if (order.statut !== 'DELIVERED' || this.reviewSubmitted() || typeof localStorage === 'undefined') {
      return;
    }
    const key = `${REVIEW_PROMPT_PREFIX}${order.id}`;
    if (!localStorage.getItem(key)) {
      this.showReviewModal.set(true);
    }
  }
}
