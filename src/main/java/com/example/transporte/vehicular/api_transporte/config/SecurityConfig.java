package com.example.transporte.vehicular.api_transporte.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.example.transporte.vehicular.api_transporte.usuarios.auth.security.AuthTokenFilter;
import com.example.transporte.vehicular.api_transporte.usuarios.auth.security.OAuth2SuccessHandler;

import java.util.List;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    // Handler que se ejecuta cuando Google redirige de vuelta a nuestra app
    private final OAuth2SuccessHandler oAuth2SuccessHandler;

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // ── CORS ─────────────────────────────────────────────────────────
                // Referenciamos explícitamente nuestro bean para que las reglas se apliquen
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // ── CSRF desactivado (API stateless con JWT, no cookies de sesión) ──
                .csrf(csrf -> csrf.disable())

                // ── Sesión stateless: cada request debe traer su token ────────────
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // ── Rutas públicas vs protegidas ──────────────────────────────────
                .authorizeHttpRequests(auth -> auth
                        // Login normal y flujo OAuth2 públicos
                        .requestMatchers("/api/auth/**").permitAll()
                        // Rutas de callback y redirect de OAuth2 que maneja Spring internamente
                        .requestMatchers("/oauth2/**", "/login/oauth2/**").permitAll()
                        // Búsquedas públicas (consulta de placas, etc.)
                        .requestMatchers("/api/busquedas/**").permitAll()
                        // Todo lo demás requiere JWT válido
                        .anyRequest().authenticated())

                // ── OAuth2 Login con Google ────────────────────────────────────────
                // Spring Security maneja todo el flujo de redirección a Google.
                // Cuando Google confirma al usuario, llama a nuestro OAuth2SuccessHandler.
                .oauth2Login(oauth2 -> oauth2
                        // Punto de entrada del flujo: /oauth2/authorization/google
                        // El frontend redirige al usuario a esa URL para iniciar el login con Google
                        .authorizationEndpoint(endpoint -> endpoint.baseUri("/oauth2/authorization"))
                        // Google redirige aquí después de autenticar al usuario
                        .redirectionEndpoint(endpoint -> endpoint.baseUri("/login/oauth2/code/*"))
                        // Nuestro handler genera el JWT y redirige al frontend
                        .successHandler(oAuth2SuccessHandler)
                        // Si Google rechaza o hay error, redirigimos con ?error=
                        .failureHandler((request, response, exception) -> {
                            String redirectUri = request.getParameter("redirect_uri");
                            if (redirectUri == null || redirectUri.isBlank()) {
                                redirectUri = allowedOrigins.get(0);
                            }
                            response.sendRedirect(redirectUri + "?error=OAUTH2_ERROR&msg="
                                    + exception.getMessage());
                        }));

        // Nuestro filtro JWT se ejecuta antes del filtro de usuario/contraseña de
        // Spring
        http.addFilterBefore(
                authenticationJwtTokenFilter(),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}