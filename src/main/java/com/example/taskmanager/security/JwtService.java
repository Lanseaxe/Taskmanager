package com.example.taskmanager.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtService {

	private static final String HMAC_ALGORITHM = "HmacSHA256";

	private final ObjectMapper objectMapper;

	@Value("${application.security.jwt.secret}")
	private String secret;

	@Value("${application.security.jwt.expiration-ms}")
	private long expirationMs;

	public String generateToken(UserDetails userDetails) {
		Instant now = Instant.now();
		Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("sub", userDetails.getUsername());
		payload.put("iat", now.getEpochSecond());
		payload.put("exp", now.plusMillis(expirationMs).getEpochSecond());

		String encodedHeader = encodeJson(header);
		String encodedPayload = encodeJson(payload);
		String unsignedToken = encodedHeader + "." + encodedPayload;
		return unsignedToken + "." + sign(unsignedToken);
	}

	public String extractUsername(String token) {
		return parsePayload(token).get("sub").toString();
	}

	public boolean isTokenValid(String token, UserDetails userDetails) {
		try {
			String[] parts = token.split("\\.");
			if (parts.length != 3) {
				return false;
			}
			String unsignedToken = parts[0] + "." + parts[1];
			boolean signatureValid = MessageDigest.isEqual(
					sign(unsignedToken).getBytes(StandardCharsets.UTF_8),
					parts[2].getBytes(StandardCharsets.UTF_8)
			);
			if (!signatureValid) {
				return false;
			}
			Map<String, Object> payload = parsePayload(token);
			long expiresAt = ((Number) payload.get("exp")).longValue();
			return userDetails.getUsername().equals(payload.get("sub"))
					&& Instant.now().getEpochSecond() < expiresAt;
		} catch (RuntimeException ex) {
			return false;
		}
	}

	private String encodeJson(Map<String, Object> value) {
		try {
			return Base64.getUrlEncoder().withoutPadding()
					.encodeToString(objectMapper.writeValueAsBytes(value));
		} catch (Exception ex) {
			throw new IllegalStateException("Cannot create JWT", ex);
		}
	}

	private Map<String, Object> parsePayload(String token) {
		try {
			String[] parts = token.split("\\.");
			byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
			return objectMapper.readValue(decoded, new TypeReference<>() {
			});
		} catch (Exception ex) {
			throw new IllegalArgumentException("Invalid JWT", ex);
		}
	}

	private String sign(String value) {
		try {
			Mac mac = Mac.getInstance(HMAC_ALGORITHM);
			mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
			return Base64.getUrlEncoder().withoutPadding()
					.encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
		} catch (Exception ex) {
			throw new IllegalStateException("Cannot sign JWT", ex);
		}
	}
}
