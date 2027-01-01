package com.iit.stages.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import jakarta.servlet.DispatcherType;

/** Règles d'accès : qui peut ouvrir quelle adresse. */
@Configuration
public class SecurityConfig {

    // Les règles sont lues de haut en bas : la première qui correspond est appliquée
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(rules -> rules
                // Pages d'erreur, page de connexion et fichiers du design : ouverts à tous
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/login", "/error", "/css/**", "/js/**", "/images/**").permitAll()
                // Front JavaScript : pages sans données. Les données viennent de l'API, qui est protégée
                .requestMatchers("/csr/**").permitAll()

                // Pages (SSR)
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/teacher/**").hasRole("TEACHER")
                .requestMatchers("/student/**").hasRole("STUDENT")

                // API (CSR)
                .requestMatchers("/api/companies/**", "/api/internships/statistics").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/internships/*/progress").hasRole("STUDENT")
                .requestMatchers(HttpMethod.POST, "/api/internships/*/observations").hasRole("TEACHER")
                .requestMatchers(HttpMethod.DELETE, "/api/observations/*").hasRole("TEACHER")
                .requestMatchers(HttpMethod.POST, "/api/internships/*/deliverables").hasRole("STUDENT")
                .requestMatchers(HttpMethod.DELETE, "/api/deliverables/*").hasRole("STUDENT")

                // Tout le reste : il faut être connecté
                .anyRequest().authenticated());

        // Après la connexion, "/" redirige vers l'espace correspondant au rôle
        http.formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/", true));
        http.logout(logout -> logout.logoutSuccessUrl("/login?logout"));

        // Sans connexion, l'API répond 401 au lieu d'envoyer la page de connexion
        http.exceptionHandling(errors -> errors.defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                request -> request.getRequestURI().startsWith("/api/")));

        return http.build();
    }

    // BCrypt transforme les mots de passe : on ne les enregistre jamais en clair
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
