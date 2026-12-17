package in.narmadasolar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "solar_plans")
public class SolarPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Min(1)
    @Max(500)
    @Column(name = "size_kw", nullable = false, unique = true)
    private Integer sizeKw;

    @NotBlank
    @Size(max = 120)
    @Column(name = "name_en", nullable = false, length = 120)
    private String nameEn;

    @NotBlank
    @Size(max = 120)
    @Column(name = "name_hi", nullable = false, length = 120)
    private String nameHi;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "indicative_price_inr", nullable = false, precision = 12, scale = 2)
    private BigDecimal indicativePriceInr;

    @NotNull
    @Min(1)
    @Column(name = "approx_monthly_units", nullable = false)
    private Integer approxMonthlyUnits;

    @NotNull
    @Min(1)
    @Column(name = "roof_area_sqm", nullable = false)
    private Integer roofAreaSqm;

    @NotBlank
    @Size(max = 300)
    @Column(name = "suits_en", nullable = false, length = 300)
    private String suitsEn;

    @NotBlank
    @Size(max = 300)
    @Column(name = "suits_hi", nullable = false, length = 300)
    private String suitsHi;

    @DecimalMin("0.00")
    @Column(name = "panels_cost", precision = 12, scale = 2)
    private BigDecimal panelsCost;

    @DecimalMin("0.00")
    @Column(name = "inverter_cost", precision = 12, scale = 2)
    private BigDecimal inverterCost;

    @DecimalMin("0.00")
    @Column(name = "structure_cost", precision = 12, scale = 2)
    private BigDecimal structureCost;

    @DecimalMin("0.00")
    @Column(name = "wiring_protection_cost", precision = 12, scale = 2)
    private BigDecimal wiringProtectionCost;

    @DecimalMin("0.00")
    @Column(name = "installation_cost", precision = 12, scale = 2)
    private BigDecimal installationCost;

    @DecimalMin("0.00")
    @Column(name = "net_metering_cost", precision = 12, scale = 2)
    private BigDecimal netMeteringCost;

    @Size(max = 255)
    @Column(name = "warranty_summary_en", length = 255)
    private String warrantySummaryEn;

    @Size(max = 255)
    @Column(name = "warranty_summary_hi", length = 255)
    private String warrantySummaryHi;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Integer getSizeKw() { return sizeKw; }
    public void setSizeKw(Integer sizeKw) { this.sizeKw = sizeKw; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getNameHi() { return nameHi; }
    public void setNameHi(String nameHi) { this.nameHi = nameHi; }

    public BigDecimal getIndicativePriceInr() { return indicativePriceInr; }
    public void setIndicativePriceInr(BigDecimal indicativePriceInr) { this.indicativePriceInr = indicativePriceInr; }

    public Integer getApproxMonthlyUnits() { return approxMonthlyUnits; }
    public void setApproxMonthlyUnits(Integer approxMonthlyUnits) { this.approxMonthlyUnits = approxMonthlyUnits; }

    public Integer getRoofAreaSqm() { return roofAreaSqm; }
    public void setRoofAreaSqm(Integer roofAreaSqm) { this.roofAreaSqm = roofAreaSqm; }

    public String getSuitsEn() { return suitsEn; }
    public void setSuitsEn(String suitsEn) { this.suitsEn = suitsEn; }

    public String getSuitsHi() { return suitsHi; }
    public void setSuitsHi(String suitsHi) { this.suitsHi = suitsHi; }

    public BigDecimal getPanelsCost() { return panelsCost; }
    public void setPanelsCost(BigDecimal panelsCost) { this.panelsCost = panelsCost; }

    public BigDecimal getInverterCost() { return inverterCost; }
    public void setInverterCost(BigDecimal inverterCost) { this.inverterCost = inverterCost; }

    public BigDecimal getStructureCost() { return structureCost; }
    public void setStructureCost(BigDecimal structureCost) { this.structureCost = structureCost; }

    public BigDecimal getWiringProtectionCost() { return wiringProtectionCost; }
    public void setWiringProtectionCost(BigDecimal wiringProtectionCost) { this.wiringProtectionCost = wiringProtectionCost; }

    public BigDecimal getInstallationCost() { return installationCost; }
    public void setInstallationCost(BigDecimal installationCost) { this.installationCost = installationCost; }

    public BigDecimal getNetMeteringCost() { return netMeteringCost; }
    public void setNetMeteringCost(BigDecimal netMeteringCost) { this.netMeteringCost = netMeteringCost; }

    public String getWarrantySummaryEn() { return warrantySummaryEn; }
    public void setWarrantySummaryEn(String warrantySummaryEn) { this.warrantySummaryEn = warrantySummaryEn; }

    public String getWarrantySummaryHi() { return warrantySummaryHi; }
    public void setWarrantySummaryHi(String warrantySummaryHi) { this.warrantySummaryHi = warrantySummaryHi; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
