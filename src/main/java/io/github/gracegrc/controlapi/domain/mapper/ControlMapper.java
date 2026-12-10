package io.github.gracegrc.controlapi.domain.mapper;

import io.github.gracegrc.controlapi.domain.model.dto.ControlRequestDto;
import io.github.gracegrc.controlapi.domain.model.dto.ControlResponseDto;
import io.github.gracegrc.controlapi.domain.model.dto.ControlReviewRequestDto;
import io.github.gracegrc.controlapi.domain.model.dto.ControlUpdateRequestDto;
import io.github.gracegrc.controlapi.domain.model.entity.ControlEntity;
import io.github.gracegrc.controlapi.domain.model.entity.ReviewStatus;
import java.time.Instant;

public final class ControlMapper {

	private ControlMapper() {
	}

	public static ControlEntity toEntity(ControlRequestDto request, ReviewStatus status, Instant createdAt) {
		return new ControlEntity(null, request.groupId(), request.parentControlId(), request.controlRef(),
				request.title(), request.statement(), status, null, null, null, createdAt, request.createdBy());
	}

	public static ControlEntity toEntity(ControlEntity existing, ControlUpdateRequestDto request) {
		return new ControlEntity(existing.id(), request.groupId(), request.parentControlId(), request.controlRef(),
				request.title(), request.statement(), existing.status(), existing.reviewedBy(), existing.reviewedAt(),
				existing.reviewComment(), existing.createdAt(), existing.createdBy());
	}

	public static ControlEntity toEntity(ControlEntity existing, ControlReviewRequestDto request, Instant reviewedAt) {
		return new ControlEntity(existing.id(), existing.groupId(), existing.parentControlId(), existing.controlRef(),
				existing.title(), existing.statement(), request.status(), request.reviewedBy(), reviewedAt,
				request.comment(), existing.createdAt(), existing.createdBy());
	}

	public static ControlResponseDto toResponseDto(ControlEntity entity) {
		return new ControlResponseDto(entity.id(), entity.groupId(), entity.parentControlId(), entity.controlRef(),
				entity.title(), entity.statement(), entity.status(), entity.reviewedBy(), entity.reviewedAt(),
				entity.reviewComment(), entity.createdAt(), entity.createdBy());
	}

}
