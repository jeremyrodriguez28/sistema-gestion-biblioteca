package com.biblioteca.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.Customizer;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/images/**")
                        .permitAll()

                        .requestMatchers("/api/**")
                        .hasAnyRole("ADMINISTRADOR", "BIBLIOTECARIO")

                        .requestMatchers("/cuentas/**")
                        .hasRole("ADMINISTRADOR")

                        .requestMatchers(
                                "/libros/**",
                                "/usuarios/**",
                                "/prestamos/**",
                                "/devoluciones/**",
                                "/historial/**")
                        .hasAnyRole(
                                "ADMINISTRADOR",
                                "BIBLIOTECARIO")

                        .anyRequest()
                        .authenticated()
                )

                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**")
                 )

                .httpBasic(Customizer.withDefaults())

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }
}