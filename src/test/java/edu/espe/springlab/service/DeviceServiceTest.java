package edu.espe.springlab.service;

import edu.espe.springlab.domain.Device;
import edu.espe.springlab.dto.DeviceRequestData;
import edu.espe.springlab.dto.DeviceResponse;
import edu.espe.springlab.repository.DeviceRepository;
import edu.espe.springlab.service.impl.DeviceServiceImpl;
import edu.espe.springlab.web.advice.ConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import({DeviceServiceImpl.class})
public class DeviceServiceTest {

    @Autowired
    private DeviceServiceImpl service;

    @Autowired
    private DeviceRepository repository;

    @Test
    void shouldNotAllowDuplicatedSerial() {
        DeviceRequestData r1 = new DeviceRequestData();
        r1.setSerial("ABC-001");
        r1.setName("Dispositivo 1");
        r1.setCategory("Laptop");
        r1.setStock(10);
        service.create(r1);

        DeviceRequestData r2 = new DeviceRequestData();
        r2.setSerial("ABC-001");
        r2.setName("Dispositivo 2");
        r2.setCategory("Laptop");
        r2.setStock(5);

        assertThatThrownBy(() -> service.create(r2))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldNotAllowNegativeStock() {
        DeviceRequestData r = new DeviceRequestData();
        r.setSerial("ABC-002");
        r.setName("Dispositivo Negativo");
        r.setCategory("Laptop");
        r.setStock(-1);

        assertThatThrownBy(() -> service.create(r))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldDeactivateDevice() {
        DeviceRequestData r = new DeviceRequestData();
        r.setSerial("ABC-003");
        r.setName("Dispositivo Activo");
        r.setCategory("Laptop");
        r.setStock(10);
        DeviceResponse created = service.create(r);

        DeviceResponse deactivated = service.deactivate(created.getId());

        assertThat(deactivated.getAvailable()).isFalse();
        assertThat(deactivated.getName()).isEqualTo("Dispositivo Activo");
        assertThat(deactivated.getSerial()).isEqualTo("ABC-003");
        assertThat(deactivated.getCategory()).isEqualTo("Laptop");
    }

    @Test
    void shouldGetStatistics() {
        DeviceRequestData r1 = new DeviceRequestData();
        r1.setSerial("ABC-004");
        r1.setName("Dispositivo 4");
        r1.setCategory("Laptop");
        r1.setStock(10);
        DeviceResponse c1 = service.create(r1);

        DeviceRequestData r2 = new DeviceRequestData();
        r2.setSerial("ABC-005");
        r2.setName("Dispositivo 5");
        r2.setCategory("Laptop");
        r2.setStock(10);
        DeviceResponse c2 = service.create(r2);

        DeviceRequestData r3 = new DeviceRequestData();
        r3.setSerial("ABC-006");
        r3.setName("Dispositivo 6");
        r3.setCategory("Laptop");
        r3.setStock(10);
        DeviceResponse c3 = service.create(r3);
        service.deactivate(c3.getId());

        Map<String, Long> stats = service.getStatistics();

        assertThat(stats.get("total")).isEqualTo(3);
        assertThat(stats.get("available")).isEqualTo(2);
        assertThat(stats.get("unavailable")).isEqualTo(1);
    }

    @Test
    void shouldPerformSoftDelete() {
        DeviceRequestData r = new DeviceRequestData();
        r.setSerial("ABC-007");
        r.setName("Dispositivo 7");
        r.setCategory("Laptop");
        r.setStock(10);
        DeviceResponse created = service.create(r);

        service.softDelete(created.getId());

        Device inDb = repository.findById(created.getId()).orElse(null);
        assertThat(inDb).isNotNull();
        assertThat(inDb.getDeleted()).isTrue();

        List<DeviceResponse> activeList = service.list();
        assertThat(activeList.stream().anyMatch(d -> d.getId().equals(created.getId()))).isFalse();
    }

    @Test
    void shouldSearchByCategoryContaining() {
        DeviceRequestData r1 = new DeviceRequestData();
        r1.setSerial("ABC-008");
        r1.setName("Laptop 1");
        r1.setCategory("Laptop");
        r1.setStock(10);
        service.create(r1);

        DeviceRequestData r2 = new DeviceRequestData();
        r2.setSerial("ABC-009");
        r2.setName("Laptop Gamer 1");
        r2.setCategory("Laptop Gamer");
        r2.setStock(10);
        service.create(r2);

        DeviceRequestData r3 = new DeviceRequestData();
        r3.setSerial("ABC-010");
        r3.setName("Router 1");
        r3.setCategory("Router");
        r3.setStock(10);
        service.create(r3);

        List<DeviceResponse> results = service.searchByCategory("lap");

        assertThat(results).hasSize(2);
        assertThat(results.stream().anyMatch(d -> d.getCategory().equals("Laptop"))).isTrue();
        assertThat(results.stream().anyMatch(d -> d.getCategory().equals("Laptop Gamer"))).isTrue();
        assertThat(results.stream().anyMatch(d -> d.getCategory().equals("Router"))).isFalse();
    }
}
