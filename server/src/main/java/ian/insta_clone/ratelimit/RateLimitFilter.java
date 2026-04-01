package ian.insta_clone.ratelimit;

import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

  private final ConcurrentHashMap<String, Bucket> authBuckets = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<String, Bucket> writeBuckets = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<String, Bucket> readBuckets = new ConcurrentHashMap<>();

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String method = request.getMethod();
    String path = request.getRequestURI();

    Bucket bucket = resolveBucket(method, path, request);

    if (bucket != null && !bucket.tryConsume(1)) {
      response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
      response.setContentType(MediaType.APPLICATION_JSON_VALUE);
      response
          .getWriter()
          .write(
              "{\"status\":429,\"message\":\"Rate limit exceeded. Try again later.\",\"timestamp\":\""
                  + Instant.now()
                  + "\"}");
      return;
    }

    filterChain.doFilter(request, response);
  }

  private Bucket resolveBucket(String method, String path, HttpServletRequest request) {
    if ("POST".equals(method) && path.startsWith("/api/v1/auth/")) {
      String key = "auth:" + resolveIp(request);
      return authBuckets.computeIfAbsent(key, k -> createBucket(5, Duration.ofMinutes(15)));
    }

    if (("POST".equals(method) || "DELETE".equals(method)) && path.startsWith("/api/v1/")) {
      String key = "write:" + resolveUserIdOrIp(request);
      return writeBuckets.computeIfAbsent(key, k -> createBucket(30, Duration.ofMinutes(1)));
    }

    if ("GET".equals(method) && path.startsWith("/api/v1/")) {
      String key = "read:" + resolveIp(request);
      return readBuckets.computeIfAbsent(key, k -> createBucket(60, Duration.ofMinutes(1)));
    }

    return null;
  }

  private Bucket createBucket(int tokens, Duration period) {
    return Bucket.builder()
        .addLimit(limit -> limit.capacity(tokens).refillGreedy(tokens, period))
        .build();
  }

  private String resolveIp(HttpServletRequest request) {
    String xff = request.getHeader("X-Forwarded-For");
    if (xff != null && !xff.isBlank()) {
      return xff.split(",")[0].trim();
    }
    return request.getRemoteAddr();
  }

  private String resolveUserIdOrIp(HttpServletRequest request) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.getPrincipal() instanceof ian.insta_clone.security.UserPrincipal p) {
      return String.valueOf(p.getId());
    }
    return resolveIp(request);
  }
}
