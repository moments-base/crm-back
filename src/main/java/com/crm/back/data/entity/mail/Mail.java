package com.crm.back.data.entity.mail;

import com.crm.back.data.entity.basic.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "mails")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Mail extends BaseEntity {

    @Id
    @Column(updatable = false, nullable = false, length = 255)
    private String id;

    @Column(name = "tracking_id", nullable = false, unique = true, updatable = false)
    private UUID trackingId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campaign_id", nullable = false)
    private MailCampaign campaign;

    @Column(name = "to_address", nullable = false, length = 320)
    private String to;

    @Builder.Default
    @Column(name = "view_count", nullable = false)
    private int viewCount = 0;

    public void view() {
        viewCount++;
    }
}
