package io.github.gracegrc.controlapi.domain.service;

import io.github.gracegrc.controlapi.domain.mapper.ControlMapper;
import io.github.gracegrc.controlapi.domain.model.dto.ControlRequestDto;
import io.github.gracegrc.controlapi.domain.model.dto.ControlResponseDto;
import io.github.gracegrc.controlapi.domain.model.dto.ControlReviewRequestDto;
import io.github.gracegrc.controlapi.domain.model.dto.ControlUpdateRequestDto;
import io.github.gracegrc.controlapi.domain.model.entity.ControlEntity;
import io.github.gracegrc.controlapi.domain.model.entity.ReviewStatus;
import io.github.gracegrc.controlapi.domain.model.exception.ControlAlreadyExistsException;
import io.github.gracegrc.controlapi.domain.model.exception.ControlGroupNotFoundException;
import io.github.gracegrc.controlapi.domain.model.exception.ControlInUseException;
import io.github.gracegrc.controlapi.domain.model.exception.ControlNotFoundException;
import io.github.gracegrc.controlapi.domain.model.exception.ControlParentLoopException;
import io.github.gracegrc.controlapi.domain.model.exception.ControlStatusUnchangedException;
import io.github.gracegrc.controlapi.domain.repository.ControlGroupRepository;
import io.github.gracegrc.controlapi.domain.repository.ControlRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ControlServiceImpl implements ControlService {

	private final ControlRepository controlRepository;

	private final ControlGroupRepository controlGroupRepository;

	public ControlServiceImpl(ControlRepository controlRepository, ControlGroupRepository controlGroupRepository) {
		this.controlRepository = controlRepository;
		this.controlGroupRepository = controlGroupRepository;
	}

	@Override
	public UUID create(ControlRequestDto request) {
		ReviewStatus status = request.status() != null ? request.status() : ReviewStatus.APPROVED;
		ControlEntity control = ControlMapper.toEntity(request, status, Instant.now());
		return save(control).id();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ControlResponseDto> findAll(UUID groupId, UUID parentId, ReviewStatus status) {
		List<ControlEntity> controls;
		if (groupId != null && parentId != null) {
			controls = controlRepository.findByGroupIdAndParentControlId(groupId, parentId);
		}
		else if (groupId != null) {
			controls = controlRepository.findByGroupId(groupId);
		}
		else if (parentId != null) {
			controls = controlRepository.findByParentControlId(parentId);
		}
		else {
			controls = controlRepository.findAll();
		}
		return controls.stream()
			.filter(control -> status == null || status == control.status())
			.map(ControlMapper::toResponseDto)
			.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ControlResponseDto findById(UUID id) {
		return ControlMapper.toResponseDto(findEntity(id));
	}

	@Override
	public ControlResponseDto update(UUID id, ControlUpdateRequestDto request) {
		ControlEntity control = ControlMapper.toEntity(findEntity(id), request);
		rejectParentLoop(id, control.parentControlId());
		return ControlMapper.toResponseDto(save(control));
	}

	@Override
	public ControlResponseDto review(UUID id, ControlReviewRequestDto request) {
		ControlEntity existing = findEntity(id);
		if (existing.status() == request.status()) {
			throw new ControlStatusUnchangedException(id, request.status());
		}
		ControlEntity control = ControlMapper.toEntity(existing, request, Instant.now());
		return ControlMapper.toResponseDto(save(control));
	}

	@Override
	public void delete(UUID id) {
		if (!controlRepository.existsById(id)) {
			throw new ControlNotFoundException(id);
		}
		try {
			controlRepository.deleteById(id);
		}
		catch (DataIntegrityViolationException ex) {
			throw new ControlInUseException(id);
		}
	}

	private ControlEntity findEntity(UUID id) {
		return controlRepository.findById(id).orElseThrow(() -> new ControlNotFoundException(id));
	}

	private void rejectParentLoop(UUID id, UUID parentControlId) {
		if (parentControlId == null) {
			return;
		}
		Map<UUID, List<UUID>> childrenByParent = controlRepository.findAllByParentControlIdIsNotNull()
			.stream()
			.collect(Collectors.groupingBy(ControlEntity::parentControlId,
					Collectors.mapping(ControlEntity::id, Collectors.toList())));
		List<UUID> subtree = new ArrayList<>(List.of(id));
		Set<UUID> seen = new HashSet<>(subtree);
		for (int i = 0; i < subtree.size(); i++) {
			for (UUID child : childrenByParent.getOrDefault(subtree.get(i), List.of())) {
				if (seen.add(child)) {
					subtree.add(child);
				}
			}
		}
		if (seen.contains(parentControlId)) {
			throw new ControlParentLoopException(id);
		}
	}

	private ControlEntity save(ControlEntity control) {
		UUID groupId = control.groupId();
		if (groupId != null && !controlGroupRepository.existsById(groupId)) {
			throw new ControlGroupNotFoundException(groupId);
		}
		UUID parentControlId = control.parentControlId();
		if (parentControlId != null && !controlRepository.existsById(parentControlId)) {
			throw new ControlNotFoundException(parentControlId);
		}
		try {
			return controlRepository.save(control);
		}
		catch (DuplicateKeyException ex) {
			throw new ControlAlreadyExistsException(control.controlRef());
		}
	}

}
