import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { MS7_BASE_URL } from '../config/customer-relations-api.config';
import {
  Complaint,
  ComplaintMessage,
  ComplaintStatus,
  CreateComplaint,
  CreateReviewRequest,
  FarmerAverage,
  FarmerNotification,
  Review,
  UpdateComplaintStatusRequest,
  UpdateReviewRequest,
} from '../models/customer-relations.model';

@Injectable({ providedIn: 'root' })
export class CustomerRelationsApiService {
  private readonly http = inject(HttpClient);
  private readonly base = `${MS7_BASE_URL}/complaints`;
  private readonly reviews = `${MS7_BASE_URL}/reviews`;
  private readonly notifications = `${MS7_BASE_URL}/notifications`;

  // ==========================================
  // REVIEWS (/api/ms7/reviews)
  // ==========================================

  createReview({ agriculteurId, commandeId, note, commentaire }: CreateReviewRequest) {
    return this.http.post<Review>(this.reviews, {
      agriculteurId,
      commandeId,
      note,
      commentaire,
    });
  }

  getFarmerReviews(id: string) {
    return this.http.get<Review[]>(`${this.reviews}/agriculteur/${encodeURIComponent(id)}`);
  }

  getFarmerAverage(id: string) {
    return this.http.get<FarmerAverage>(
      `${this.reviews}/agriculteur/${encodeURIComponent(id)}/average`,
    );
  }

  getReviewById(id: string, includeUsers = false) {
    const params = includeUsers ? new HttpParams().set('includeUsers', 'true') : undefined;
    return this.http.get<Review>(`${this.reviews}/${encodeURIComponent(id)}`, { params });
  }

  updateReview(id: string, { note, commentaire }: UpdateReviewRequest) {
    return this.http.patch<Review>(`${this.reviews}/${encodeURIComponent(id)}`, {
      note,
      commentaire,
    });
  }

  deleteReview(id: string) {
    return this.http.delete<void>(`${this.reviews}/${encodeURIComponent(id)}`);
  }

  // ==========================================
  // COMPLAINTS (/api/ms7/complaints)
  // ==========================================

  mine() {
    return this.http.get<Complaint[]>(`${this.base}/mine`);
  }

  getAllComplaints() {
    return this.http.get<Complaint[]>(this.base);
  }

  getComplaintById(id: string, includeUsers = false) {
    const params = includeUsers ? new HttpParams().set('includeUsers', 'true') : undefined;
    return this.http.get<Complaint>(`${this.base}/${encodeURIComponent(id)}`, { params });
  }

  create({ commandeId, sujet, description }: CreateComplaint) {
    return this.http.post<Complaint>(this.base, { commandeId, sujet, description });
  }

  updateComplaintStatus(id: string, statut: ComplaintStatus) {
    const body: UpdateComplaintStatusRequest = { statut };
    return this.http.patch<Complaint>(
      `${this.base}/${encodeURIComponent(id)}/status`,
      body,
    );
  }

  // ==========================================
  // COMPLAINT MESSAGES (/api/ms7/complaints/:id/messages)
  // ==========================================

  messages(id: string) {
    return this.http.get<ComplaintMessage[]>(this.thread(id));
  }

  send(id: string, contenu: string) {
    return this.http.post<ComplaintMessage>(this.thread(id), { contenu });
  }

  private thread(id: string) {
    return `${this.base}/${encodeURIComponent(id)}/messages`;
  }

  // ==========================================
  // NOTIFICATIONS (/api/ms7/notifications)
  // ==========================================

  getFarmerNotifications() {
    return this.http.get<FarmerNotification[]>(`${this.notifications}/mine`);
  }

  markNotificationAsRead(id: string) {
    return this.http.patch<FarmerNotification>(`${this.notifications}/${encodeURIComponent(id)}/read`, {});
  }

  markAllNotificationsAsRead() {
    return this.http.patch<{ modifiedCount: number }>(`${this.notifications}/read-all`, {});
  }
}
