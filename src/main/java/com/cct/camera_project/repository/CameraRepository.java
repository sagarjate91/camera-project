package com.cct.camera_project.repository;

import com.cct.camera_project.entity.Camera;
import com.cct.camera_project.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface CameraRepository extends JpaRepository<Camera, Long> {

    List<Camera> findByIsAvailableTrue();

    List<Camera> findBySeller(User seller);

    List<Camera> findByBrand(String brand);

    List<Camera> findByType(Camera.CameraType type);

    @Query("SELECT c FROM Camera c WHERE c.isAvailable = true AND c.price BETWEEN :minPrice AND :maxPrice")
    List<Camera> findAvailableCamerasByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);

    @Query("SELECT c FROM Camera c WHERE c.isAvailable = true AND " +
           "(LOWER(c.brand) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.model) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Camera> findAvailableCamerasByKeyword(@Param("keyword") String keyword);
}
