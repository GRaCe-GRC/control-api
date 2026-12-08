ALTER TABLE controls
    ADD COLUMN status text NOT NULL DEFAULT 'APPROVED',
    ADD CONSTRAINT controls_status_check CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'));
