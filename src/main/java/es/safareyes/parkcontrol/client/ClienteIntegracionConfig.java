package es.safareyes.parkcontrol.client;

import es.safareyes.parkcontrol.security.ApiKeyFilter;
import feign.RequestInterceptor;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class ClienteIntegracionConfig {

    @Bean
    public RequestInterceptor apiKeyInterceptor(
            @Value("${safareyes.cinetown.api-key}") String clave) {
        return plantilla -> plantilla.header(ApiKeyFilter.CABECERA, clave);
    }

    @Bean
    public ErrorDecoder integracionErrorDecoder() {
        return new IntegracionErrorDecoder();
    }
}