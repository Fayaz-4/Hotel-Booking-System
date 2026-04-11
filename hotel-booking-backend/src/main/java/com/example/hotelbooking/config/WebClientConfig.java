package com.example.hotelbooking.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ClientHttpConnector;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.channel.ChannelOption;
import reactor.netty.http.client.HttpClient;


@Configuration
public class WebClientConfig {

    @Bean
    @SuppressWarnings("null")
    public WebClient aiWebClient(WebClient.Builder builder, AiProperties aiProperties) {

        int connectTimeout = aiProperties.getTimeoutMs() != null && aiProperties.getTimeoutMs() > 0
                ? aiProperties.getTimeoutMs()
                : 5000;

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeout)
                .responseTimeout(Duration.ofMillis(connectTimeout * 4L));

        ClientHttpConnector connector = new ReactorClientHttpConnector(httpClient);

        return builder
                .clientConnector(connector)
                .build();
    }
}
