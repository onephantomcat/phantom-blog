package site.phantom.blog.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;
import site.phantom.blog.config.PhantomSecurityProperties;

@Service
public class JwtService {
  private final SecretKey key;
  public JwtService(PhantomSecurityProperties properties) { key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.getJwtSecret())); }
  public String create(String username) { var now = Instant.now(); return Jwts.builder().subject(username).issuedAt(Date.from(now)).expiration(Date.from(now.plusSeconds(1800))).signWith(key).compact(); }
  public String username(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject(); }
}
