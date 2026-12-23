package com.invitation.common.business;
import com.invitation.common.security.JwtConfig;
import com.invitation.base.annotation.Business;
import com.invitation.base.exception.LogicException;
import com.invitation.common.constant.MessageIdEnum;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import javax.crypto.SecretKey;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import com.invitation.common.security.LoginUser;

@Business
public class JwtBusinessImpl implements JwtBusiness {

    static final String ISSUER = "invitation";

    private final JwtEncoder jwtEncoder;
    private final long expiresInSeconds;

    private final JwtDecoder refreshDecoder;
    private final long refreshDays;

    public JwtBusinessImpl(JwtEncoder jwtEncoder, SecretKey key,
            @Value("${app.jwt.refresh-expires-in-days}") long refreshDays,
            @Value("${app.jwt.expires-in-seconds}") long expiresInSeconds) {
        this.refreshDecoder = JwtConfig.decoder(key, "refresh");
        this.refreshDays = refreshDays;
        this.jwtEncoder = jwtEncoder;
        this.expiresInSeconds = expiresInSeconds;
    }

    @Override
    public String generateAccessToken(LoginUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiresInSeconds))
                .subject(String.valueOf(user.getUserId()))
                .claim("type", "access")
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Override
    public long getExpiresInSeconds() {
        return expiresInSeconds;
    }

    @Override
    public long getRefreshExpiresInSeconds() {
        return java.time.Duration.ofDays(refreshDays).toSeconds();
    }

    @Override
    public String generateRefreshToken(Long id, long version) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(ISSUER).subject(id.toString())
                .issuedAt(now).expiresAt(now.plus(refreshDays, java.time.temporal.ChronoUnit.DAYS))
                .claim("type", "refresh").claim("ver", version).id(java.util.UUID.randomUUID().toString()).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    @Override
    public RefreshIdentity parseRefreshToken(String token) throws LogicException {
        if (token == null || token.isBlank()) {
            throw new LogicException(MessageIdEnum.ERROR_INVALID_REFRESH_TOKEN);
        }
        try {
            var jwt = refreshDecoder.decode(token);
            if (!(jwt.getClaim("ver") instanceof Number version)) {
                throw new JwtException("Missing version");
            }
            return new RefreshIdentity(Long.valueOf(jwt.getSubject()), version.longValue());
        } catch (JwtException | NumberFormatException ex) {
            throw new LogicException(MessageIdEnum.ERROR_INVALID_REFRESH_TOKEN, ex);
        }
    }
}
