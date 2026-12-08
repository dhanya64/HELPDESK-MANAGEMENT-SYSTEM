package com.technova.helpdesk.model;

public record ReportCount(String label, long count) {
    public String getLabel() { return label; }
    public long getCount() { return count; }
}
