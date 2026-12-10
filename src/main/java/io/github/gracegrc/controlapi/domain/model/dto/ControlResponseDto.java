package io.github.gracegrc.controlapi.domain.model.dto;

import io.github.gracegrc.controlapi.domain.model.entity.ReviewStatus;
import java.time.Instant;
import java.util.UUID;

public record ControlResponseDto(
		UUID id,
		UUID groupId,
		UUID parentControlId,
		String controlRef,
		String title,
		String statement,
		ReviewStatus status,
		String reviewedBy,
		Instant reviewedAt,
		String reviewComment,
		Instant createdAt,
		String createdBy) {
}
