package com.technova.helpdesk.model;

import java.util.List;

public record AdminReportsData(
        List<ReportCount> ticketsByStatus,
        List<ReportCount> ticketsByPriority,
        List<ReportCount> ticketsByCategory,
        List<EngineerReportRow> ticketsHandledByEngineer,
        List<CustomerReportRow> customerTicketCounts,
        Double averageResolutionMinutes,
        FeedbackReport feedback,
        List<ReportCount> feedbackByRating) {
    public List<ReportCount> getTicketsByStatus() { return ticketsByStatus; }
    public List<ReportCount> getTicketsByPriority() { return ticketsByPriority; }
    public List<ReportCount> getTicketsByCategory() { return ticketsByCategory; }
    public List<EngineerReportRow> getTicketsHandledByEngineer() { return ticketsHandledByEngineer; }
    public List<CustomerReportRow> getCustomerTicketCounts() { return customerTicketCounts; }
    public Double getAverageResolutionMinutes() { return averageResolutionMinutes; }
    public FeedbackReport getFeedback() { return feedback; }
    public List<ReportCount> getFeedbackByRating() { return feedbackByRating; }
}
