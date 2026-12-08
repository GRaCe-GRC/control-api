package io.github.gracegrc.controlapi.domain.model.entity;

public final class ReviewStatus {

	public static final String PENDING = "PENDING";

	public static final String APPROVED = "APPROVED";

	public static final String REJECTED = "REJECTED";

	public static final String PATTERN = PENDING + "|" + APPROVED + "|" + REJECTED;

	public static final String MESSAGE = "must be one of " + PENDING + ", " + APPROVED + ", " + REJECTED;

	private ReviewStatus() {
	}

}
