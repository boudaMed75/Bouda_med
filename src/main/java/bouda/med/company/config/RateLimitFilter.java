package bouda.med.company.config;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.hazelcast.client.impl.spi.ProxyManager;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final io.github.bucket4j.distributed.proxy.ProxyManager<String> proxyManager;
    private final Supplier<BucketConfiguration> bucketConfigSupplier;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                  HttpServletResponse response,
                                  FilterChain filterChain)
            throws ServletException, IOException {

        if (request.getRequestURI().startsWith("/api/v1/auth/")) {
            String ipAddress = getClientIP(request);
            Bucket bucket = proxyManager.builder().build(ipAddress, bucketConfigSupplier);
            ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

            if (!probe.isConsumed()) {
                response.setContentType("application/json");
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.getWriter().write(String.format(
                    "{\"error\": \"Rate limit exceeded\", \"retry_after_seconds\": %d}",
                    TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill())));
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
