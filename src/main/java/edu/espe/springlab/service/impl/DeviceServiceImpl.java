package edu.espe.springlab.service.impl;

import edu.espe.springlab.domain.Device;
import edu.espe.springlab.dto.DeviceRequestData;
import edu.espe.springlab.dto.DeviceResponse;
import edu.espe.springlab.dto.DeviceUpdateData;
import edu.espe.springlab.repository.DeviceRepository;
import edu.espe.springlab.service.DeviceService;
import edu.espe.springlab.web.advice.ConflictException;
import edu.espe.springlab.web.advice.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository repo;

    public DeviceServiceImpl(DeviceRepository repo) {
        this.repo = repo;
    }

    @Override
    public DeviceResponse create(DeviceRequestData request) {
        if (request.getStock() != null && request.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        if (repo.existsBySerial(request.getSerial())) {
            throw new ConflictException("El serial ya esta registrado");
        }
        Device device = new Device();
        device.setSerial(request.getSerial());
        device.setName(request.getName());
        device.setCategory(request.getCategory());
        device.setStock(request.getStock());
        device.setAvailable(true);
        device.setDeleted(false);

        Device saved = repo.save(device);
        return toResponse(saved);
    }

    @Override
    public DeviceResponse getById(Long id) {
        Device device = repo.findById(id).orElseThrow(() -> new NotFoundException("Dispositivo no encontrado"));
        return toResponse(device);
    }

    @Override
    public List<DeviceResponse> list() {
        return repo.findByDeletedFalse().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public DeviceResponse update(Long id, DeviceUpdateData updateData) {
        Device device = repo.findById(id).orElseThrow(() -> new NotFoundException("Dispositivo no encontrado"));

        if (updateData.getName() != null) {
            device.setName(updateData.getName());
        }

        if (updateData.getCategory() != null) {
            device.setCategory(updateData.getCategory());
        }

        if (updateData.getStock() != null) {
            if (updateData.getStock() < 0) {
                throw new IllegalArgumentException("El stock no puede ser negativo");
            }
            device.setStock(updateData.getStock());
        }

        if (updateData.getAvailable() != null) {
            device.setAvailable(updateData.getAvailable());
        }

        return toResponse(repo.save(device));
    }

    @Override
    public DeviceResponse deactivate(Long id) {
        Device device = repo.findById(id).orElseThrow(() -> new NotFoundException("Dispositivo no encontrado"));
        device.setAvailable(false);
        return toResponse(repo.save(device));
    }

    @Override
    public DeviceResponse softDelete(Long id) {
        Device device = repo.findById(id).orElseThrow(() -> new NotFoundException("Dispositivo no encontrado"));
        device.setDeleted(true);
        return toResponse(repo.save(device));
    }

    @Override
    public List<DeviceResponse> searchByCategory(String category) {
        return repo.findByCategoryContainingIgnoreCaseAndDeletedFalse(category).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<DeviceResponse> getLowStock() {
        return repo.findByStockLessThanAndDeletedFalse(5).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public Map<String, Long> getStatistics() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", repo.countByDeletedFalse());
        stats.put("available", repo.countByDeletedFalseAndAvailableTrue());
        stats.put("unavailable", repo.countByDeletedFalseAndAvailableFalse());
        return stats;
    }

    private DeviceResponse toResponse(Device device) {
        DeviceResponse r = new DeviceResponse();
        r.setId(device.getId());
        r.setSerial(device.getSerial());
        r.setName(device.getName());
        r.setCategory(device.getCategory());
        r.setStock(device.getStock());
        r.setAvailable(device.getAvailable());
        r.setDeleted(device.getDeleted());
        return r;
    }
}
