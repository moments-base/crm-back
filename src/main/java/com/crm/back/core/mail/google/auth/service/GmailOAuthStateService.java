package com.crm.back.core.mail.google.auth.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.crm.back.config.exception.OAuthException;
import com.crm.back.data.entity.mail.GmailOAuthState;
import com.crm.back.data.repository.mail.GmailOAuthStateRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class GmailOAuthStateService {

    private final GmailOAuthStateRepository stateRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ConsumedState consume(String stateHash) {
        GmailOAuthState savedState = stateRepository.findByStateHash(stateHash)
                .orElseThrow(() -> new OAuthException("유효하지 않은 OAuth state입니다."));
        ConsumedState consumed = new ConsumedState(
                savedState.getTeam().getId(),
                savedState.getTeamMember().getId(),
                savedState.getTeamMember().getMember().getId(),
                savedState.getExpiresAt()
        );
        stateRepository.delete(savedState);
        return consumed;
    }

    public record ConsumedState(
            UUID teamId,
            UUID teamMemberId,
            UUID memberId,
            LocalDateTime expiresAt
    ) {
        public boolean isExpired(LocalDateTime now) {
            return !expiresAt.isAfter(now);
        }
    }
}
