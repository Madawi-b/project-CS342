package com.lostfound.lostandfound;

import java.time.LocalDate;

/** Model class: one row of the items table (one Lost / Found report). */
public class Item {
    private long itemId;
    private String title;
    private String description;
    private String reportType;   // "Lost" or "Found"  (column report_type)
    private int categoryId;
    private String categoryName; // filled only when reading (JOIN with item_categories)
    private String location;
    private LocalDate itemDate;
    private String status;       // "Open", "Returned" or "Closed"
    private long reportedBy;     // students.student_id of the reporter

    public Item() { }

    public long getItemId() { return itemId; }
    public void setItemId(long itemId) { this.itemId = itemId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDate getItemDate() { return itemDate; }
    public void setItemDate(LocalDate itemDate) { this.itemDate = itemDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getReportedBy() { return reportedBy; }
    public void setReportedBy(long reportedBy) { this.reportedBy = reportedBy; }
}
