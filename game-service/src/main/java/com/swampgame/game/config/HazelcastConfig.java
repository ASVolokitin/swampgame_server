package com.swampgame.game.config;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastInstance;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class HazelcastConfig {
    
    @Bean
    @Profile("dev")
    public HazelcastInstance hazelcastInstance() {
        ClientConfig config = new ClientConfig();
        config.setClusterName("dev-cluster");
        config.getNetworkConfig()
              .addAddress("localhost:5701")
              .setConnectionTimeout(5000);
        
        return HazelcastClient.newHazelcastClient(config);
    }
    
    @Bean
    @Profile("prod")
    public HazelcastInstance hazelcastInstanceProd() {
        ClientConfig config = new ClientConfig();
        config.getNetworkConfig()
              .addAddress("hazelcast-service:5701");
        return HazelcastClient.newHazelcastClient(config);
    }
}