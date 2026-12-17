package in.narmadasolar.repository;

import in.narmadasolar.model.Faq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaqRepository extends JpaRepository<Faq, Long> {
    List<Faq> findByActiveTrueOrderByDisplayOrderAscIdAsc();
    List<Faq> findAllByOrderByDisplayOrderAscIdAsc();
}
