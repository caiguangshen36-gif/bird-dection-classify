CREATE INDEX idx_recognition_created ON recognition_record (created_at);
CREATE INDEX idx_recognition_user_status ON recognition_record (user_id, status);
