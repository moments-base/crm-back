package com.crm.back.data.repository.mail;

import com.crm.back.data.entity.mail.MailCampaign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MailCampaignRepository extends JpaRepository<MailCampaign, UUID> {
}
