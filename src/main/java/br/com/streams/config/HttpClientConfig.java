package br.com.streams.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfig {

    @Bean
    public RestClient restClient(){
        return RestClient
                .builder()
                .baseUrl("https://obrasaovivo.sinfra.mt.gov.br/streams")
                .build();
    }
}


















