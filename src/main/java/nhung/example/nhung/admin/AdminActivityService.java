package nhung.example.nhung.admin;

import nhung.example.nhung.admin.dto.ActivityLogDto;
import nhung.example.nhung.admin.dto.PageResponse;
import nhung.example.nhung.admin.spec.ActivityLogSpec;
import nhung.example.nhung.enity.ActivityLogEntity;
import nhung.example.nhung.repository.ActivityLogRepository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminActivityService {

    private final ActivityLogRepository repo;

    public AdminActivityService(ActivityLogRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public PageResponse<ActivityLogDto> search(
            String gatewayId,
            String actionType,
            String q,
            Long actorUserId,
            Long targetUserId,
            Instant from,
            Instant to,
            int page,
            int size
    ) {
        Specification<ActivityLogEntity> spec = Specification.where(alwaysTrue());

        spec = andIfNotNull(spec, ActivityLogSpec.gatewayId(gatewayId));
        spec = andIfNotNull(spec, ActivityLogSpec.actionType(actionType));
        spec = andIfNotNull(spec, ActivityLogSpec.keyword(q));
        spec = andIfNotNull(spec, ActivityLogSpec.actorUserId(actorUserId));
        spec = andIfNotNull(spec, ActivityLogSpec.targetUserId(targetUserId));
        spec = andIfNotNull(spec, ActivityLogSpec.from(from));
        spec = andIfNotNull(spec, ActivityLogSpec.to(to));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ActivityLogEntity> p = repo.findAll(spec, pageable);

        return PageResponse.<ActivityLogDto>builder()
                .items(p.getContent().stream().map(this::toDto).toList())
                .page(page)
                .size(size)
                .totalItems(p.getTotalElements())
                .totalPages(p.getTotalPages())
                .build();
    }

    private static <T> Specification<T> andIfNotNull(Specification<T> base, Specification<T> other) {
        return (other == null) ? base : base.and(other);
    }

    private static Specification<ActivityLogEntity> alwaysTrue() {
        return (root, query, cb) -> cb.conjunction();
    }

    private ActivityLogDto toDto(ActivityLogEntity a) {
        return ActivityLogDto.builder()
                .id(a.getId())
                .userId(a.getUser() == null ? null : a.getUser().getId())
                .username(a.getUser() == null ? null : a.getUser().getUsername())
                .fullName(a.getUser() == null ? null : a.getUser().getFullName())
                .gatewayId(a.getGatewayId())
                .deviceId(a.getDeviceId())
                .actionType(a.getActionType())
                .targetType(a.getTargetType())
                .targetIndex(a.getTargetIndex())
                .targetId(a.getTargetId())
                .detail(a.getDetail())
                .beforeValue(a.getBeforeValue())
                .afterValue(a.getAfterValue())
                .ipAddress(a.getIpAddress())
                .createdAt(a.getCreatedAt())
                .build();
    }
    @Transactional(readOnly = true)
    public ActivityLogEntity get(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Activity not found"));
    }

    @Transactional(readOnly = true)
    public List<ActivityLogEntity> byDevice(String targetType, Integer targetIndex, Long targetId, int limit) {
        ActivityLogEntity.TargetType tt = ActivityLogEntity.TargetType.valueOf(targetType);

        List<ActivityLogEntity> list;
        if (targetId != null) {
            // bạn đang KHÔNG có repo method global targetType+targetId => tạm dùng gateway null thì không lọc được
            // => cách đúng là thêm method repo (mục 3 bên dưới)
            list = repo.findTop200ByTargetTypeAndTargetIdOrderByCreatedAtDesc(tt, targetId);
        } else if (targetIndex != null) {
            list = repo.findTop200ByTargetTypeAndTargetIndexOrderByCreatedAtDesc(tt, targetIndex);
        } else {
            // fallback
            list = repo.findTop200ByOrderByCreatedAtDesc();
        }

        if (limit > 0 && list.size() > limit) return list.subList(0, limit);
        return list;
    }
    @Transactional(readOnly = true)
    public PageResponse<ActivityLogEntity> activityOfUser(Long userId, int page, int size) {
        Specification<ActivityLogEntity> spec = (root, query, cb) -> cb.or(
                cb.equal(root.get("user").get("id"), userId), // user là người thao tác (actor)
                cb.and(
                        cb.equal(root.get("targetType"), ActivityLogEntity.TargetType.USER),
                        cb.equal(root.get("targetId"), userId) // user là đối tượng bị tác động
                )
        );

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ActivityLogEntity> p = repo.findAll(spec, pageable);

        return PageResponse.<ActivityLogEntity>builder()
                .items(p.getContent())
                .page(page)
                .size(size)
                .totalItems(p.getTotalElements())
                .totalPages(p.getTotalPages())
                .build();
    }

}
