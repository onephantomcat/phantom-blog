package site.phantom.blog.view;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import site.phantom.blog.auth.AdminUserRepository;
import site.phantom.blog.catalog.CatalogController;
import site.phantom.blog.catalog.FriendLinkRepository;
import site.phantom.blog.catalog.MusicTrackRepository;
import site.phantom.blog.interaction.GuestbookRepository;
import site.phantom.blog.interaction.MessageStatus;
import site.phantom.blog.post.CategoryRepository;
import site.phantom.blog.post.PostDtos;
import site.phantom.blog.post.PostService;
import site.phantom.blog.post.PostStatus;
import site.phantom.blog.post.TagRepository;

@Controller
public class AdminSiteController {
  private static final String ADMIN_SESSION = "phantomAdmin";
  private final AuthenticationManager authentication;
  private final AdminUserRepository users;
  private final PostService posts;
  private final GuestbookRepository messages;
  private final PostDocumentImporter importer;
  private final CategoryRepository categories;
  private final TagRepository tags;
  private final FriendLinkRepository links;
  private final MusicTrackRepository tracks;

  public AdminSiteController(AuthenticationManager authentication, AdminUserRepository users, PostService posts,
                             GuestbookRepository messages, PostDocumentImporter importer,
                             CategoryRepository categories, TagRepository tags,
                             FriendLinkRepository links, MusicTrackRepository tracks) {
    this.authentication = authentication; this.users = users; this.posts = posts; this.messages = messages;
    this.importer = importer; this.categories = categories; this.tags = tags; this.links = links; this.tracks = tracks;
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
  String postList(HttpSession session, Model model,
                  @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "") String q,
                  @RequestParam(defaultValue = "") String category, @RequestParam(defaultValue = "") String status) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session);
    var result = posts.adminList(page, 10, q, category, status);
    model.addAttribute("posts", result.items());
    model.addAttribute("page", result.page()); model.addAttribute("totalPages", result.totalPages());
    model.addAttribute("total", result.total()); model.addAttribute("q", q); model.addAttribute("filterCategory", category); model.addAttribute("filterStatus", status);
    model.addAttribute("allCategories", categories.findAll(Sort.by(Sort.Direction.ASC, "sortOrder")));
    return "admin/posts";
  }

  @GetMapping("/admin/posts/new")
  String newPost(HttpSession session, Model model) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("allCategories", categories.findAll(Sort.by(Sort.Direction.ASC, "sortOrder"))); return "admin/post-form";
  }

  @GetMapping("/admin/posts/{id}/edit")
  String editPost(HttpSession session, @PathVariable long id, Model model) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session);
    var post = posts.adminDetail(id);
    model.addAttribute("editing", true); model.addAttribute("post", post);
    model.addAttribute("allCategories", categories.findAll(Sort.by(Sort.Direction.ASC, "sortOrder")));
    return "admin/post-form";
  }

  @PostMapping("/admin/posts/{id}")
  String updatePost(HttpSession session, @PathVariable long id, @RequestParam String slug, @RequestParam String title, @RequestParam(defaultValue = "") String summary,
                    @RequestParam String contentMd, @RequestParam(defaultValue = "") String category, @RequestParam(defaultValue = "") String tags,
                    @RequestParam(defaultValue = "PUBLISHED") String status, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try {
      var tagList = Arrays.stream(tags.split("[,，]")).map(String::trim).filter(value -> !value.isEmpty()).toList();
      posts.update(id, new PostDtos.PostRequest(slug, title, summary, contentMd, null, category, tagList, PostStatus.valueOf(status)));
      redirect.addFlashAttribute("notice", "文章已更新。"); return "redirect:/admin/posts";
    } catch (RuntimeException error) { redirect.addFlashAttribute("error", "更新失败：" + error.getMessage()); return "redirect:/admin/posts/" + id + "/edit"; }
  }

  @PostMapping("/admin/posts/{id}/delete")
  String deletePost(HttpSession session, @PathVariable long id, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    posts.delete(id); redirect.addFlashAttribute("notice", "文章已删除。"); return "redirect:/admin/posts";
  }

  @PostMapping("/admin/posts/import")
  String importPost(HttpSession session, @RequestParam("document") MultipartFile document, Model model) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session);
    try {
      var imported = importer.read(document);
      model.addAttribute("importedTitle", imported.title());
      model.addAttribute("importedContent", imported.content());
      model.addAttribute("notice", "已导入 " + imported.extension().toUpperCase() + " 内容，请检查后再保存或发布。");
    } catch (IOException | IllegalArgumentException error) { model.addAttribute("error", error.getMessage()); }
    return "admin/post-form";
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

  @GetMapping("/admin/guestbook")
  String guestbookReview(HttpSession session, Model model) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("messages", messages.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))); return "admin/guestbook";
  }

  @GetMapping("/admin/categories")
  String categoryList(HttpSession session, Model model) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("categories", categories.findAll(Sort.by(Sort.Direction.ASC, "sortOrder"))); return "admin/categories";
  }

  @GetMapping("/admin/tags")
  String tagList(HttpSession session, Model model) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("tags", tags.findAll(Sort.by(Sort.Direction.ASC, "name"))); return "admin/tags";
  }

  @GetMapping("/admin/links-page")
  String linkList(HttpSession session, Model model) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("links", links.findAll(Sort.by(Sort.Direction.ASC, "sortOrder"))); return "admin/links";
  }

  @GetMapping("/admin/music-page")
  String trackList(HttpSession session, Model model) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("tracks", tracks.findAll(Sort.by(Sort.Direction.ASC, "sortOrder"))); return "admin/music";
  }

  @PostMapping("/admin/guestbook/{id}")
  String reviewMessage(HttpSession session, @PathVariable long id, @RequestParam MessageStatus status, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    if (status == MessageStatus.PENDING) { redirect.addFlashAttribute("error", "请选择通过或隐藏操作。"); return "redirect:/admin/guestbook"; }
    var message = messages.findById(id).orElse(null);
    if (message == null) { redirect.addFlashAttribute("error", "留言不存在或已被删除。"); return "redirect:/admin/guestbook"; }
    message.setStatus(status); messages.save(message);
    redirect.addFlashAttribute("notice", status == MessageStatus.APPROVED ? "留言已公开显示。" : "留言已隐藏。");
    return "redirect:/admin/guestbook";
  }

  private void admin(Model model, HttpSession session) { model.addAttribute("username", session.getAttribute(ADMIN_SESSION)); }
  private boolean signedIn(HttpSession session) { return session.getAttribute(ADMIN_SESSION) instanceof String; }
}
