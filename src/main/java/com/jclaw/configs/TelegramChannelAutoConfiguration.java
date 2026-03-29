package com.jclaw.configs;

import com.jclaw.agent.Agent;
import com.jclaw.channel.ChannelRegistry;
import com.jclaw.channel.TelegramChannel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramChannelAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "agent.channels.telegram", name = {"token", "username"})
    public TelegramChannel telegramChannel(@Value("${agent.channels.telegram.token:null}") String botToken,
                                           @Value("${agent.channels.telegram.username:null}") String allowedUsername,
                                           Agent agent,
                                           ChannelRegistry channelRegistry) {
        return new TelegramChannel(botToken, allowedUsername, agent, channelRegistry);
    }
}
