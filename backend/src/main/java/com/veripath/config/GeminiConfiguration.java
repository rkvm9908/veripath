package com.veripath.config;

import com.veripath.provider.gemini.GeminiClient;
import com.veripath.provider.gemini.GeminiRestClient;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(GeminiProperties.class)
public class GeminiConfiguration {

    private static final String GEMINI_BASE_URL =
            "https://generativelanguage.googleapis.com";

    @Bean
    public RestClient geminiRestClient(GeminiProperties properties) {

        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(properties.getConnectTimeout());
        requestFactory.setReadTimeout(properties.getReadTimeout());

        return RestClient.builder()
                .baseUrl(GEMINI_BASE_URL)
                .requestFactory(requestFactory)
                .build();
    }

    @Bean
    public GeminiClient geminiClient(
            RestClient geminiRestClient,
            GeminiProperties properties
    ) {
        return new GeminiRestClient(geminiRestClient, properties);
    }
}