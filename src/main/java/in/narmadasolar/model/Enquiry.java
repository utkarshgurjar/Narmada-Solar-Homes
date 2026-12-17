package in.narmadasolar.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "enquiries")
public class Enquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_number", nullable = false, unique = true, length = 32)
    private String referenceNumber;

    @Column(name = "customer_name", nullable = false, length = 120)
    private String customerName;

    @Column(nullable = false, length = 15)
    private String mobile;

    @Column(name = "city_or_village", nullable = false, length = 120)
    private String cityOrVillage;

    @Column(nullable = false, length = 80)
    private String district;

    @Column(nullable = false, length = 10)
    private String pincode;

    @Column(name = "monthly_bill_inr")
    private Integer monthlyBillInr;

    @Column(name = "roof_type", nullable = false, length = 60)
    private String roofType;

    @Column(name = "preferred_visit_date")
    private LocalDate preferredVisitDate;

    @Column(name = "scheduled_visit_date")
    private LocalDate scheduledVisitDate;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "consent_given", nullable = false)
    private Boolean consentGiven = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private EnquiryStatus status = EnquiryStatus.NEW;

    @Column(name = "admin_notes", columnDefinition = "TEXT")
    private String adminNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.status == null) {
            this.status = EnquiryStatus.NEW;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getCityOrVillage() { return cityOrVillage; }
    public void setCityOrVillage(String cityOrVillage) { this.cityOrVillage = cityOrVillage; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public Integer getMonthlyBillInr() { return monthlyBillInr; }
    public void setMonthlyBillInr(Integer monthlyBillInr) { this.monthlyBillInr = monthlyBillInr; }

    public String getRoofType() { return roofType; }
    public void setRoofType(String roofType) { this.roofType = roofType; }

    public LocalDate getPreferredVisitDate() { return preferredVisitDate; }
    public void setPreferredVisitDate(LocalDate preferredVisitDate) { this.preferredVisitDate = preferredVisitDate; }

    public LocalDate getScheduledVisitDate() { return scheduledVisitDate; }
    public void setScheduledVisitDate(LocalDate scheduledVisitDate) { this.scheduledVisitDate = scheduledVisitDate; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Boolean getConsentGiven() { return consentGiven; }
    public void setConsentGiven(Boolean consentGiven) { this.consentGiven = consentGiven; }

    public EnquiryStatus getStatus() { return status; }
    public void setStatus(EnquiryStatus status) { this.status = status; }

    public String getAdminNotes() { return adminNotes; }
    public void setAdminNotes(String adminNotes) { this.adminNotes = adminNotes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
