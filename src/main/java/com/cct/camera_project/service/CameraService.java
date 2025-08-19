package com.cct.camera_project.service;

import com.cct.camera_project.dto.CameraDto;
import com.cct.camera_project.entity.Camera;
import com.cct.camera_project.entity.User;
import com.cct.camera_project.repository.CameraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CameraService {

    @Autowired
    private CameraRepository cameraRepository;

    @Transactional(readOnly = true)
    public List<CameraDto> getAllAvailableCameras() {
        return cameraRepository.findByIsAvailableTrue()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CameraDto> getCamerasBySeller(User seller) {
        return cameraRepository.findBySeller(seller)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CameraDto> searchCameras(String keyword) {
        return cameraRepository.findAvailableCamerasByKeyword(keyword)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CameraDto> getCamerasByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return cameraRepository.findAvailableCamerasByPriceRange(minPrice, maxPrice)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CameraDto getCameraById(Long id) {
        Camera camera = cameraRepository.findById(id).orElse(null);
        return camera != null ? convertToDto(camera) : null;
    }

    @Transactional(readOnly = true)
    public Camera getCameraEntityById(Long id) {
        return cameraRepository.findById(id).orElse(null);
    }

    public Camera addCamera(CameraDto cameraDto, User seller) {
        Camera camera = new Camera();
        camera.setBrand(cameraDto.getBrand());
        camera.setModel(cameraDto.getModel());
        camera.setType(cameraDto.getType());
        camera.setPrice(cameraDto.getPrice());
        camera.setDescription(cameraDto.getDescription());
        camera.setCondition(cameraDto.getCondition());
        camera.setImageUrl(cameraDto.getImageUrl());
        camera.setYearOfManufacture(cameraDto.getYearOfManufacture());
        camera.setLensMount(cameraDto.getLensMount());
        camera.setResolution(cameraDto.getResolution());
        camera.setSeller(seller);
        camera.setAvailable(true);

        return cameraRepository.save(camera);
    }

    public Camera updateCamera(Long id, CameraDto cameraDto) {
        Camera camera = cameraRepository.findById(id).orElse(null);
        if (camera != null) {
            camera.setBrand(cameraDto.getBrand());
            camera.setModel(cameraDto.getModel());
            camera.setType(cameraDto.getType());
            camera.setPrice(cameraDto.getPrice());
            camera.setDescription(cameraDto.getDescription());
            camera.setCondition(cameraDto.getCondition());
            camera.setImageUrl(cameraDto.getImageUrl());
            camera.setYearOfManufacture(cameraDto.getYearOfManufacture());
            camera.setLensMount(cameraDto.getLensMount());
            camera.setResolution(cameraDto.getResolution());
            camera.setAvailable(cameraDto.isAvailable());

            return cameraRepository.save(camera);
        }
        return null;
    }

    public void deleteCamera(Long id) {
        cameraRepository.deleteById(id);
    }

    public void markCameraAsSold(Long id) {
        Camera camera = cameraRepository.findById(id).orElse(null);
        if (camera != null) {
            camera.setAvailable(false);
            cameraRepository.save(camera);
        }
    }

    private CameraDto convertToDto(Camera camera) {
        CameraDto dto = new CameraDto();
        dto.setId(camera.getId());
        dto.setBrand(camera.getBrand());
        dto.setModel(camera.getModel());
        dto.setType(camera.getType());
        dto.setPrice(camera.getPrice());
        dto.setDescription(camera.getDescription());
        dto.setCondition(camera.getCondition());
        dto.setImageUrl(camera.getImageUrl());
        dto.setYearOfManufacture(camera.getYearOfManufacture());
        dto.setLensMount(camera.getLensMount());
        dto.setResolution(camera.getResolution());
        dto.setAvailable(camera.isAvailable());
        dto.setSellerName(camera.getSeller().getFirstName() + " " + camera.getSeller().getLastName());
        dto.setSellerId(camera.getSeller().getId());
        return dto;
    }
}
