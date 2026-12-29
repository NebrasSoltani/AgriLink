import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { catchError, forkJoin, Observable, of, Subscription } from 'rxjs';
import {
  Complaint,
  ComplaintMessage,
  ComplaintStatus,
  FarmerAverage,
  Review,
} from '../../models/customer-relations.model';
import { OrderResponse } from '../../models/order.model';
import { UserRole } from '../../models/user.model';
import { AuthService } from '../../services/auth.service';
import { CustomerRelationsApiService } from '../../services/customer-relations-api.service';
import { OrderApiService } from '../../services/order-api.service';

const STAFF_ROLES: readonly UserRole[] = ['ADMIN', 'AGRICULTEUR'];

function allowedTransitionsFor(
  status: ComplaintStatus,
  role: UserRole | null,
): ComplaintStatus[] {
  if (!role || !STAFF_ROLES.includes(role) || status === 'CLOSED') {
    return [];
  }
  const base: Record<Exclude<ComplaintStatus, 'CLOSED'>, ComplaintStatus[]> = {
    OPEN: ['IN_PROGRESS', 'CLOSED'],
    IN_PROGRESS: ['RESOLVED', 'OPEN', 'CLOSED'],
    RESOLVED: ['CLOSED'],
  };
  return base[status];
}

function errorText(error: unknown, isAuthenticated = true): string {
  if (error instanceof HttpErrorResponse) {
    const detail =
      typeof error.error?.message === 'string'
        ? error.error.message
        : Array.isArray(error.error?.message)
          ? error.error.message.join(' · ')
          : '';
    switch (error.status) {
      case 400:
        return detail || 'Vérifiez les champs saisis et l’état de la réclamation.';
      case 401:
        return isAuthenticated
          ? detail || 'Authentification refusée par MS7/MS1 (401). Vérifiez que votre profil MS1 est actif.'
          : 'Votre session a expiré. Reconnectez-vous.';
      case 403:
        return detail || 'Vous ne pouvez pas accéder à cette ressource avec ce rôle.';
      case 404:
        return detail || 'Commande ou réclamation introuvable pour ce compte.';
      case 503:
      case 0:
        return detail || 'Service temporairement indisponible. Réessayez dans un instant.';
    }
  }
  return error instanceof Error && !(error instanceof HttpErrorResponse)
    ? error.message
    : 'La demande a échoué. Veuillez réessayer.';
}

@Component({
  standalone: true,
  imports: [DatePipe, DecimalPipe, FormsModule, RouterLink],
  templateUrl: './complaints.html',
  styleUrl: './complaints.css',
})
export class Complaints {
  readonly reviewsTab = signal(false);
  readonly ratings = [1, 2, 3, 4, 5];
  readonly results = signal<{ average: FarmerAverage; reviews: Review[] } | null>(null);
  readonly busy = signal(false);
  readonly reviewError = signal('');
  readonly lookupError = signal('');
  readonly feedback = signal('');
  readonly enrichedReview = signal<Review | null>(null);

  farmerId = '';
  searchId = '';
  reviewOrder = '';
  rating = 5;
  comment = '';
  editingId = '';
  editRating = 5;
  editComment = '';

  readonly auth = inject(AuthService);
  private readonly api = inject(CustomerRelationsApiService);
  private readonly ordersApi = inject(OrderApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly requestedId = this.route.snapshot.queryParamMap.get('commandeId');
  private readonly requestedFarmerId = this.route.snapshot.queryParamMap.get('agriculteurId');
  private readonly requestedTab = this.route.snapshot.queryParamMap.get('tab');
  private threadRequest?: Subscription;

  readonly labels: Record<ComplaintStatus, string> = {
    OPEN: 'Ouverte',
    IN_PROGRESS: 'En cours',
    RESOLVED: 'Résolue',
    CLOSED: 'Clôturée',
  };
  readonly statusOptions: readonly ComplaintStatus[] = [
    'OPEN',
    'IN_PROGRESS',
    'RESOLVED',
    'CLOSED',
  ];

  readonly orders = signal<OrderResponse[] | null>(null);
  readonly complaints = signal<Complaint[] | null>(null);
  readonly selected = signal<Complaint | null>(null);
  readonly messages = signal<ComplaintMessage[] | null>(null);
  readonly statusFilter = signal<ComplaintStatus | 'ALL'>('ALL');
  readonly searchQuery = signal('');

  readonly orderError = signal('');
  readonly listError = signal('');
  readonly formError = signal('');
  readonly threadError = signal('');
  readonly statusFeedback = signal('');
  readonly creating = signal(false);
  readonly sending = signal(false);
  readonly updatingStatus = signal(false);
  readonly pendingClose = signal<Complaint | null>(null);

  commandeId = '';
  sujet = '';
  description = '';
  contenu = '';

  readonly isClient = computed(() => this.auth.currentRole() === 'CLIENT');
  readonly isFarmer = computed(() => this.auth.currentRole() === 'AGRICULTEUR');
  readonly isStaff = computed(() => {
    const role = this.auth.currentRole();
    return role === 'ADMIN' || role === 'AGRICULTEUR';
  });

  readonly filteredComplaints = computed(() => {
    const list = this.complaints();
    if (!list) return null;
    const filter = this.statusFilter();
    const query = this.searchQuery().trim().toLowerCase();
    return list.filter(item => {
      const matchStatus = filter === 'ALL' || item.statut === filter;
      const matchQuery =
        !query ||
        item.sujet.toLowerCase().includes(query) ||
        item.commandeId.toLowerCase().includes(query) ||
        item.clientId.toLowerCase().includes(query);
      return matchStatus && matchQuery;
    });
  });

  readonly availableTransitions = computed(() => {
    const current = this.selected();
    if (!current) return [];
    return allowedTransitionsFor(current.statut, this.auth.currentRole());
  });

  constructor() {
    const sessionKeycloakId = this.auth.session()?.keycloakId ?? '';
    const defaultFarmer = this.isFarmer() ? sessionKeycloakId : '';
    if (defaultFarmer) {
      this.farmerId = defaultFarmer;
      this.searchId = defaultFarmer;
    }

    if (this.requestedTab === 'reviews' && this.isFarmer()) {
      this.reviewsTab.set(true);
    }

    if (this.auth.isAuthenticated()) {
      if (this.isClient()) {
        this.loadOrders();
      }
      if (this.isClient() || this.isStaff()) {
        this.loadList();
      }
    }

    if (this.isFarmer() && this.searchId) {
      this.refreshReviews(this.searchId);
    }
  }

  loadOrders() {
    this.orderError.set('');
    this.ordersApi.getCustomerOrders().subscribe({
      next: orders => {
        this.orders.set(orders);
        if (this.requestedId && orders.some(o => String(o.id) === this.requestedId)) {
          this.commandeId = this.requestedId;
          this.reviewOrder = this.requestedId;
        } else if (this.requestedId) {
          this.formError.set('Cette commande ne figure pas dans votre historique.');
        }
      },
      error: e => this.orderError.set(errorText(e, this.auth.isAuthenticated())),
    });
  }

  lookup(id = this.searchId.trim()) {
    if (this.busy()) return;
    this.feedback.set('');
    this.enrichedReview.set(null);
    this.refreshReviews(id);
  }

  loadReviewDetails(review: Review) {
    this.api
      .getReviewById(review._id, this.auth.isAuthenticated())
      .pipe(catchError(() => of(review)))
      .subscribe(full => this.enrichedReview.set(full));
  }

  private refreshReviews(id: string) {
    this.lookupError.set('');
    this.results.set(null);
    this.editingId = '';
    if (!id) return this.lookupError.set('Indiquez l’identifiant (UUID Keycloak) de l’agriculteur.');
    this.searchId = id;
    this.busy.set(true);
    forkJoin({
      reviews: this.api.getFarmerReviews(id),
      average: this.api.getFarmerAverage(id),
    }).subscribe({
      next: result => {
        this.results.set(result);
        this.busy.set(false);
      },
      error: e => {
        this.busy.set(false);
        this.lookupError.set(this.reviewErrorText(e));
      },
    });
  }

  publish() {
    const agriculteurId = this.farmerId.trim();
    if (!this.orders()?.some(o => String(o.id) === this.reviewOrder)) {
      return this.reviewError.set('Sélectionnez une de vos commandes.');
    }
    if (!agriculteurId) return this.reviewError.set('Indiquez l’identifiant de l’agriculteur.');
    this.changeReview(
      this.api.createReview({
        agriculteurId,
        commandeId: this.reviewOrder,
        note: this.rating,
        commentaire: this.comment.trim() || undefined,
      }),
      agriculteurId,
      'Avis publié.',
      true,
    );
  }

  edit(review: Review) {
    this.editingId = review._id;
    this.editRating = review.note;
    this.editComment = review.commentaire ?? '';
    this.feedback.set('');
    this.lookupError.set('');
  }

  save(review: Review) {
    this.changeReview(
      this.api.updateReview(review._id, {
        note: this.editRating,
        commentaire: this.editComment.trim(),
      }),
      review.agriculteurId,
      'Avis modifié.',
    );
  }

  remove(review: Review) {
    if (confirm('Supprimer définitivement cet avis ?')) {
      this.changeReview(
        this.api.deleteReview(review._id),
        review.agriculteurId,
        'Avis supprimé.',
      );
    }
  }

  private changeReview(
    request: Observable<unknown>,
    farmer: string,
    message: string,
    creating = false,
  ) {
    if (this.busy()) return;
    this.reviewError.set('');
    this.lookupError.set('');
    this.feedback.set('');
    this.busy.set(true);
    request.subscribe({
      next: () => {
        if (creating) {
          this.reviewOrder = this.comment = '';
          this.rating = 5;
        }
        this.feedback.set(message);
        this.refreshReviews(farmer);
      },
      error: e => {
        this.busy.set(false);
        (creating ? this.reviewError : this.lookupError).set(this.reviewErrorText(e));
      },
    });
  }

  private reviewErrorText(error: HttpErrorResponse): string {
    switch (error.status) {
      case 409:
        return 'Un avis existe déjà pour cette commande.';
      case 404:
        return 'Commande ou avis introuvable pour ce compte.';
      case 400:
        return 'Vérifiez les identifiants, la note et la longueur du commentaire.';
      default:
        return errorText(error, this.auth.isAuthenticated());
    }
  }

  loadList() {
    this.listError.set('');
    const request$ = this.isClient()
      ? this.api.mine()
      : this.api.getAllComplaints();

    request$.subscribe({
      next: list => this.complaints.set(list),
      error: e => this.listError.set(errorText(e, this.auth.isAuthenticated())),
    });
  }

  create() {
    if (this.creating()) return;
    const sujet = this.sujet.trim();
    const description = this.description.trim();
    if (!this.orders()?.some(o => String(o.id) === this.commandeId)) {
      return this.formError.set('Sélectionnez une de vos commandes.');
    }
    if (sujet.length < 3 || sujet.length > 150) {
      return this.formError.set('Le sujet doit contenir entre 3 et 150 caractères.');
    }
    if (description.length < 10 || description.length > 4000) {
      return this.formError.set('La description doit contenir entre 10 et 4 000 caractères.');
    }
    this.formError.set('');
    this.creating.set(true);
    this.api.create({ commandeId: this.commandeId, sujet, description }).subscribe({
      next: complaint => {
        this.creating.set(false);
        this.sujet = this.description = this.commandeId = '';
        this.complaints.update(list => [complaint, ...(list ?? [])]);
        this.select(complaint);
      },
      error: e => {
        this.creating.set(false);
        this.formError.set(errorText(e, this.auth.isAuthenticated()));
      },
    });
  }

  select(complaint: Complaint) {
    if (this.selected()?._id === complaint._id) {
      this.threadRequest?.unsubscribe();
      this.selected.set(null);
      this.messages.set(null);
      this.threadError.set('');
      this.statusFeedback.set('');
      return;
    }
    this.contenu = '';
    this.selected.set(complaint);
    this.statusFeedback.set('');
    this.threadRequest?.unsubscribe();
    this.messages.set(null);
    this.threadError.set('');

    this.threadRequest = forkJoin({
      detail: this.api.getComplaintById(complaint._id, true).pipe(catchError(() => of(complaint))),
      messages: this.api.messages(complaint._id),
    }).subscribe({
      next: ({ detail, messages }) => {
        this.selected.set(detail);
        this.messages.set(
          messages.sort((a, b) => Date.parse(a.dateEnvoi) - Date.parse(b.dateEnvoi)),
        );
      },
      error: e => this.threadError.set(errorText(e, this.auth.isAuthenticated())),
    });
  }

  changeStatus(complaint: Complaint, nextStatus: ComplaintStatus) {
    if (this.updatingStatus()) return;
    if (nextStatus === 'CLOSED') {
      this.pendingClose.set(complaint);
      return;
    }
    this.performStatusUpdate(complaint, nextStatus);
  }

  cancelClose() {
    if (this.updatingStatus()) return;
    this.pendingClose.set(null);
  }

  confirmClose() {
    const target = this.pendingClose();
    if (!target || this.updatingStatus()) return;
    this.pendingClose.set(null);
    this.performStatusUpdate(target, 'CLOSED');
  }

  private performStatusUpdate(complaint: Complaint, nextStatus: ComplaintStatus) {
    this.updatingStatus.set(true);
    this.threadError.set('');
    this.statusFeedback.set('');

    this.api.updateComplaintStatus(complaint._id, nextStatus).subscribe({
      next: updated => {
        this.updatingStatus.set(false);
        const merged = { ...updated, client: complaint.client };
        this.selected.set(merged);
        this.complaints.update(list =>
          (list ?? []).map(item => (item._id === updated._id ? updated : item)),
        );
        this.statusFeedback.set(`Statut mis à jour : ${this.labels[updated.statut]}.`);
      },
      error: e => {
        this.updatingStatus.set(false);
        this.threadError.set(errorText(e, this.auth.isAuthenticated()));
      },
    });
  }

  send(complaint: Complaint) {
    if (this.sending() || complaint.statut === 'CLOSED') return;
    const text = this.contenu.trim();
    if (!text || text.length > 2000) {
      return this.threadError.set('Le message doit contenir entre 1 et 2 000 caractères.');
    }
    this.sending.set(true);
    this.threadError.set('');
    this.api.send(complaint._id, text).subscribe({
      next: () => {
        this.sending.set(false);
        this.contenu = '';
        this.select(complaint);
      },
      error: e => {
        this.sending.set(false);
        this.threadError.set(errorText(e, this.auth.isAuthenticated()));
      },
    });
  }

  messageAuthorLabel(message: ComplaintMessage, complaint: Complaint): string {
    if (message.auteurId === this.auth.session()?.keycloakId) {
      return 'Vous';
    }
    if (message.auteurId === complaint.clientId && complaint.client) {
      return `${complaint.client.firstName} ${complaint.client.lastName}`.trim();
    }
    return message.auteurId === complaint.clientId ? 'Client' : 'Équipe AgriLink';
  }
}
