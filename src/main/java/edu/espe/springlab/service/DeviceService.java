package edu.espe.springlab.service;

import edu.espe.springlab.dto.DeviceRequestData;
import edu.espe.springlab.dto.DeviceResponse;
import edu.espe.springlab.dto.DeviceUpdateData;

import java.util.List;
import java.util.Map;

public interface DeviceService {

    DeviceResponse create(DeviceRequestData request);

    DeviceResponse getById(Long id);

    List<DeviceResponse> list();

    DeviceResponse update(Long id, DeviceUpdateData updateData);

    DeviceResponse deactivate(Long id);

    DeviceResponse softDelete(Long id);

    List<DeviceResponse> searchByCategory(String category);

    List<DeviceResponse> getLowStock();

    Map<String, Long> getStatistics();
}
