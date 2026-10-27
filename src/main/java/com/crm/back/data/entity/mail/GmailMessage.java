package com.crm.back.data.entity.mail;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.customer.Customer;
import com.crm.back.data.entity.team.Team;
import com.crm.back.data.entity.team.TeamMember;

import jakarta.persistence.Column;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_member_id", nullable = false)
    private TeamMember teamMember;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_message_id")
    private GmailBulkMessage bulkMessage;

    @Column(name = "google_message_id", nullable = false, length = 255)
    private String gmailMessageId;

    @Column(name = "thread_id", length = 255)
    private String threadId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "thread_root_id")
    private GmailMessage threadRoot;

    @Column(name = "reply_order")
    private Integer replyOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "direction", nullable = false, length = 20)
    @Builder.Default
    private GmailMessageDirection direction = GmailMessageDirection.OUTGOING;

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

    @Column(name = "message_id_header", columnDefinition = "TEXT")
    private String messageIdHeader;

    @Column(name = "in_reply_to_header", columnDefinition = "TEXT")
    private String inReplyToHeader;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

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

    public void synchronize(
            Customer customer,
            GmailMessage threadRoot,
            Integer replyOrder,
            GmailMessageDirection direction,
            String threadId,
            String senderEmail,
            String toRecipients,
            String ccRecipients,
            String subject,
            String body,
            boolean html,
            String messageIdHeader,
            String inReplyToHeader,
            LocalDateTime sentAt
    ) {
        this.customer = customer;
        this.threadRoot = threadRoot;
        this.replyOrder = replyOrder;
        this.direction = direction;
        this.threadId = threadId;
        this.senderEmail = senderEmail;
        this.toRecipients = toRecipients;
        this.ccRecipients = ccRecipients;
        this.subject = subject;
        this.body = body;
        this.html = html;
        this.messageIdHeader = messageIdHeader;
        this.inReplyToHeader = inReplyToHeader;
        this.sentAt = sentAt;
    }

    public void synchronizeRemoteMetadata(
            GmailMessage threadRoot,
            Integer replyOrder,
            String messageIdHeader,
            String inReplyToHeader,
            LocalDateTime sentAt
    ) {
        if (threadRoot != this) {
            this.threadRoot = threadRoot;
            this.replyOrder = replyOrder;
        }
        if (messageIdHeader != null && !messageIdHeader.isBlank()) {
            this.messageIdHeader = messageIdHeader;
        }
        if (inReplyToHeader != null && !inReplyToHeader.isBlank()) {
            this.inReplyToHeader = inReplyToHeader;
        }
        if (sentAt != null) {
            this.sentAt = sentAt;
        }
    }
}
