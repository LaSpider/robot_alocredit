package com.get.mobile.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.http.apache.ApacheHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ssm.SsmClient;

import java.time.Duration;

import static java.lang.String.format;
@Configuration
public class AwsConfig {

    @Bean
    @Lazy(false)
    public SsmClient ssmClient() {
        try {
            return SsmClient.builder()
                    .region(Region.of("us-east-1"))
                    .credentialsProvider(DefaultCredentialsProvider.create())
                    .httpClientBuilder(
                            ApacheHttpClient.builder()
                                    .maxConnections(50)
                                    .connectionTimeout(Duration.ofSeconds(2))
                    ).build();

        } catch (Exception ex) {
            //log.error(format(ERROR_GENERAL_MSG, "AwsConfig", "ssmClient", ex.getMessage()), ex);
            throw new RuntimeException(ex.getMessage());
        }
    }
}
