CREATE TABLE household_invitations (
    id UUID PRIMARY KEY,
    household_id UUID NOT NULL,
    invited_email VARCHAR(254) NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'REVOKED', 'REJECTED')),
    invited_by_user_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    accepted_at TIMESTAMP WITH TIME ZONE,
    accepted_by_user_id UUID,
    revoked_at TIMESTAMP WITH TIME ZONE,
    revoked_by_user_id UUID,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    rejected_at TIMESTAMP WITH TIME ZONE,

    CONSTRAINT fk_household_invitations_household_id FOREIGN KEY (household_id) REFERENCES households(id),
    CONSTRAINT fk_household_invitations_invited_by_id FOREIGN KEY (invited_by_user_id) REFERENCES app_users(id),
    CONSTRAINT fk_household_invitations_accepted_by_id FOREIGN KEY (accepted_by_user_id) REFERENCES app_users(id),
    CONSTRAINT fk_household_invitations_revoked_by_id FOREIGN KEY (revoked_by_user_id) REFERENCES app_users(id),
    CONSTRAINT uk_household_invitations_token_hash UNIQUE(token_hash),
    CONSTRAINT chk_household_invitations_dates CHECK (expires_at > created_at),
    CONSTRAINT chk_household_invitations_email_lower CHECK (invited_email = lower(invited_email))
);

CREATE UNIQUE INDEX uk_household_invitations_pending_invite ON household_invitations (household_id, invited_email) WHERE status = 'PENDING';
CREATE INDEX idx_household_invitations_household ON household_invitations (household_id);
CREATE INDEX idx_household_invitations_email ON household_invitations (invited_email);
