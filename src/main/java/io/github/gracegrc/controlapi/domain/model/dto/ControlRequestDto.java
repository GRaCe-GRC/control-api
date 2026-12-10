package io.github.gracegrc.controlapi.domain.model.dto;

import io.github.gracegrc.controlapi.domain.model.entity.ReviewStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record ControlRequestDto(
		UUID groupId,
		UUID parentControlId,
		@NotBlank @Size(max = 255) String controlRef,
		@NotBlank @Size(max = 255) String title,
		String statement,
		ReviewStatus status,
		@NotBlank @Size(max = 255) String createdBy) {
}
