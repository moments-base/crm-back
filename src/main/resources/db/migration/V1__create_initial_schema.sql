CREATE TABLE members (
    id UUID NOT NULL,
    email VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    picture VARCHAR(255),
    provider VARCHAR(255) NOT NULL,
    provider_id VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_members PRIMARY KEY (id),
    CONSTRAINT uk_members_email UNIQUE (email),
    CONSTRAINT ck_members_role CHECK (role IN ('ROLE_MEMBER', 'ROLE_ADMIN'))
);

CREATE TABLE teams (
    id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_teams PRIMARY KEY (id)
);

CREATE TABLE team_members (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    team_id UUID NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_team_members PRIMARY KEY (id),
    CONSTRAINT fk_team_members_member FOREIGN KEY (member_id) REFERENCES members (id),
    CONSTRAINT fk_team_members_team FOREIGN KEY (team_id) REFERENCES teams (id)
);

CREATE TABLE customers (
    id UUID NOT NULL,
    team_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    affiliation VARCHAR(255),
    email VARCHAR(255),
    phone_number VARCHAR(255),
    summary TEXT,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_customers PRIMARY KEY (id),
    CONSTRAINT fk_customers_team FOREIGN KEY (team_id) REFERENCES teams (id)
);

CREATE TABLE refresh_tokens (
    id UUID NOT NULL,
    member_id UUID NOT NULL,
    token VARCHAR(512) NOT NULL,
    expiry_date TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6),
    updated_at TIMESTAMP(6),
    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT uk_refresh_tokens_member UNIQUE (member_id),
    CONSTRAINT uk_refresh_tokens_token UNIQUE (token),
    CONSTRAINT fk_refresh_tokens_member FOREIGN KEY (member_id) REFERENCES members (id)
);

CREATE INDEX idx_team_members_member_id ON team_members (member_id);
CREATE INDEX idx_team_members_team_id ON team_members (team_id);
CREATE INDEX idx_customers_team_id ON customers (team_id);

COMMENT ON TABLE members IS '회원';
COMMENT ON COLUMN members.id IS '회원 고유 식별자';
COMMENT ON COLUMN members.email IS '이메일 주소';
COMMENT ON COLUMN members.name IS '회원 이름';
COMMENT ON COLUMN members.picture IS '프로필 이미지 URL';
COMMENT ON COLUMN members.provider IS 'OAuth 제공자';
COMMENT ON COLUMN members.provider_id IS 'OAuth 제공자 고유 ID';
COMMENT ON COLUMN members.role IS '회원 권한';

COMMENT ON TABLE teams IS '팀/워크스페이스';
COMMENT ON COLUMN teams.id IS '팀 고유 식별자';
COMMENT ON COLUMN teams.name IS '팀/워크스페이스 이름';

COMMENT ON TABLE team_members IS '팀 회원 매핑';
COMMENT ON COLUMN team_members.id IS '팀 회원 매핑 식별자';
COMMENT ON COLUMN team_members.member_id IS '회원 식별자';
COMMENT ON COLUMN team_members.team_id IS '팀 식별자';

COMMENT ON TABLE customers IS '고객';
COMMENT ON COLUMN customers.id IS '고객 고유 식별자';
COMMENT ON COLUMN customers.team_id IS '소속 팀 식별자';
COMMENT ON COLUMN customers.name IS '고객 이름';
COMMENT ON COLUMN customers.affiliation IS '고객 소속';
COMMENT ON COLUMN customers.email IS '이메일 주소';
COMMENT ON COLUMN customers.phone_number IS '전화번호';
COMMENT ON COLUMN customers.summary IS '고객 요약';

COMMENT ON TABLE refresh_tokens IS '리프레시 토큰';
COMMENT ON COLUMN refresh_tokens.id IS '리프레시 토큰 고유 식별자';
COMMENT ON COLUMN refresh_tokens.member_id IS '연결된 회원';
COMMENT ON COLUMN refresh_tokens.token IS '리프레시 토큰 문자열';
COMMENT ON COLUMN refresh_tokens.expiry_date IS '토큰 만료 일시';
