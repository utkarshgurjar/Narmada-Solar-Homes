package in.narmadasolar.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "gallery_items")
public class GalleryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 160)
    @Column(name = "title_en", nullable = false, length = 160)
    private String titleEn;

    @NotBlank
    @Size(max = 160)
    @Column(name = "title_hi", nullable = false, length = 160)
    private String titleHi;

    @NotBlank
    @Size(max = 400)
    @Column(name = "caption_en", nullable = false, length = 400)
    private String captionEn;

    @NotBlank
    @Size(max = 400)
    @Column(name = "caption_hi", nullable = false, length = 400)
    private String captionHi;

    @NotBlank
    @Size(max = 80)
    @Column(name = "location_district", nullable = false, length = 80)
    private String locationDistrict;

    @Column(name = "system_kw")
    private Integer systemKw;

    @NotBlank
    @Size(max = 400)
    @Column(name = "image_url", nullable = false, length = 400)
    private String imageUrl;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    @Column(nullable = false)
    private Boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitleEn() { return titleEn; }
    public void setTitleEn(String titleEn) { this.titleEn = titleEn; }

    public String getTitleHi() { return titleHi; }
    public void setTitleHi(String titleHi) { this.titleHi = titleHi; }

    public String getCaptionEn() { return captionEn; }
    public void setCaptionEn(String captionEn) { this.captionEn = captionEn; }

    public String getCaptionHi() { return captionHi; }
    public void setCaptionHi(String captionHi) { this.captionHi = captionHi; }

    public String getLocationDistrict() { return locationDistrict; }
    public void setLocationDistrict(String locationDistrict) { this.locationDistrict = locationDistrict; }

    public Integer getSystemKw() { return systemKw; }
    public void setSystemKw(Integer systemKw) { this.systemKw = systemKw; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
