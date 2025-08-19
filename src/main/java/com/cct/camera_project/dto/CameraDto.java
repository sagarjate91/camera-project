package com.cct.camera_project.dto;

import com.cct.camera_project.entity.Camera;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CameraDto {

    private Long id;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotBlank(message = "Model is required")
    private String model;

    @NotNull(message = "Camera type is required")
    private Camera.CameraType type;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    private String description;

    @NotNull(message = "Condition is required")
    private Camera.CameraCondition condition;

    private String imageUrl;

    private Integer yearOfManufacture;

    private String lensMount;

    private String resolution;

    private boolean isAvailable;

    private String sellerName;

    private Long sellerId;
}
