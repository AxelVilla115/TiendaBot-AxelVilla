package com.tienda.principal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.net.URI;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/** Cliente HTTP del servicio auxiliar. Si falla, regresa Optional.empty() (nunca truena). */
@Component
public class DescuentoClient {
    private static final Logger log = LoggerFactory.getLogger(DescuentoClient.class);

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Descuento(BigDecimal porcentaje, BigDecimal precioFinal) {}

    private final String baseUrl;
    private final RestTemplate rest;

    public DescuentoClient(@Value("${descuentos.url}") String baseUrl) {
        this.baseUrl = baseUrl;
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(2000);
        f.setReadTimeout(3000);
        this.rest = new RestTemplate(f);
    }

    public Optional<Descuento> consultar(BigDecimal precio, String categoria) {
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .path("/descuento")
                    .queryParam("precio", precio.toPlainString())
                    .queryParam("categoria", categoria)
                    .build().encode().toUri();
            return Optional.ofNullable(rest.getForObject(uri, Descuento.class));
        } catch (Exception e) {
            log.warn("Servicio de descuentos no disponible: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
