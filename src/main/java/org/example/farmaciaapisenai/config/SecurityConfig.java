package org.example.farmaciaapisenai.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService users(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
            User.withUsername("farmaceutico").password(encoder.encode("Farma@123"))
                .authorities(
                    "SCOPE_medicamentos:read", "SCOPE_medicamentos:write",
                    "SCOPE_clientes:read", "SCOPE_clientes:write",
                    "SCOPE_vendas:read", "SCOPE_vendas:write"
                ).build(),
            User.withUsername("atendente").password(encoder.encode("Atend@123"))
                .authorities(
                    "SCOPE_medicamentos:read",
                    "SCOPE_clientes:read", "SCOPE_clientes:write",
                    "SCOPE_vendas:read", "SCOPE_vendas:write"
                ).build()
        );
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService users, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    @Bean
    SecretKey jwtKey(@Value("${app.jwt.secret}") String secret) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("app.jwt.secret precisa de ao menos 32 bytes");
        }
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtKey) {
        return NimbusJwtDecoder.withSecretKey(jwtKey).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.disable()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/medicamentos/**").hasAuthority("SCOPE_medicamentos:read")
                .requestMatchers(HttpMethod.POST, "/api/medicamentos/**").hasAuthority("SCOPE_medicamentos:write")
                .requestMatchers(HttpMethod.PUT, "/api/medicamentos/**").hasAuthority("SCOPE_medicamentos:write")
                .requestMatchers(HttpMethod.DELETE, "/api/medicamentos/**").hasAuthority("SCOPE_medicamentos:write")
                .requestMatchers(HttpMethod.GET, "/api/clientes/**").hasAuthority("SCOPE_clientes:read")
                .requestMatchers(HttpMethod.POST, "/api/clientes/**").hasAuthority("SCOPE_clientes:write")
                .requestMatchers(HttpMethod.PUT, "/api/clientes/**").hasAuthority("SCOPE_clientes:write")
                .requestMatchers(HttpMethod.DELETE, "/api/clientes/**").hasAuthority("SCOPE_clientes:write")
                .requestMatchers(HttpMethod.GET, "/api/vendas/**").hasAuthority("SCOPE_vendas:read")
                .requestMatchers(HttpMethod.POST, "/api/vendas/**").hasAuthority("SCOPE_vendas:write")
                .anyRequest().denyAll()
            )
            .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))
            .build();
    }
}
