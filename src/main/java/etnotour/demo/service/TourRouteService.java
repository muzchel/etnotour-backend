package etnotour.demo.service;

import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import etnotour.demo.dto.RoutePointDTO;
import etnotour.demo.dto.TourRouteDTO;
import etnotour.demo.model.RoutePoint;
import etnotour.demo.model.TourRoute;
import etnotour.demo.repository.TourRouteRepository;

@Service
@Transactional  // ← ДОБАВЬТЕ ЭТУ АННОТАЦИЮ!
public class TourRouteService {
    
    @Autowired
    private TourRouteRepository routeRepository;

    // --- Сохранение нового маршрута ---
    public TourRoute saveRoute(Long tourId, TourRoute route) {
        route.setTourId(tourId);
        return routeRepository.save(route);
    }

    // --- Получение маршрута по tourId ---
    @Transactional(readOnly = true)
    public Optional<TourRoute> getRoute(Long tourId) {
        return routeRepository.findByTourId(tourId);
    }

    // --- Удаление маршрута ---
  public void deleteRoute(Long tourId) {
    // Сначала находим маршрут
    Optional<TourRoute> routeOpt = routeRepository.findByTourId(tourId);
    if (routeOpt.isPresent()) {
        TourRoute route = routeOpt.get();
        
        // УДАЛЯЕМ СНАЧАЛА ТОЧКИ (очень важно!)
        if (route.getPoints() != null && !route.getPoints().isEmpty()) {
            route.getPoints().clear(); // Очищаем коллекцию
            routeRepository.save(route); // Сохраняем изменения (удалит точки благодаря orphanRemoval)
        }
        
        // Теперь удаляем сам маршрут
        routeRepository.delete(route);
    }
}

    // --- ОБНОВЛЕНИЕ маршрута (ИСПРАВЛЕННЫЙ МЕТОД!) ---
  // --- ОБНОВЛЕНИЕ маршрута (ИСПРАВЛЕННЫЙ МЕТОД!) ---
public TourRoute updateRoute(Long tourId, TourRoute updatedRoute) {
    Optional<TourRoute> existing = routeRepository.findByTourId(tourId);
    
    if (existing.isPresent()) {
        TourRoute route = existing.get();
        
        // ВАЖНО: Используем правильный сеттер
        route.setPoints(updatedRoute.getPoints()); // Это вызовет clear() и addAll()
        
        route.setTotalDistance(updatedRoute.getTotalDistance());
        route.setEstimatedTime(updatedRoute.getEstimatedTime());
        route.setPolyline(updatedRoute.getPolyline());
        
        return routeRepository.save(route);
    } else {
        // Если маршрута нет - создаем новый
        updatedRoute.setTourId(tourId);
        return routeRepository.save(updatedRoute);
    }
}
    // --- Преобразование сущности → DTO ---
    public TourRouteDTO toDTO(TourRoute route) {
        TourRouteDTO dto = new TourRouteDTO();
        dto.setTourId(route.getTourId());
        dto.setTotalDistance(route.getTotalDistance());
        dto.setEstimatedTime(route.getEstimatedTime());
        dto.setPolyline(route.getPolyline());

        if (route.getPoints() != null) {
            dto.setPoints(route.getPoints().stream().map(p -> {
                RoutePointDTO rp = new RoutePointDTO();
                rp.setLatitude(p.getLatitude());
                rp.setLongitude(p.getLongitude());
                rp.setName(p.getName());
                rp.setDescription(p.getDescription());
                rp.setPointOrder(p.getPointOrder());
                rp.setType(p.getType());
                return rp;
            }).collect(Collectors.toList()));
        }

        return dto;
    }

    // --- Преобразование DTO → сущность ---
    public TourRoute fromDTO(Long tourId, TourRouteDTO dto) {
        TourRoute route = new TourRoute();
        route.setTourId(tourId);
        route.setTotalDistance(dto.getTotalDistance());
        route.setEstimatedTime(dto.getEstimatedTime());
        route.setPolyline(dto.getPolyline());

        if (dto.getPoints() != null) {
            route.setPoints(dto.getPoints().stream().map(p -> {
                RoutePoint point = new RoutePoint();
                point.setLatitude(p.getLatitude());
                point.setLongitude(p.getLongitude());
                point.setName(p.getName());
                point.setDescription(p.getDescription());
                point.setPointOrder(p.getPointOrder());
                point.setType(p.getType());
                return point;
            }).collect(Collectors.toList()));
        }

        return route;
    }
}