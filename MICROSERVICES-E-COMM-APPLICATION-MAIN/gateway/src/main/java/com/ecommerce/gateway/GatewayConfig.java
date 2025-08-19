package com.ecommerce.gateway;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

@Configuration
public class GatewayConfig {

    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(1,1,1);
    }

    @Bean
    KeyResolver hostNameKeyResolver() {
        return exchange -> Mono.just(exchange.getRequest().getRemoteAddress().getHostName());
    }


    @Bean
    public RouteLocator routesLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("product", r -> r.path("/api/products/**")
                        .filters(f -> f
                                .requestRateLimiter(config -> config.setRateLimiter(redisRateLimiter()).setKeyResolver(hostNameKeyResolver()))
                                .circuitBreaker(config -> config.setName("gatewayService").setFallbackUri("forward:/fallback/products")))
//                        .filters(f -> f.rewritePath("/products(?<segment>.*)", "/api/products${segment}"))
                        .uri("lb://PRODUCT"))
                .route("order", r -> r.path("/api/orders/**", "/api/cart/**").filters(f -> f.circuitBreaker(config -> config.setName("gatewayService").setFallbackUri("forward:/fallback/orders")))
                        .uri("lb://ORDER"))
                .route("user", r -> r.path("/api/users/**").filters(f -> f.circuitBreaker(config -> config.setName("gatewayService").setFallbackUri("forward:/fallback/users")))
                        .uri("lb://USER"))
                .route("eureka-ui", r -> r.path("/eureka/**")
                        .filters(f -> f.rewritePath("/eureka/(?<segment>.*)", "/${segment}"))
                        .uri("http://localhost:8761"))
                .build();
    }
}
