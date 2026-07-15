package site.phantom.blog.view;

import jakarta.servlet.http.HttpSession;
import java.util.Arrays;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import site.phantom.blog.auth.AdminUserRepository;
import site.phantom.blog.post.PostDtos;
import site.phantom.blog.post.PostService;
import site.phantom.blog.post.PostStatus;

@Controller
public class AdminSiteController {
  private static final String ADMIN_SESSION = "phantomAdmin";
  private final AuthenticationManager authentication;
  private final AdminUserRepository users;
  private final PostService posts;

  public AdminSiteController(AuthenticationManager authentication, AdminUserRepository users, PostService posts) {
    this.authentication = authentication; this.users = users; this.posts = posts;
  }

  @GetMapping("/admin")
  String adminHome(HttpSession session) { return signedIn(session) ? "redirect:/admin/posts" : "redirect:/admin/login"; }

  @GetMapping("/admin/login")
  String login(HttpSession session) { return signedIn(session) ? "redirect:/admin/posts" : "admin/login"; }

  @PostMapping("/admin/login")
  String loginAction(@RequestParam String username, @RequestParam String password, HttpSession session, RedirectAttributes redirect) {
    try {
      authentication.authenticate(new UsernamePasswordAuthenticationToken(username, password));
      users.findByUsername(username).ifPresent(user -> { user.markLoggedIn(); users.save(user); });
      session.setAttribute(ADMIN_SESSION, username); return "redirect:/admin/posts";
    } catch (AuthenticationException error) { redirect.addFlashAttribute("error", "账号或密码不正确。"); return "redirect:/admin/login"; }
  }

  @GetMapping("/admin/logout")
  String logout(HttpSession session) { session.invalidate(); return "redirect:/admin/login"; }

  @GetMapping("/admin/posts")
  String postList(HttpSession session, Model model) {
    if (!signedIn(session)) return "redirect:/admin/login";
    model.addAttribute("username", session.getAttribute(ADMIN_SESSION)); model.addAttribute("posts", posts.adminList(1, 100).items()); return "admin/posts";
  }

  @GetMapping("/admin/posts/new")
  String newPost(HttpSession session, Model model) {
    if (!signedIn(session)) return "redirect:/admin/login";
    model.addAttribute("username", session.getAttribute(ADMIN_SESSION)); return "admin/post-form";
  }

  @PostMapping("/admin/posts")
  String createPost(HttpSession session, @RequestParam String slug, @RequestParam String title, @RequestParam(defaultValue = "") String summary,
                    @RequestParam String contentMd, @RequestParam(defaultValue = "") String category, @RequestParam(defaultValue = "") String tags,
                    @RequestParam(defaultValue = "PUBLISHED") String status, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try {
      var tagList = Arrays.stream(tags.split("[,，]")).map(String::trim).filter(value -> !value.isEmpty()).toList();
      posts.create(new PostDtos.PostRequest(slug, title, summary, contentMd, null, category, tagList, PostStatus.valueOf(status)));
      redirect.addFlashAttribute("notice", "文章已保存。"); return "redirect:/admin/posts";
    } catch (RuntimeException error) { redirect.addFlashAttribute("error", "保存失败：请检查标题、slug 和正文是否填写完整。 "); return "redirect:/admin/posts/new"; }
  }

  private boolean signedIn(HttpSession session) { return session.getAttribute(ADMIN_SESSION) instanceof String; }
}
