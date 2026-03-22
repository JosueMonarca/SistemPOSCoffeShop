package com.cafeteria.pos.model;

import java.util.List;

public class AuditList {
    private List<AuditEntry> entries;

    public List<AuditEntry> getEntries() { return entries; }
    public void setEntries(List<AuditEntry> entries) { this.entries = entries; }
}
