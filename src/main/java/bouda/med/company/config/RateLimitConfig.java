package bouda.med.company.config;

import com.hazelcast.core.HazelcastInstance;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.Refill;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.grid.hazelcast.HazelcastProxyManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.function.Supplier;

@Configuration
public class RateLimitConfig {

    private static final int MAX_ATTEMPTS = 1000;
    private static final Duration DURATION = Duration.ofMinutes(5);

    @Bean
    public ProxyManager<String> proxyManager(HazelcastInstance hazelcastInstance) {
        return new HazelcastProxyManager<>(hazelcastInstance.getMap("buckets"));
    }

    @Bean
    public Supplier<BucketConfiguration> bucketConfigSupplier() {
        return () -> BucketConfiguration.builder()
                .addLimit(Bandwidth.classic(MAX_ATTEMPTS, 
                         Refill.intervally(MAX_ATTEMPTS, DURATION)))
                .build();
    }
}