package etnotour.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import etnotour.demo.model.TourRoute;
@Repository
public interface TourRouteRepository extends JpaRepository<TourRoute, Long> {
    Optional<TourRoute> findByTourId(Long tourId);
    void deleteByTourId(Long tourId);
}
