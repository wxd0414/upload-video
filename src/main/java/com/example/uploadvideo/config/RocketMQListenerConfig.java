package com.example.uploadvideo.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RocketMQ 配置类
 * 确保 nameServer 配置被正确加载并创建 RocketMQTemplate Bean
 */
@Slf4j
@Configuration
public class RocketMQListenerConfig {

    @Value("${spring.rocketmq.name-server}")
    private String nameServer;

    @Value("${spring.rocketmq.producer.group}")
    private String producerGroup;

    @PostConstruct
    public void initRocketMQConfig() {
        log.info("========================================");
        log.info("RocketMQ 配置信息:");
        log.info("NameServer: {}", nameServer);
        log.info("Producer Group: {}", producerGroup);
        log.info("========================================");
        
        if (nameServer == null || nameServer.isEmpty()) {
            log.error("❌ RocketMQ nameServer 配置为空!");
            throw new IllegalStateException("RocketMQ nameServer 配置不能为空");
        }
        
        log.info("✅ RocketMQ nameServer 配置加载成功");
    }

    /**
     * 显式创建 RocketMQTemplate Bean
     * 确保在自动配置失败时仍能创建 Bean
     */
    @Bean
    public RocketMQTemplate rocketMQTemplate(RocketMQMessageConverter messageConverter) {
        log.info("创建 RocketMQTemplate Bean...");
        
        DefaultMQProducer producer = new DefaultMQProducer(producerGroup);
        producer.setNamesrvAddr(nameServer);
        
        RocketMQTemplate template = new RocketMQTemplate();
        template.setProducer(producer);
        template.setMessageConverter(messageConverter.getMessageConverter());
        
        // 注意: 不要手动启动 Producer,让 Spring 容器管理生命周期
        // Producer 会在首次使用时自动启动
        
        log.info("✅ RocketMQTemplate Bean 创建成功");
        
        return template;
    }
}
