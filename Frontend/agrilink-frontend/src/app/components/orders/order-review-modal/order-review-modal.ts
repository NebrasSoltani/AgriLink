import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { catchError, forkJoin, map, of } from 'rxjs';
import { CatalogReference, OrderResponse } from '../../../models/order.model';
import { CustomerRelationsApiService } from '../../../services/customer-relations-api.service';
import { OrderApiService } from '../../../services/order-api.service';
import { UserApiService } from '../../../services/user-api.service';

export interface ConcernedFarmerOption {
  farmerId: string;
  farmerName: string;
  products: string[];
}

@Component({
  selector: 'app-order-review-modal',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './order-review-modal.html',
  styleUrl: './order-review-modal.css',
})
export class OrderReviewModal implements OnInit {
  private readonly ordersApi = inject(OrderApiService);
  private readonly usersApi = inject(UserApiService);
  private readonly relationsApi = inject(CustomerRelationsApiService);

  readonly order = input.required<OrderResponse>();
  readonly closed = output<void>();
  readonly submitted = output<string>();

  readonly loadingFarmers = signal(true);
  readonly farmers = signal<ConcernedFarmerOption[]>([]);
  readonly selectedFarmerId = signal('');
  readonly note = signal(5);
  readonly commentaire = signal('');
  readonly submitting = signal(false);
  readonly error = signal('');
  readonly success = signal('');

  readonly stars = [1, 2, 3, 4, 5];

  ngOnInit(): void {
    this.loadConcernedFarmers();
  }

  private loadConcernedFarmers(): void {
    const currentOrder = this.order();
    const productIds = [...new Set(currentOrder.lignes.map(l => l.produitId))];

    if (productIds.length === 0) {
      this.loadingFarmers.set(false);
      this.error.set('Aucun produit trouvé dans cette commande.');
      return;
    }

    this.loadingFarmers.set(true);
    this.error.set('');

    this.ordersApi
      .getCatalogReferences(productIds)
      .pipe(catchError(() => of([] as CatalogReference[])))
      .subscribe(refs => {
        const grouped = new Map<string, string[]>();
        for (const ref of refs) {
          if (!ref.farmerId) continue;
          const list = grouped.get(ref.farmerId) ?? [];
          if (ref.name && !list.includes(ref.name)) {
            list.push(ref.name);
          }
          grouped.set(ref.farmerId, list);
        }

        const entries = [...grouped.entries()];
        if (entries.length === 0) {
          this.farmers.set([]);
          this.loadingFarmers.set(false);
          return;
        }

        forkJoin(
          entries.map(([farmerId, products]) =>
            this.usersApi.getPublicFarmerName(farmerId).pipe(
              map(res => ({
                farmerId,
                farmerName: res.lastName?.trim() || `Agriculteur (${farmerId.slice(0, 8)}…)`,
                products,
              })),
              catchError(() =>
                of({
                  farmerId,
                  farmerName: `Agriculteur (${farmerId.slice(0, 8)}…)`,
                  products,
                }),
              ),
            ),
          ),
        ).subscribe(options => {
          this.farmers.set(options);
          if (options.length > 0) {
            this.selectedFarmerId.set(options[0].farmerId);
          }
          this.loadingFarmers.set(false);
        });
      });
  }

  submit(): void {
    if (this.submitting()) return;

    const agriculteurId = this.selectedFarmerId().trim();
    if (!agriculteurId) {
      this.error.set('Sélectionnez ou saisissez l’identifiant de l’agriculteur.');
      return;
    }

    this.submitting.set(true);
    this.error.set('');
    this.success.set('');

    this.relationsApi
      .createReview({
        agriculteurId,
        commandeId: String(this.order().id),
        note: this.note(),
        commentaire: this.commentaire().trim() || undefined,
      })
      .subscribe({
        next: () => {
          this.submitting.set(false);
          this.success.set('Merci ! Votre avis a bien été enregistré.');
          this.submitted.emit(agriculteurId);
        },
        error: err => {
          this.submitting.set(false);
          if (err instanceof HttpErrorResponse && err.status === 409) {
            this.submitted.emit(agriculteurId);
          }
          this.error.set(this.mapError(err));
        },
      });
  }

  close(): void {
    this.closed.emit();
  }

  private mapError(err: unknown): string {
    if (err instanceof HttpErrorResponse) {
      const detail =
        typeof err.error?.message === 'string'
          ? err.error.message
          : Array.isArray(err.error?.message)
            ? err.error.message.join(' · ')
            : '';
      if (err.status === 409) {
        return 'Vous avez déjà donné un avis pour cette commande.';
      }
      if (err.status === 400) {
        return detail || 'Vérifiez la note et la longueur du commentaire.';
      }
      if (err.status === 401 || err.status === 403) {
        return detail || 'Action non autorisée pour ce compte.';
      }
      if (err.status === 0 || err.status >= 500) {
        return 'Le service Relation Client (MS7) est temporairement indisponible.';
      }
      return detail || 'Impossible d’enregistrer votre avis.';
    }
    return 'Une erreur inattendue est survenue.';
  }
}
