package site.phantom.blog.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import site.phantom.blog.common.ApiResponse;
import site.phantom.blog.config.PhantomSecurityProperties;

@RestController @RequestMapping("/api/v1/admin/auth")
public class AuthController {
  private final AuthenticationManager auth; private final JwtService jwt; private final AdminUserRepository users;
  public AuthController(AuthenticationManager auth, JwtService jwt, AdminUserRepository users) { this.auth = auth; this.jwt = jwt; this.users = users; }
  @PostMapping("/login") ApiResponse<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
    auth.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
    var user = users.findByUsername(request.username()).orElseThrow(); user.markLoggedIn(); users.save(user);
    return ApiResponse.ok(Map.of("accessToken", jwt.create(user.getUsername()), "tokenType", "Bearer"));
  }
  public record LoginRequest(@NotBlank String username, @NotBlank String password) { }
  @Bean CommandLineRunner bootstrapAdmin(AdminUserRepository repository, PasswordEncoder encoder, PhantomSecurityProperties properties) {
    return args -> { if (!properties.getAdminUsername().isBlank() && !properties.getAdminPassword().isBlank() && repository.findByUsername(properties.getAdminUsername()).isEmpty()) {
      var user = new AdminUser(); user.setUsername(properties.getAdminUsername()); user.setPasswordHash(encoder.encode(properties.getAdminPassword())); repository.save(user);
    }};
  }
}
