package in.narmadasolar.repository;

import in.narmadasolar.model.GalleryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GalleryItemRepository extends JpaRepository<GalleryItem, Long> {
    List<GalleryItem> findByActiveTrueOrderByDisplayOrderAscIdAsc();
    List<GalleryItem> findAllByOrderByDisplayOrderAscIdAsc();
}
