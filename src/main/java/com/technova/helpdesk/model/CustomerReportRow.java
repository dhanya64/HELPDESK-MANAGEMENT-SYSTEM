package com.technova.helpdesk.model;

public record CustomerReportRow(Long customerId, String customerName, long ticketCount) {
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public long getTicketCount() { return ticketCount; }
}
