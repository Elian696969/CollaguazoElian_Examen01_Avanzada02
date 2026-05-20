package edu.espe.springlab.repository;

import edu.espe.springlab.domain.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    Optional<Device> findBySerial(String serial);

    boolean existsBySerial(String serial);

    List<Device> findByDeletedFalse();

    List<Device> findByCategoryContainingIgnoreCaseAndDeletedFalse(String category);

    List<Device> findByStockLessThanAndDeletedFalse(Integer stock);

    @Query("SELECT COUNT(d) FROM Device d WHERE d.deleted = false")
    long countByDeletedFalse();

    @Query("SELECT COUNT(d) FROM Device d WHERE d.deleted = false AND d.available = true")
    long countByDeletedFalseAndAvailableTrue();

    @Query("SELECT COUNT(d) FROM Device d WHERE d.deleted = false AND d.available = false")
    long countByDeletedFalseAndAvailableFalse();
}
