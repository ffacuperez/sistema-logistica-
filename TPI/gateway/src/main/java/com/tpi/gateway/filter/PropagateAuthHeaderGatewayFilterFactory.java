package com.tpi.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

/**
 * Filtro personalizado para propagar el header Authorization a los microservicios
 */
@Component
public class PropagateAuthHeaderGatewayFilterFactory extends AbstractGatewayFilterFactory<Object> {

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            
            // El header Authorization ya viene en el request, 
            // solo necesitamos asegurarnos de que se propague
            // Spring Cloud Gateway lo hace automáticamente
            
            return chain.filter(exchange);
        };
    }
}
