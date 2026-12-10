package io.github.gracegrc.controlapi.domain.service;

import io.github.gracegrc.controlapi.domain.model.dto.ControlRequestDto;
import io.github.gracegrc.controlapi.domain.model.dto.ControlResponseDto;
import io.github.gracegrc.controlapi.domain.model.dto.ControlReviewRequestDto;
import io.github.gracegrc.controlapi.domain.model.dto.ControlUpdateRequestDto;
import io.github.gracegrc.controlapi.domain.model.entity.ReviewStatus;
import java.util.List;
import java.util.UUID;

public interface ControlService {

	UUID create(ControlRequestDto request);

	List<ControlResponseDto> findAll(UUID groupId, UUID parentId, ReviewStatus status);

	ControlResponseDto findById(UUID id);

	ControlResponseDto update(UUID id, ControlUpdateRequestDto request);

	ControlResponseDto review(UUID id, ControlReviewRequestDto request);

	void delete(UUID id);

}
