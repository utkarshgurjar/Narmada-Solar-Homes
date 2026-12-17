package in.narmadasolar.repository;

import in.narmadasolar.model.SolarPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SolarPlanRepository extends JpaRepository<SolarPlan, Long> {
    List<SolarPlan> findByActiveTrueOrderByDisplayOrderAscSizeKwAsc();
    List<SolarPlan> findAllByOrderByDisplayOrderAscSizeKwAsc();
    Optional<SolarPlan> findBySizeKw(Integer sizeKw);
}
