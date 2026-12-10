package io.github.gracegrc.controlapi.domain.model.exception;

import io.github.gracegrc.controlapi.domain.model.entity.ReviewStatus;
import java.util.UUID;

public class ControlStatusUnchangedException extends RuntimeException {

	public ControlStatusUnchangedException(UUID id, ReviewStatus status) {
		super("Control " + id + " is already " + status + ".");
	}

}
