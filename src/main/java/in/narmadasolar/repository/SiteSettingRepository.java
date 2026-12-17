package in.narmadasolar.repository;

import in.narmadasolar.model.SiteSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SiteSettingRepository extends JpaRepository<SiteSetting, String> {
    List<SiteSetting> findAllByOrderBySettingKeyAsc();
}
