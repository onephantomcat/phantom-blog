package site.phantom.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import site.phantom.blog.auth.JwtAuthenticationFilter;
import site.phantom.blog.auth.AdminUserRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
  @Bean UserDetailsService userDetailsService(AdminUserRepository repository) { return username -> repository.findByUsername(username)
    .map(user -> User.withUsername(user.getUsername()).password(user.getPasswordHash()).roles(user.getRole()).disabled(!user.isEnabled()).build())
    .orElseThrow(() -> new UsernameNotFoundException("账号或密码错误")); }
  @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
  @Bean DaoAuthenticationProvider authenticationProvider(UserDetailsService users, PasswordEncoder encoder) {
    var provider = new DaoAuthenticationProvider(); provider.setUserDetailsService(users); provider.setPasswordEncoder(encoder); return provider;
  }
  @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception { return configuration.getAuthenticationManager(); }
  @Bean SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter, DaoAuthenticationProvider provider) throws Exception {
    return http.csrf(csrf -> csrf.disable()).cors(cors -> {}).sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
      .authenticationProvider(provider).authorizeHttpRequests(auth -> auth
        .requestMatchers("/api/v1/admin/auth/**", "/api/v1/posts/**", "/api/v1/guestbook/**", "/api/v1/links", "/api/v1/music", "/actuator/health").permitAll()
        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN").anyRequest().permitAll())
      .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class).build();
  }
  @Bean CorsConfigurationSource corsConfigurationSource(PhantomSecurityProperties properties) {
    var config = new CorsConfiguration();
    config.setAllowedOrigins(java.util.Arrays.stream(properties.getCorsOrigins().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList());
    config.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(java.util.List.of("Authorization", "Content-Type")); config.setAllowCredentials(true);
    var source = new UrlBasedCorsConfigurationSource(); source.registerCorsConfiguration("/**", config); return source;
  }
}
