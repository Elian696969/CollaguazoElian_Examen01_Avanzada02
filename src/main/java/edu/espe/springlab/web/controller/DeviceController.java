package edu.espe.springlab.web.controller;

import edu.espe.springlab.dto.DeviceRequestData;
import edu.espe.springlab.dto.DeviceResponse;
import edu.espe.springlab.dto.DeviceUpdateData;
import edu.espe.springlab.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collaguazoelian/devices")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @PostMapping
    public ResponseEntity<DeviceResponse> create(@Valid @RequestBody DeviceRequestData request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deviceService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeviceResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<DeviceResponse>> getAll() {
        return ResponseEntity.ok(deviceService.list());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeviceResponse> update(@PathVariable Long id, @Valid @RequestBody DeviceUpdateData updateData) {
        return ResponseEntity.ok(deviceService.update(id, updateData));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<DeviceResponse> deactivate(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.deactivate(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<DeviceResponse> softDelete(@PathVariable Long id) {
        return ResponseEntity.ok(deviceService.softDelete(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeviceResponse>> searchByCategory(@RequestParam String category) {
        return ResponseEntity.ok(deviceService.searchByCategory(category));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<DeviceResponse>> getLowStock() {
        return ResponseEntity.ok(deviceService.getLowStock());
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Long>> getStatistics() {
        return ResponseEntity.ok(deviceService.getStatistics());
    }
}
