package bouda.med.company.config;



import com.hazelcast.config.Config;
import com.hazelcast.config.MapConfig;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HazelcastConfig {

    @Bean
    public HazelcastInstance hazelcastInstance() {
        Config config = new Config();
        config.setInstanceName("habit-tracker-cache");
        
        // Configuration spécifique pour Bucket4j
        MapConfig mapConfig = new MapConfig()
            .setName("buckets")
            .setTimeToLiveSeconds(3600); // 1h d'expiration
        
        config.addMapConfig(mapConfig);
        
        // Configuration réseau (important pour éviter les warnings)
        config.getNetworkConfig()
            .getJoin()
            .getMulticastConfig()
            .setEnabled(false);
        
        return Hazelcast.newHazelcastInstance(config);
    }
}