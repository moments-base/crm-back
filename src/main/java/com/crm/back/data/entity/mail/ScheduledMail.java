package com.crm.back.data.entity.mail;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.basic.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "scheduled_mails")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class ScheduledMail extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "to_recipients", nullable = false, columnDefinition = "jsonb")
    private List<String> toRecipients;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "cc_recipients", nullable = false, columnDefinition = "jsonb")
    private List<String> ccRecipients;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "bcc_recipients", nullable = false, columnDefinition = "jsonb")
    private List<String> bccRecipients;

    @Column(nullable = false, length = 255)
    private String subject;

    @Column(name = "body_html", nullable = false, columnDefinition = "TEXT")
    private String bodyHtml;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Builder.Default
    @Column(name = "tracking_enabled", nullable = false)
    private boolean trackingEnabled = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ScheduledMailStatus status;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "failure_message", length = 2000)
    private String failureMessage;

    public void markProcessing() {
        this.status = ScheduledMailStatus.PROCESSING;
    }

    public void markSent() {
        this.status = ScheduledMailStatus.SENT;
        this.sentAt = LocalDateTime.now();
        this.failureMessage = null;
    }

    public void markFailed(String failureMessage) {
        this.status = ScheduledMailStatus.FAILED;
        this.failureMessage = failureMessage != null && failureMessage.length() > 2000
                ? failureMessage.substring(0, 2000)
                : failureMessage;
    }
}
