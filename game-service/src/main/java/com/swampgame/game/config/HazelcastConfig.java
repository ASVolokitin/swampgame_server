package com.swampgame.game.config;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastInstance;
import com.swampgame.game.domain.model.Card;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.domain.model.Player;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class HazelcastConfig {

    @Bean
    @Profile("dev")
    public ClientConfig devClientConfig() {
        ClientConfig clientConfig = new ClientConfig();
        clientConfig.setClusterName("hazel_cluster");
        clientConfig.getNetworkConfig()
                .addAddress("localhost" + ":5701")
                .setConnectionTimeout(5000);
        clientConfig.getSerializationConfig()
                .getCompactSerializationConfig()
                .addClass(LobbyCache.class);
        clientConfig.getSerializationConfig()
                .getCompactSerializationConfig()
                .addClass(Player.class);
        clientConfig.getSerializationConfig()
                .getCompactSerializationConfig()
                .addClass(Card.class);
        return clientConfig;
    }

    @Bean
    @Profile("prod")
    public ClientConfig prodClientConfig() {
        ClientConfig clientConfig = new ClientConfig();
        clientConfig.setClusterName("hazel_cluster");
        clientConfig.getNetworkConfig()
                .addAddress("hazelcast-1" + ":5701")
                .setConnectionTimeout(5000);
        clientConfig.getSerializationConfig()
                .getCompactSerializationConfig()
                .addClass(LobbyCache.class);
        clientConfig.getSerializationConfig()
                .getCompactSerializationConfig()
                .addClass(Player.class);
        clientConfig.getSerializationConfig()
                .getCompactSerializationConfig()
                .addClass(Card.class);
        return clientConfig;
    }

    

    @Bean
    @Profile("dev")
    public HazelcastInstance devHazelcastInstance() {
        return HazelcastClient.newHazelcastClient(devClientConfig());
    }

    @Bean
    @Profile("prod")
    public HazelcastInstance prodHazelcastInstance() {
        return HazelcastClient.newHazelcastClient(prodClientConfig());

    }
}