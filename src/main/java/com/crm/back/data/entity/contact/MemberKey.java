package com.crm.back.data.entity.contact;

import com.crm.back.data.entity.basic.BaseEntity;
import com.crm.back.data.entity.basic.Member;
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
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Entity
@Table(name = "member_keys")
@Getter
@Builder(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@SQLDelete(sql = "UPDATE member_keys SET deleted = true WHERE id = ? AND deleted = false")
@SQLRestriction("deleted = false")
public class MemberKey extends BaseEntity {

    private static final int KEY_BYTE_LENGTH = 64;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false, comment = "문의 키 고유 식별자")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "key_hash", nullable = false, unique = true, updatable = false, length = 64)
    private String keyHash;

    @Column(name = "expires_at", comment = "문의 키 만료 시각, null이면 만료되지 않음")
    private LocalDateTime until;

    public static IssuedMemberKey issue(Member member, String name, LocalDateTime until) {
        String rawKey = "momentsbase_" + generateKey();
        MemberKey memberKey = MemberKey.builder()
                .member(member)
                .name(name)
                .keyHash(hash(rawKey))
                .until(until)
                .build();
        return new IssuedMemberKey(memberKey, rawKey);
    }

    public static String hash(String rawKey) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawKey.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("문의 키 해시 알고리즘을 사용할 수 없습니다.", e);
        }
    }

    public boolean isExpired() {
        return until != null && !until.isAfter(LocalDateTime.now());
    }

    private static String generateKey() {
        byte[] bytes = new byte[KEY_BYTE_LENGTH];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public record IssuedMemberKey(MemberKey memberKey, String rawKey) {
    }
}
