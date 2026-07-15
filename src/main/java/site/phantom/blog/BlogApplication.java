package site.phantom.blog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import site.phantom.blog.config.PhantomSecurityProperties;

@SpringBootApplication
@EnableConfigurationProperties(PhantomSecurityProperties.class)
public class BlogApplication {
  public static void main(String[] args) {
    SpringApplication.run(BlogApplication.class, args);
  }
}
