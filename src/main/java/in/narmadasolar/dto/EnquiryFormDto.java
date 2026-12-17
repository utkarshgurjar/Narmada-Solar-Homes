package in.narmadasolar.dto;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class EnquiryFormDto {

    @NotBlank(message = "{validation.name.required}")
    @Size(min = 2, max = 120)
    private String customerName;

    @NotBlank(message = "{validation.mobile.required}")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "{validation.mobile.invalid}")
    private String mobile;

    @NotBlank(message = "{validation.city.required}")
    @Size(min = 2, max = 120)
    private String cityOrVillage;

    @NotBlank(message = "{validation.district.required}")
    @Size(min = 2, max = 80)
    private String district;

    @NotBlank(message = "{validation.pincode.required}")
    @Pattern(regexp = "^[1-9]\\d{5}$", message = "{validation.pincode.invalid}")
    private String pincode;

    @Min(value = 100, message = "{validation.bill.min}")
    @Max(value = 500000, message = "{validation.bill.max}")
    private Integer monthlyBillInr;

    @NotBlank(message = "{validation.roof.required}")
    @Size(max = 60)
    private String roofType;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate preferredVisitDate;

    @Size(max = 1000)
    private String message;

    @AssertTrue(message = "{validation.consent.required}")
    private boolean consentGiven;

    // Anti-spam honeypot & form timing token
    private String website;
    private Long formLoadedAt;

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) {
        if (mobile == null) {
            this.mobile = null;
            return;
        }
        String digits = mobile.replaceAll("[^0-9]", "");
        if (digits.length() == 12 && digits.startsWith("91")) {
            digits = digits.substring(2);
        } else if (digits.length() == 11 && digits.startsWith("0")) {
            digits = digits.substring(1);
        }
        this.mobile = digits;
    }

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

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isConsentGiven() { return consentGiven; }
    public void setConsentGiven(boolean consentGiven) { this.consentGiven = consentGiven; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public Long getFormLoadedAt() { return formLoadedAt; }
    public void setFormLoadedAt(Long formLoadedAt) { this.formLoadedAt = formLoadedAt; }
}
