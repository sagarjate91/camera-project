package com.cct.camera_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cameras")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Camera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CameraType type;

    @Column(nullable = false)
    private BigDecimal price;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CameraCondition condition;

    private String imageUrl;

    private Integer yearOfManufacture;

    private String lensMount;

    private String resolution;

    private boolean isAvailable = true;

    @Column(nullable = false)
    private LocalDateTime listedAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    public enum CameraType {
        DSLR, MIRRORLESS, POINT_AND_SHOOT, FILM, INSTANT, ACTION
    }

    public enum CameraCondition {
        NEW, LIKE_NEW, EXCELLENT, GOOD, FAIR, POOR
    }
}
