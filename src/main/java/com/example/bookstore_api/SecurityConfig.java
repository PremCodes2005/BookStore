package com.example.bookstore_api;

import com.example.bookstore_api.auth.JwtAuthenticationFilter;
import com.example.bookstore_api.user.Permission;
import com.example.bookstore_api.user.UserEntity;
import com.example.bookstore_api.user.UserRepository;
import java.util.EnumSet;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/books/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/authors/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/books/clearance/evaluate").hasAuthority("BOOK_UPDATE")
                .requestMatchers(HttpMethod.POST, "/api/books/**").hasAuthority("BOOK_CREATE")
                .requestMatchers(HttpMethod.PUT, "/api/books/**").hasAuthority("BOOK_UPDATE")
                .requestMatchers(HttpMethod.DELETE, "/api/books/**").hasAuthority("BOOK_DELETE")
                .requestMatchers(HttpMethod.POST, "/api/sell-requests/*/approve").hasAuthority("SELL_APPROVE")
                .requestMatchers(HttpMethod.POST, "/api/sell-requests/*/reject").hasAuthority("SELL_APPROVE")
                .requestMatchers(HttpMethod.GET, "/api/sales/dashboard").hasAuthority("SALES_DASHBOARD_READ")
                .requestMatchers(HttpMethod.GET, "/api/reports/**").hasAuthority("REPORT_EXPORT")
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setExposedHeaders(List.of("Content-Disposition"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    CommandLineRunner seedAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            UserEntity admin = userRepository.findByUsername("admin").orElse(null);
            if (admin == null) {
                admin = new UserEntity(
                    "admin",
                    passwordEncoder.encode("secret123"),
                    "ADMIN"
                );
                admin.setPermissions(EnumSet.allOf(Permission.class));
                userRepository.save(admin);
            } else if (admin.getPermissions().size() < Permission.values().length) {
                admin.setPermissions(EnumSet.allOf(Permission.class));
                userRepository.save(admin);
            }
        };
    }
}