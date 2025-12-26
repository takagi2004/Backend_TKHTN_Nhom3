package nhung.example.nhung.admin;

import nhung.example.nhung.admin.dto.PageResponse;
import nhung.example.nhung.admin.spec.DeviceTelemetrySpec;
import nhung.example.nhung.enity.DeviceTelemetryEntity;
import nhung.example.nhung.repository.DeviceTelemetryRepository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AdminTelemetryService {

    private final DeviceTelemetryRepository repo;

    public AdminTelemetryService(DeviceTelemetryRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public PageResponse<DeviceTelemetryEntity> search(String gatewayId,
                                                      String deviceId,
                                                      String q,
                                                      Instant from,
                                                      Instant to,
                                                      int page,
                                                      int size) {

        Specification<DeviceTelemetryEntity> spec = Specification.where(DeviceTelemetrySpec.gatewayId(gatewayId))
                .and(DeviceTelemetrySpec.deviceId(deviceId))
                .and(DeviceTelemetrySpec.keyword(q))
                .and(DeviceTelemetrySpec.from(from))
                .and(DeviceTelemetrySpec.to(to));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<DeviceTelemetryEntity> p = repo.findAll(spec, pageable);

        return PageResponse.<DeviceTelemetryEntity>builder()
                .items(p.getContent())
                .page(page)
                .size(size)
                .totalItems(p.getTotalElements())
                .totalPages(p.getTotalPages())
                .build();
    }

    @Transactional
    public long deleteByGateway(String gatewayId) {
        if (gatewayId == null || gatewayId.isBlank())
            throw new IllegalArgumentException("gatewayId required");

        // delete theo spec nhanh:
        var all = repo.findAll(DeviceTelemetrySpec.gatewayId(gatewayId));
        long n = all.size();
        repo.deleteAllInBatch(all);
        return n;
    }
}

