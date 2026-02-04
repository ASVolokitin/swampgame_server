package com.swampgame.game.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastInstance;
import com.swampgame.game.domain.model.Card;
import com.swampgame.game.domain.model.LobbyCache;
import com.swampgame.game.domain.model.Player;

@Configuration
public class HazelcastConfig {

    @Value("${hazelcast.cluster-name}")
    private String clusterName;

    @Value("${hazelcast.host}")
    private String host;

    @Value("${hazelcast.port}")
    private int port;

    @Value("${hazelcast.connection-timeout}")
    private int connectionTimeout;

    @Bean
    public ClientConfig hazelcastClientConfig() {
        ClientConfig clientConfig = new ClientConfig();
        clientConfig.setClusterName(clusterName);
        clientConfig.getNetworkConfig()
                .addAddress(host + ":" + port)
                .setConnectionTimeout(connectionTimeout);

        clientConfig.getSerializationConfig()
                .getCompactSerializationConfig()
                .addClass(LobbyCache.class)
                .addClass(Player.class)
                .addClass(Card.class);

        return clientConfig;
    }

    @Bean
    public HazelcastInstance hazelcastInstance(ClientConfig clientConfig) {
        return HazelcastClient.newHazelcastClient(clientConfig);
    }
}
