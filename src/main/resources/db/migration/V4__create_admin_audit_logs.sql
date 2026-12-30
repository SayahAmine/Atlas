CREATE TABLE audit_logs (
    id UUID PRIMARY KEY,
    timestamp TIMESTAMP NOT NULL,
    actor_username VARCHAR(100),
    action VARCHAR(60) NOT NULL,
    entity_type VARCHAR(60),
    entity_id UUID,
    summary VARCHAR(500),
    old_values TEXT,
    new_values TEXT,
    ip_address VARCHAR(45),
    user_agent VARCHAR(255)
);

CREATE INDEX idx_audit_ts ON audit_logs (timestamp);
CREATE INDEX idx_audit_actor ON audit_logs (actor_username);
CREATE INDEX idx_audit_action ON audit_logs (action);
CREATE INDEX idx_audit_entity ON audit_logs (entity_type, entity_id);
