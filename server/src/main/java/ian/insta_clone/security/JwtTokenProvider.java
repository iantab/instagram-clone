package ian.insta_clone.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

  private final SecretKey key;
  private final long expirationMs;

  public JwtTokenProvider(
      @Value("${jwt.secret}") String secret, @Value("${jwt.expiration-ms}") long expirationMs) {
    this.key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    this.expirationMs = expirationMs;
  }

  public String generateToken(Long userId, String username) {
    try {
      Instant now = Instant.now();
      JWTClaimsSet claims =
          new JWTClaimsSet.Builder()
              .subject(userId.toString())
              .claim("username", username)
              .issueTime(Date.from(now))
              .expirationTime(Date.from(now.plusMillis(expirationMs)))
              .build();
      SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
      signedJWT.sign(new MACSigner(key));
      return signedJWT.serialize();
    } catch (JOSEException e) {
      throw new RuntimeException("Failed to generate JWT", e);
    }
  }

  public Long getUserIdFromToken(String token) {
    return Long.parseLong(parseToken(token).getSubject());
  }

  public boolean validateToken(String token) {
    try {
      JWTClaimsSet claims = parseToken(token);
      return claims.getExpirationTime().after(new Date());
    } catch (Exception e) {
      return false;
    }
  }

  private JWTClaimsSet parseToken(String token) {
    try {
      SignedJWT signedJWT = SignedJWT.parse(token);
      signedJWT.verify(new MACVerifier(key));
      return signedJWT.getJWTClaimsSet();
    } catch (Exception e) {
      throw new RuntimeException("Invalid JWT", e);
    }
  }
}
