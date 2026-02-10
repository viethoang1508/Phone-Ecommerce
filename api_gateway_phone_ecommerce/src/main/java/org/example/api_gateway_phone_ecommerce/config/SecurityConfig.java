package org.example.api_gateway_phone_ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        http
                .csrf(csrf -> csrf.disable())

                .authorizeExchange(exchanges -> exchanges
//                        .pathMatchers("/v1/products/**").hasAuthority("ROLE_USER")
//                        .pathMatchers("/v2/products/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")
//                        .anyExchange().authenticated()
                        // ==== PUBLIC ====
                                .pathMatchers("/auth/**").permitAll()
                                .pathMatchers(HttpMethod.GET, "/promotion/**").permitAll()
                        // Product public
                                .pathMatchers(HttpMethod.GET, "/products/**").permitAll()
                                .pathMatchers(HttpMethod.GET, "/categories/**").permitAll()
                                .pathMatchers(HttpMethod.POST, "/promotion/search-by-codes/**").permitAll()
                                .pathMatchers(HttpMethod.POST, "/products/search/**").permitAll()
                        // Cho User
                                .pathMatchers("/orders/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")
                                .pathMatchers("/users/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")
                                .pathMatchers("/notifications/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")

                                // admin
                                .pathMatchers(HttpMethod.POST, "/products/**").hasAnyAuthority("ROLE_ADMIN")
                                .pathMatchers(HttpMethod.POST, "/categories/**").hasAnyAuthority("ROLE_ADMIN")
                                .pathMatchers(HttpMethod.PUT, "/products/**").hasAnyAuthority("ROLE_ADMIN")
                                .pathMatchers(HttpMethod.DELETE, "/products/**").hasAnyAuthority("ROLE_ADMIN")
                                .pathMatchers(HttpMethod.POST, "/promotion/**").hasAuthority("ROLE_ADMIN")
                                .pathMatchers(HttpMethod.DELETE, "/promotion/**").hasAuthority("ROLE_ADMIN")
                        // còn lại
                                .anyExchange().permitAll()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthenticationConverter())
                        )
                );
        return http.build();
    }

    public Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {

        return jwt -> {
            List<GrantedAuthority> authorities = extractAuthorities(jwt);
            return Mono.just(new JwtAuthenticationToken(jwt, authorities));
        };
    }

    private List<GrantedAuthority> extractAuthorities(Jwt jwt) {

        Map<String, Object> resourceAccess =
                jwt.getClaim("resource_access");

        if (resourceAccess == null) return List.of();

        Map<String, Object> backendAccess =
                (Map<String, Object>) resourceAccess.get("backend");

        if (backendAccess == null) return List.of();

        List<String> roles =
                (List<String>) backendAccess.get("roles");

        if (roles == null) return List.of();

        return roles.stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }

}
