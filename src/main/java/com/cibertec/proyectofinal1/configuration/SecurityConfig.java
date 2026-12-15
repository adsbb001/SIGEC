package com.cibertec.proyectofinal1.configuration;

import com.cibertec.proyectofinal1.security.IJwtService;
import com.cibertec.proyectofinal1.security.JwtAuthenticationFilter;
import com.cibertec.proyectofinal1.security.JwtService;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public IJwtService jwtService(@Value("${jwt.secret}") String secret,
                                  @Value("${jwt.expiration-ms}") long expirationMs) {
        return new JwtService(secret, expirationMs);
    }

    @Bean(name = "jwtAuthenticationFilter")
    public Filter jwtAuthenticationFilter(IJwtService jwtService, UserDetailsService userDetailsService) {
        return new JwtAuthenticationFilter(jwtService, userDetailsService);
    }

    @Bean
    public FilterRegistrationBean<Filter> jwtAuthenticationFilterRegistration(
            @Qualifier("jwtAuthenticationFilter") Filter jwtAuthenticationFilter) {
        FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<>(jwtAuthenticationFilter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Qualifier("jwtAuthenticationFilter") Filter jwtAuthenticationFilter) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .anonymous(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                escribirError(response, request.getRequestURI(),
                                        HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized", "No autenticado"))
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                escribirError(response, request.getRequestURI(),
                                        HttpServletResponse.SC_FORBIDDEN, "Forbidden",
                                        "No tiene permiso para esta operación")))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()

                        // ANULAR: solo ADMIN (antes que las escrituras generales)
                        .requestMatchers(HttpMethod.POST, "/api/pagos/*/anular").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,
                                "/api/cargos/*/anular", "/api/lotes-emision/*/anular").hasRole("ADMIN")

                        // GESTIÓN DE USUARIOS: solo ADMIN
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")

                        // LECTURA: ambos roles
                        .requestMatchers(HttpMethod.GET,
                                "/api/socios", "/api/socios/**",
                                "/api/puestos", "/api/puestos/**",
                                "/api/conceptos-cobro", "/api/conceptos-cobro/**",
                                "/api/cargos", "/api/cargos/**",
                                "/api/lotes-emision", "/api/lotes-emision/**",
                                "/api/pagos", "/api/pagos/**",
                                "/api/reportes", "/api/reportes/**").hasAnyRole("ADMIN", "TESORERO")

                        // ESCRITURAS OPERATIVAS: ambos roles
                        .requestMatchers(HttpMethod.POST,
                                "/api/socios", "/api/puestos", "/api/conceptos-cobro",
                                "/api/cargos", "/api/lotes-emision", "/api/lotes-emision/previsualizar",
                                "/api/pagos").hasAnyRole("ADMIN", "TESORERO")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/socios/**", "/api/puestos/**", "/api/conceptos-cobro/**").hasAnyRole("ADMIN", "TESORERO")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/socios/**", "/api/puestos/**", "/api/conceptos-cobro/**").hasAnyRole("ADMIN", "TESORERO")

                        // Cualquier otra cosa bajo /api: solo ADMIN (red de seguridad)
                        .requestMatchers("/api/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    private static void escribirError(HttpServletResponse response,
                                      String path,
                                      int status,
                                      String error,
                                      String message) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String cuerpo = "{\"status\":" + status
                + ",\"error\":\"" + error
                + "\",\"message\":\"" + message
                + "\",\"path\":\"" + path + "\"}";
        response.getWriter().write(cuerpo);
    }
}