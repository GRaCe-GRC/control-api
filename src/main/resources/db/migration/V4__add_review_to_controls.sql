ALTER TABLE controls
    ADD COLUMN reviewed_by varchar(255),
    ADD COLUMN reviewed_at timestamptz,
    ADD COLUMN review_comment text,
    ADD CONSTRAINT controls_review_comment_check CHECK (char_length(review_comment) <= 2000);
