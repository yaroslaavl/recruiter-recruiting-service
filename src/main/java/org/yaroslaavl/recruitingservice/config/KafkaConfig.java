package org.yaroslaavl.recruitingservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${kafka.topics.notification}")
    private String notificationTopic;

    @Value("${kafka.topics.communication}")
    private String communicationTopic;

    @Value("${kafka.partitions}")
    private Integer numberOfPartitions;

    @Value("${kafka.replicas}")
    private Integer numberOfReplicas;

    @Bean
    NewTopic createNotificationTopic() {
        return TopicBuilder.name(notificationTopic)
                .replicas(numberOfReplicas)
                .partitions(numberOfPartitions)
                .configs(Map.of("min.insync.replicas", String.valueOf(1)))
                .build();
    }

    @Bean
    NewTopic createCommunicationTopic() {
        return TopicBuilder.name(communicationTopic)
                .replicas(numberOfReplicas)
                .partitions(numberOfPartitions)
                .configs(Map.of("min.insync.replicas", String.valueOf(1)))
                .build();
    }
}
