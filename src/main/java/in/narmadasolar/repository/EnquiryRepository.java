package in.narmadasolar.repository;

import in.narmadasolar.model.Enquiry;
import in.narmadasolar.model.EnquiryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnquiryRepository extends JpaRepository<Enquiry, Long> {

    Optional<Enquiry> findByReferenceNumberIgnoreCaseAndMobile(String referenceNumber, String mobile);

    boolean existsByReferenceNumber(String referenceNumber);

    @Query("""
        SELECT e FROM Enquiry e
        WHERE (:status IS NULL OR e.status = :status)
          AND (:district IS NULL OR LOWER(e.district) = LOWER(:district))
          AND (:search IS NULL OR LOWER(e.customerName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(e.referenceNumber) LIKE LOWER(CONCAT('%', :search, '%'))
               OR e.mobile LIKE CONCAT('%', :search, '%')
               OR LOWER(e.cityOrVillage) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY e.createdAt DESC
        """)
    List<Enquiry> searchEnquiries(
            @Param("status") EnquiryStatus status,
            @Param("district") String district,
            @Param("search") String search
    );

    @Query("SELECT DISTINCT e.district FROM Enquiry e ORDER BY e.district ASC")
    List<String> findDistinctDistricts();
}
