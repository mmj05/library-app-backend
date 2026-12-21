-- Unread tracking for the user <-> admin message flow.
--   admin_read = false  -> a user question the admin has not seen yet
--   user_read  = false  -> an admin response the user has not seen yet
ALTER TABLE message ADD COLUMN admin_read BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE message ADD COLUMN user_read  BOOLEAN NOT NULL DEFAULT TRUE;

-- Existing questions that are still unanswered count as unread for the admin.
UPDATE message SET admin_read = FALSE WHERE closed = FALSE;

ALTER TABLE message ALTER COLUMN admin_read SET DEFAULT FALSE;

CREATE INDEX idx_message_user_unread  ON message (user_email) WHERE user_read = FALSE;
CREATE INDEX idx_message_admin_unread ON message (id) WHERE admin_read = FALSE;
