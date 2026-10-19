package com.crm.back.data.entity.mail;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamMember;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@SQLDelete(sql = "UPDATE gmail_oauth_connections SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
@Table(name = "gmail_oauth_connections")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class GmailOAuthConnection extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_member_id", nullable = false)
    private TeamMember teamMember;

    @Column(name = "google_email", nullable = false, length = 320)
    private String googleEmail;

    @Column(name = "access_token_encrypted", nullable = false, columnDefinition = "TEXT")
    private String accessTokenEncrypted;

    @Column(name = "refresh_token_encrypted", nullable = false, columnDefinition = "TEXT")
    private String refreshTokenEncrypted;

    @Column(name = "access_token_expires_at", nullable = false)
    private LocalDateTime accessTokenExpiresAt;

    @Column(name = "granted_scopes", columnDefinition = "TEXT")
    private String grantedScopes;

    @Column(name = "gmail_history_id", length = 255)
    private String gmailHistoryId;

    @Column(name = "watch_expires_at")
    private LocalDateTime watchExpiresAt;

    public void reconnect(
            String googleEmail,
            String accessTokenEncrypted,
            String refreshTokenEncrypted,
            LocalDateTime accessTokenExpiresAt,
            String grantedScopes
    ) {
        this.googleEmail = googleEmail;
        this.accessTokenEncrypted = accessTokenEncrypted;
        this.refreshTokenEncrypted = refreshTokenEncrypted;
        this.accessTokenExpiresAt = accessTokenExpiresAt;
        this.grantedScopes = grantedScopes;
    }

    public void refreshAccessToken(String encryptedToken, LocalDateTime expiresAt, String scopes) {
        this.accessTokenEncrypted = encryptedToken;
        this.accessTokenExpiresAt = expiresAt;
        if (scopes != null && !scopes.isBlank()) {
            this.grantedScopes = scopes;
        }
    }

    public void updateWatch(String historyId, LocalDateTime expiresAt) {
        this.gmailHistoryId = historyId;
        this.watchExpiresAt = expiresAt;
    }

    public void updateHistoryId(String historyId) {
        this.gmailHistoryId = historyId;
    }
}
