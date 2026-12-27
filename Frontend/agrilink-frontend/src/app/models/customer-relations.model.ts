export type ComplaintStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';

export interface Ms1UserSummary {
  keycloakId: string;
  firstName: string;
  lastName: string;
  phone: string;
  address: string;
  userRole: string;
  status: string;
}

export interface CreateReviewRequest {
  agriculteurId: string;
  commandeId: string;
  note: number;
  commentaire?: string;
}

export interface UpdateReviewRequest {
  note?: number;
  commentaire?: string;
}

export interface Review extends CreateReviewRequest {
  _id: string;
  clientId: string;
  dateCreation: string;
  dateModification: string;
  client?: Ms1UserSummary | null;
  agriculteur?: Ms1UserSummary | null;
}

export interface FarmerAverage {
  agriculteurId: string;
  moyenne: number;
  nombreAvis: number;
}

export interface CreateComplaint {
  commandeId: string;
  sujet: string;
  description: string;
}

export interface UpdateComplaintStatusRequest {
  statut: ComplaintStatus;
}

export interface Complaint extends CreateComplaint {
  _id: string;
  clientId: string;
  statut: ComplaintStatus;
  dateCreation: string;
  dateModification: string;
  client?: Ms1UserSummary | null;
}

export interface ComplaintMessage {
  _id: string;
  complaintId: string;
  auteurId: string;
  contenu: string;
  dateEnvoi: string;
}

export interface FarmerNotification {
  _id: string;
  agriculteurId: string;
  reviewId: string;
  commandeId: string;
  clientId: string;
  note: number;
  commentaire?: string;
  message: string;
  lu: boolean;
  dateCreation: string;
}
