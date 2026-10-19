ALTER TABLE gmail_oauth_states
    ADD COLUMN team_id UUID,
    ADD COLUMN team_member_id UUID;

WITH memberships AS (
    SELECT DISTINCT ON (team_member.member_id)
           team_member.member_id,
           team_member.id,
           team_member.team_id
    FROM team_members team_member
    WHERE team_member.deleted = FALSE
    ORDER BY
        team_member.member_id,
        team_member.created_at ASC NULLS LAST,
        team_member.id ASC
)
UPDATE gmail_oauth_states state
SET team_member_id = membership.id,
    team_id = membership.team_id
FROM memberships membership
WHERE membership.member_id = state.member_id;

-- Keep the legacy member_id nullable so existing OAuth state data is preserved.
ALTER TABLE gmail_oauth_states
    ALTER COLUMN member_id DROP NOT NULL;

ALTER TABLE customers
    ADD COLUMN funnel_status VARCHAR(32);

WITH latest_funnels AS (
    SELECT DISTINCT ON (funnel.customer_id)
           funnel.customer_id,
           funnel.status
    FROM customer_funnels funnel
    WHERE funnel.deleted = FALSE
    ORDER BY
        funnel.customer_id,
        funnel.updated_at DESC NULLS LAST,
        funnel.created_at DESC NULLS LAST,
        funnel.id DESC
)
UPDATE customers customer
SET funnel_status = latest_funnel.status
FROM latest_funnels latest_funnel
WHERE latest_funnel.customer_id = customer.id;

UPDATE customers
SET funnel_status = 'POTENTIAL'
WHERE funnel_status IS NULL;

ALTER TABLE customers
    ALTER COLUMN funnel_status SET NOT NULL;

CREATE INDEX idx_customers_team_funnel_status
    ON customers (team_id, funnel_status);
