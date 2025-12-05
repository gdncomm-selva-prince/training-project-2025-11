package com.blibli.api_gateway.routes;

import com.blibli.api_gateway.filter.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class ApiGatewayRoutes {

    @Value("${route.member}")
    private String memberService;

    @Value("${route.member.host}")
    private String memberServiceHost;

    @Value("${route.member.path}")
    private String memberServicePath;

    @Value("${route.auth}")
    private String authService;

    @Value("${route.auth.host}")
    private String authServiceHost;

    @Value("${route.auth.path}")
    private String authServicePath;


    @Value("${route.product}")
    private String productService;

    @Value("${route.product.host}")
    private String productServiceHost;

    @Value("${route.product.path}")
    private String productServicePath;

    @Value("${route.cart}")
    private String cartService;

    @Value("${route.cart.host}")
    private String cartServiceHost;

    @Value("${route.cart.path}")
    private String cartServicePath;

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder, JwtAuthFilter jwtAuthFilter) {

        return builder.routes()

                .route(authService, r -> r
                        .path(authServicePath)
                        .filters(f -> f
                                .rewritePath("/auth/(?<segment>.*)", "/auth/${segment}")
                        )
                        .uri(authServiceHost)
                )

                .route(cartService, r -> r
                        .path(cartServicePath)
                        .filters(f -> f
                                .filter(jwtAuthFilter)
                                .rewritePath("/cart/(?<segment>.*)", "/cart/${segment}")
                        )
                        .uri(cartServiceHost)
                )

                .route(productService, r -> r
                        .path(productServicePath)
                        .filters(f -> f
                                .rewritePath("/product/(?<segment>.*)", "/product/${segment}")
                        )
                        .uri(productServiceHost)
                )

                .route(memberService, r -> r
                        .path(memberServicePath)
                        .filters(f -> f
                                .rewritePath("/member/(?<segment>.*)", "/member/${segment}")
                        )
                        .uri(memberServiceHost)
                )

                .build();
    }
}
