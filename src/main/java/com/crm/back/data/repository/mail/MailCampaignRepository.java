package com.crm.back.data.repository.mail;

import com.crm.back.data.entity.mail.MailCampaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MailCampaignRepository extends JpaRepository<MailCampaign, UUID> {

    @Query("""
            select new com.crm.back.data.repository.mail.MailCampaignStats(
                campaign.id,
                campaign.title,
                campaign.content,
                campaign.createdAt,
                max(mail.createdAt),
                count(mail.id),
                count(case when mail.trackingId is not null then mail.id end),
                count(case when mail.viewCount > 0 then mail.id end)
            )
            from MailCampaign campaign
            left join campaign.mails mail
            where campaign.member.id = :memberId
            group by campaign.id, campaign.title, campaign.content, campaign.createdAt
            order by campaign.createdAt desc
            """)
    List<MailCampaignStats> findStatsByMemberId(@Param("memberId") UUID memberId);
}
