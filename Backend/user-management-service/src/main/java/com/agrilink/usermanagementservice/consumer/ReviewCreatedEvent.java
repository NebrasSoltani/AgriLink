package com.agrilink.usermanagementservice.consumer;

import java.time.Instant;

public class ReviewCreatedEvent {
    private String reviewId;
    private String agriculteurId;
    private String commandeId;
    private String clientId;
    private Integer note;
    private String commentaire;
    private String dateCreation;

    // Getters and Setters
    public String getReviewId() {
        return reviewId;
    }

    public void setReviewId(String reviewId) {
        this.reviewId = reviewId;
    }

    public String getAgriculteurId() {
        return agriculteurId;
    }

    public void setAgriculteurId(String agriculteurId) {
        this.agriculteurId = agriculteurId;
    }

    public String getCommandeId() {
        return commandeId;
    }

    public void setCommandeId(String commandeId) {
        this.commandeId = commandeId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public Integer getNote() {
        return note;
    }

    public void setNote(Integer note) {
        this.note = note;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public String getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(String dateCreation) {
        this.dateCreation = dateCreation;
    }
}
