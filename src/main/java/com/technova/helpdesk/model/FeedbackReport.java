package com.technova.helpdesk.model;

public record FeedbackReport(long responseCount, Double averageRating) {
    public long getResponseCount() { return responseCount; }
    public Double getAverageRating() { return averageRating; }
}
