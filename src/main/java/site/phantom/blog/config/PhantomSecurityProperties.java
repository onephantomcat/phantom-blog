package site.phantom.blog.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "phantom.security")
public class PhantomSecurityProperties {
  private String jwtSecret;
  private String corsOrigins;
  private String adminUsername;
  private String adminPassword;
  public String getJwtSecret() { return jwtSecret; }
  public void setJwtSecret(String value) { jwtSecret = value; }
  public String getCorsOrigins() { return corsOrigins; }
  public void setCorsOrigins(String value) { corsOrigins = value; }
  public String getAdminUsername() { return adminUsername; }
  public void setAdminUsername(String value) { adminUsername = value; }
  public String getAdminPassword() { return adminPassword; }
  public void setAdminPassword(String value) { adminPassword = value; }
}
