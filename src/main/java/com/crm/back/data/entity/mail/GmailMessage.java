package com.crm.back.data.entity.mail;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.crm.back.data.entity.basic.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "gmail_messages")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class GmailMessage extends BaseEntity {

    @Id
    @Column(name = "id")
    private UUID messageId;

    @Column(name = "member_id", nullable = false)
    private UUID memberId;

    @Column(name = "google_message_id", nullable = false, length = 255)
    private String googleMessageId;

    @Column(name = "thread_id", length = 255)
    private String threadId;

    @Column(name = "sender_email", nullable = false, length = 320)
    private String senderEmail;

    @Column(name = "to_recipients", nullable = false, columnDefinition = "TEXT")
    private String toRecipients;

    @Column(name = "cc_recipients", nullable = false, columnDefinition = "TEXT")
    private String ccRecipients;

    @Column(name = "bcc_recipients", nullable = false, columnDefinition = "TEXT")
    private String bccRecipients;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(nullable = false)
    private boolean html;

    @ElementCollection
    @CollectionTable(
            name = "gmail_message_open_events",
            joinColumns = @JoinColumn(name = "message_id", referencedColumnName = "id")
    )
    @OrderColumn(name = "opened_order")
    @Column(name = "opened_at", nullable = false)
    @Builder.Default
    private List<LocalDateTime> openedAt = new ArrayList<>();

    public void markOpened(LocalDateTime openedAt) {
        this.openedAt.add(openedAt);
    }
}
