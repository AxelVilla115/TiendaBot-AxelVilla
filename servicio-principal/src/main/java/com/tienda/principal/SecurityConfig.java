package com.tienda.principal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/**").permitAll()   // catalogo publico
                .anyRequest().authenticated())                         // escrituras con Basic Auth
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    // Un solo usuario, desde variables de entorno (sin roles, sin tabla, sin JWT)
    @Bean
    UserDetailsService users(@Value("${auth.user}") String user, @Value("${auth.password}") String password) {
        return new InMemoryUserDetailsManager(
                User.withUsername(user).password("{noop}" + password).roles("ADMIN").build());
    }
}
