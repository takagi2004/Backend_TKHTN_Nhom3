package nhung.example.nhung.admin;

import nhung.example.nhung.admin.dto.AdminEnqueueCommandRequest;
import nhung.example.nhung.admin.dto.PageResponse;
import nhung.example.nhung.admin.spec.DeviceCommandSpec;
import nhung.example.nhung.command.CommandResponse;
import nhung.example.nhung.command.CreateCommandRequest;
import nhung.example.nhung.command.service.DeviceCommandService;
import nhung.example.nhung.enity.DeviceCommandEntity;
import nhung.example.nhung.repository.DeviceCommandRepository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminCommandService {

    private final DeviceCommandRepository repo;
    private final DeviceCommandService commandService;

    public AdminCommandService(DeviceCommandRepository repo, DeviceCommandService commandService) {
        this.repo = repo;
        this.commandService = commandService;
    }

    @Transactional(readOnly = true)
    public PageResponse<DeviceCommandEntity> search(String gatewayId,
                                                    String deviceId,
                                                    String status,
                                                    String cmd,
                                                    int page,
                                                    int size) {

        Specification<DeviceCommandEntity> spec = Specification.where(DeviceCommandSpec.gatewayId(gatewayId))
                .and(DeviceCommandSpec.deviceId(deviceId))
                .and(DeviceCommandSpec.status(status))
                .and(DeviceCommandSpec.cmd(cmd));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<DeviceCommandEntity> p = repo.findAll(spec, pageable);

        return PageResponse.<DeviceCommandEntity>builder()
                .items(p.getContent())
                .page(page)
                .size(size)
                .totalItems(p.getTotalElements())
                .totalPages(p.getTotalPages())
                .build();
    }

    @Transactional
    public CommandResponse enqueue(AdminEnqueueCommandRequest req) {
        return commandService.createCommand(CreateCommandRequest.builder()
                .gatewayId(req.getGatewayId())
                .deviceId(req.getDeviceId())
                .cmd(req.getCmd())
                .payload(req.getPayload())
                .build());
    }

    @Transactional
    public int deleteAllPending(String gatewayId, String deviceId) {
        if (gatewayId == null || gatewayId.isBlank()) throw new IllegalArgumentException("gatewayId required");
        if (deviceId == null || deviceId.isBlank()) throw new IllegalArgumentException("deviceId required");
        return repo.deleteAllPending(gatewayId, deviceId);
    }
}

