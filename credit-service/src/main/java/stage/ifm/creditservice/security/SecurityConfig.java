package stage.ifm.creditservice.security;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthConverter jwtAuthConverter;

    public SecurityConfig(JwtAuthConverter jwtAuthConverter) {
        this.jwtAuthConverter = jwtAuthConverter;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity httpSecurity
    ) throws Exception {

        return httpSecurity
                .cors(Customizer.withDefaults())

                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**")
                        .disable()
                )

                .sessionManagement(sm ->
                        sm.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(ar -> ar


                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/mcp/**").permitAll()


                        .requestMatchers("/actuator/health/**").permitAll()


                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/credits"
                        ).hasAuthority("CLIENT")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/credits/my-requests/**"
                        ).hasAuthority("CLIENT")


                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/credits"
                        ).hasAuthority("ADVISOR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/credits/*/decision"
                        ).hasAuthority("ADVISOR")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/credits/dashboard"
                        ).hasAuthority("ADVISOR")

                        .anyRequest().authenticated()
                )

                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                )

                .oauth2ResourceServer(o2 -> o2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthConverter
                                )
                        )
                )

                .build();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:4200")
        );

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "Accept"
                )
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}