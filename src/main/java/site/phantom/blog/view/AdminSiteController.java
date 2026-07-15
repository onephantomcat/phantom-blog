package site.phantom.blog.view;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.time.LocalDate;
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
import site.phantom.blog.catalog.PhotoWallItem;
import site.phantom.blog.catalog.PhotoWallRepository;
import site.phantom.blog.interaction.GuestbookRepository;
import site.phantom.blog.interaction.MessageStatus;
import site.phantom.blog.post.CategoryRepository;
import site.phantom.blog.post.PostDtos;
import site.phantom.blog.post.PostService;
import site.phantom.blog.post.PostRepository;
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
  private final PhotoWallRepository photos;
  private final PostRepository postRepository;

  public AdminSiteController(AuthenticationManager authentication, AdminUserRepository users, PostService posts,
                             GuestbookRepository messages, PostDocumentImporter importer,
                             CategoryRepository categories, TagRepository tags,
                             FriendLinkRepository links, MusicTrackRepository tracks,
                             PhotoWallRepository photos, PostRepository postRepository) {
    this.authentication = authentication; this.users = users; this.posts = posts; this.messages = messages;
    this.importer = importer; this.categories = categories; this.tags = tags; this.links = links; this.tracks = tracks;
    this.photos = photos; this.postRepository = postRepository;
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
  String categoryList(HttpSession session, Model model, @RequestParam(required = false) Long edit) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("categories", categories.findAll(Sort.by(Sort.Direction.ASC, "sortOrder")));
    if (edit != null) model.addAttribute("editing", categories.findById(edit).orElse(null));
    return "admin/categories";
  }

  @GetMapping("/admin/tags")
  String tagList(HttpSession session, Model model, @RequestParam(required = false) Long edit) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("tags", tags.findAll(Sort.by(Sort.Direction.ASC, "name")));
    if (edit != null) model.addAttribute("editing", tags.findById(edit).orElse(null));
    return "admin/tags";
  }

  @GetMapping("/admin/links-page")
  String linkList(HttpSession session, Model model, @RequestParam(required = false) Long edit) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("links", links.findAll(Sort.by(Sort.Direction.ASC, "sortOrder")));
    if (edit != null) model.addAttribute("editing", links.findById(edit).orElse(null));
    return "admin/links";
  }

  @GetMapping("/admin/photos")
  String photoList(HttpSession session, Model model, @RequestParam(required = false) Long edit) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("photos", photos.findAll(Sort.by(Sort.Direction.ASC, "sortOrder")));
    if (edit != null) model.addAttribute("editing", photos.findById(edit).orElse(null));
    return "admin/photos";
  }

  @GetMapping("/admin/music-page")
  String trackList(HttpSession session, Model model, @RequestParam(required = false) Long edit) {
    if (!signedIn(session)) return "redirect:/admin/login";
    admin(model, session); model.addAttribute("tracks", tracks.findAll(Sort.by(Sort.Direction.ASC, "sortOrder")));
    if (edit != null) model.addAttribute("editing", tracks.findById(edit).orElse(null));
    return "admin/music";
  }

  @PostMapping("/admin/categories")
  String createCategory(HttpSession session, @RequestParam String name, @RequestParam String slug,
                        @RequestParam(defaultValue = "0") int sortOrder, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try {
      validateSlug(slug);
      if (categories.findBySlug(slug.trim()).isPresent()) throw new IllegalArgumentException("该 Slug 已被其他分类使用。");
      var category = new site.phantom.blog.post.Category();
      category.setName(required(name, "分类名称")); category.setSlug(slug.trim()); category.setSortOrder(Math.max(0, sortOrder)); categories.save(category);
      redirect.addFlashAttribute("notice", "分类已创建。");
    } catch (IllegalArgumentException error) { redirect.addFlashAttribute("error", error.getMessage()); }
    return "redirect:/admin/categories";
  }

  @PostMapping("/admin/categories/{id}")
  String updateCategory(HttpSession session, @PathVariable long id, @RequestParam String name, @RequestParam String slug,
                        @RequestParam(defaultValue = "0") int sortOrder, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try {
      validateSlug(slug); var category = categories.findById(id).orElseThrow(() -> new IllegalArgumentException("分类不存在。"));
      var sameSlug = categories.findBySlug(slug.trim());
      if (sameSlug.isPresent() && !sameSlug.get().getId().equals(id)) throw new IllegalArgumentException("该 Slug 已被其他分类使用。");
      category.setName(required(name, "分类名称")); category.setSlug(slug.trim()); category.setSortOrder(Math.max(0, sortOrder)); categories.save(category);
      redirect.addFlashAttribute("notice", "分类已更新。");
      return "redirect:/admin/categories";
    } catch (IllegalArgumentException error) { redirect.addFlashAttribute("error", error.getMessage()); return "redirect:/admin/categories?edit=" + id; }
  }

  @PostMapping("/admin/categories/{id}/delete")
  String deleteCategory(HttpSession session, @PathVariable long id, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    if (!categories.existsById(id)) redirect.addFlashAttribute("error", "分类不存在或已删除。");
    else if (postRepository.countByCategoryId(id) > 0) redirect.addFlashAttribute("error", "该分类仍有关联文章，请先转移或删除相关文章。");
    else { categories.deleteById(id); redirect.addFlashAttribute("notice", "分类已删除。"); }
    return "redirect:/admin/categories";
  }

  @PostMapping("/admin/tags")
  String createTag(HttpSession session, @RequestParam String name, @RequestParam String slug, @RequestParam(defaultValue = "") String color, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try { validateSlug(slug); if (tags.findBySlug(slug.trim()).isPresent()) throw new IllegalArgumentException("该 Slug 已被其他标签使用。"); var tag = new site.phantom.blog.post.Tag(); applyTag(tag, name, slug, color); tags.save(tag); redirect.addFlashAttribute("notice", "标签已创建。"); }
    catch (IllegalArgumentException error) { redirect.addFlashAttribute("error", error.getMessage()); }
    return "redirect:/admin/tags";
  }

  @PostMapping("/admin/tags/{id}")
  String updateTag(HttpSession session, @PathVariable long id, @RequestParam String name, @RequestParam String slug, @RequestParam(defaultValue = "") String color, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try { validateSlug(slug); var tag = tags.findById(id).orElseThrow(() -> new IllegalArgumentException("标签不存在。")); var sameSlug = tags.findBySlug(slug.trim()); if (sameSlug.isPresent() && !sameSlug.get().getId().equals(id)) throw new IllegalArgumentException("该 Slug 已被其他标签使用。"); applyTag(tag, name, slug, color); tags.save(tag); redirect.addFlashAttribute("notice", "标签已更新。"); return "redirect:/admin/tags"; }
    catch (IllegalArgumentException error) { redirect.addFlashAttribute("error", error.getMessage()); return "redirect:/admin/tags?edit=" + id; }
  }

  @PostMapping("/admin/tags/{id}/delete")
  String deleteTag(HttpSession session, @PathVariable long id, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    if (!tags.existsById(id)) redirect.addFlashAttribute("error", "标签不存在或已删除。");
    else if (postRepository.countByTagsId(id) > 0) redirect.addFlashAttribute("error", "该标签仍关联文章，请先移除文章标签后再删除。");
    else { tags.deleteById(id); redirect.addFlashAttribute("notice", "标签已删除。"); }
    return "redirect:/admin/tags";
  }

  @PostMapping("/admin/links")
  String createLink(HttpSession session, @RequestParam String name, @RequestParam String url,
                    @RequestParam(defaultValue = "") String avatarUrl, @RequestParam(defaultValue = "") String description,
                    @RequestParam(defaultValue = "0") int sortOrder, @RequestParam(defaultValue = "false") boolean enabled,
                    RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try {
      url = webUrl(url, "网站链接"); if (links.existsByUrl(url)) throw new IllegalArgumentException("该网站链接已存在。");
      var link = new site.phantom.blog.catalog.FriendLink();
      applyLink(link, name, url, avatarUrl, description, sortOrder, enabled); links.save(link); redirect.addFlashAttribute("notice", "友链已创建。");
    } catch (IllegalArgumentException error) { redirect.addFlashAttribute("error", error.getMessage()); }
    return "redirect:/admin/links-page";
  }

  @PostMapping("/admin/links/{id}")
  String updateLink(HttpSession session, @PathVariable long id, @RequestParam String name, @RequestParam String url,
                    @RequestParam(defaultValue = "") String avatarUrl, @RequestParam(defaultValue = "") String description,
                    @RequestParam(defaultValue = "0") int sortOrder, @RequestParam(defaultValue = "false") boolean enabled,
                    RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try {
      var link = links.findById(id).orElseThrow(() -> new IllegalArgumentException("友链不存在。")); url = webUrl(url, "网站链接");
      if (links.existsByUrlAndIdNot(url, id)) throw new IllegalArgumentException("该网站链接已存在。");
      applyLink(link, name, url, avatarUrl, description, sortOrder, enabled); links.save(link); redirect.addFlashAttribute("notice", "友链已更新。");
      return "redirect:/admin/links-page";
    } catch (IllegalArgumentException error) { redirect.addFlashAttribute("error", error.getMessage()); return "redirect:/admin/links-page?edit=" + id; }
  }

  @PostMapping("/admin/links/{id}/delete")
  String deleteLink(HttpSession session, @PathVariable long id, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    if (links.existsById(id)) { links.deleteById(id); redirect.addFlashAttribute("notice", "友链已删除。"); }
    else redirect.addFlashAttribute("error", "友链不存在或已删除。");
    return "redirect:/admin/links-page";
  }

  @PostMapping("/admin/music")
  String createTrack(HttpSession session, @RequestParam String title, @RequestParam(defaultValue = "") String artist,
                     @RequestParam(defaultValue = "") String coverUrl, @RequestParam(defaultValue = "") String sourceUrl,
                     @RequestParam(defaultValue = "0") int sortOrder, @RequestParam(defaultValue = "false") boolean enabled, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try { var track = new site.phantom.blog.catalog.MusicTrack(); applyTrack(track, title, artist, coverUrl, sourceUrl, sortOrder, enabled); tracks.save(track); redirect.addFlashAttribute("notice", "曲目已创建。"); }
    catch (IllegalArgumentException error) { redirect.addFlashAttribute("error", error.getMessage()); }
    return "redirect:/admin/music-page";
  }

  @PostMapping("/admin/music/{id}")
  String updateTrack(HttpSession session, @PathVariable long id, @RequestParam String title, @RequestParam(defaultValue = "") String artist,
                     @RequestParam(defaultValue = "") String coverUrl, @RequestParam(defaultValue = "") String sourceUrl,
                     @RequestParam(defaultValue = "0") int sortOrder, @RequestParam(defaultValue = "false") boolean enabled, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try { var track = tracks.findById(id).orElseThrow(() -> new IllegalArgumentException("曲目不存在。")); applyTrack(track, title, artist, coverUrl, sourceUrl, sortOrder, enabled); tracks.save(track); redirect.addFlashAttribute("notice", "曲目已更新。"); return "redirect:/admin/music-page"; }
    catch (IllegalArgumentException error) { redirect.addFlashAttribute("error", error.getMessage()); return "redirect:/admin/music-page?edit=" + id; }
  }

  @PostMapping("/admin/music/{id}/delete")
  String deleteTrack(HttpSession session, @PathVariable long id, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    if (tracks.existsById(id)) { tracks.deleteById(id); redirect.addFlashAttribute("notice", "曲目已删除。"); }
    else redirect.addFlashAttribute("error", "曲目不存在或已删除。");
    return "redirect:/admin/music-page";
  }

  @PostMapping("/admin/photos")
  String createPhoto(HttpSession session, @RequestParam String title, @RequestParam String imageUrl,
                     @RequestParam(defaultValue = "") String location, @RequestParam(required = false) LocalDate takenOn,
                     @RequestParam(defaultValue = "") String description, @RequestParam(defaultValue = "0") int sortOrder,
                     @RequestParam(defaultValue = "false") boolean enabled, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try { var photo = new PhotoWallItem(); applyPhoto(photo, title, imageUrl, location, takenOn, description, sortOrder, enabled); photos.save(photo); redirect.addFlashAttribute("notice", "照片已添加到照片墙。"); }
    catch (IllegalArgumentException error) { redirect.addFlashAttribute("error", error.getMessage()); }
    return "redirect:/admin/photos";
  }

  @PostMapping("/admin/photos/{id}")
  String updatePhoto(HttpSession session, @PathVariable long id, @RequestParam String title, @RequestParam String imageUrl,
                     @RequestParam(defaultValue = "") String location, @RequestParam(required = false) LocalDate takenOn,
                     @RequestParam(defaultValue = "") String description, @RequestParam(defaultValue = "0") int sortOrder,
                     @RequestParam(defaultValue = "false") boolean enabled, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    try { var photo = photos.findById(id).orElseThrow(() -> new IllegalArgumentException("照片不存在。")); applyPhoto(photo, title, imageUrl, location, takenOn, description, sortOrder, enabled); photos.save(photo); redirect.addFlashAttribute("notice", "照片信息已更新。"); return "redirect:/admin/photos"; }
    catch (IllegalArgumentException error) { redirect.addFlashAttribute("error", error.getMessage()); return "redirect:/admin/photos?edit=" + id; }
  }

  @PostMapping("/admin/photos/{id}/delete")
  String deletePhoto(HttpSession session, @PathVariable long id, RedirectAttributes redirect) {
    if (!signedIn(session)) return "redirect:/admin/login";
    if (photos.existsById(id)) { photos.deleteById(id); redirect.addFlashAttribute("notice", "照片已从照片墙删除。"); }
    else redirect.addFlashAttribute("error", "照片不存在或已删除。");
    return "redirect:/admin/photos";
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

  private void applyLink(site.phantom.blog.catalog.FriendLink item, String name, String url, String avatarUrl, String description, int sortOrder, boolean enabled) {
    item.setName(required(name, "站点名称")); item.setUrl(url); item.setAvatarUrl(optionalUrl(avatarUrl, "展示图片链接"));
    item.setDescription(description == null ? "" : description.trim()); item.setSortOrder(Math.max(0, sortOrder)); item.setEnabled(enabled);
  }

  private void applyTag(site.phantom.blog.post.Tag item, String name, String slug, String color) {
    item.setName(required(name, "标签名称")); item.setSlug(slug.trim());
    if (color != null && !color.isBlank() && !color.trim().matches("#[0-9a-fA-F]{6}")) throw new IllegalArgumentException("标签颜色应为 #RRGGBB 格式。");
    item.setColor(empty(color));
  }

  private void applyTrack(site.phantom.blog.catalog.MusicTrack item, String title, String artist, String coverUrl, String sourceUrl, int sortOrder, boolean enabled) {
    item.setTitle(required(title, "曲目标题")); item.setArtist(artist == null ? "" : artist.trim()); item.setCoverUrl(optionalUrl(coverUrl, "封面链接"));
    item.setSourceUrl(optionalUrl(sourceUrl, "来源链接")); item.setSortOrder(Math.max(0, sortOrder)); item.setEnabled(enabled);
  }

  private void applyPhoto(PhotoWallItem item, String title, String imageUrl, String location, LocalDate takenOn, String description, int sortOrder, boolean enabled) {
    item.setTitle(required(title, "照片标题")); item.setImageUrl(webUrl(imageUrl, "图片链接")); item.setLocation(empty(location)); item.setTakenOn(takenOn);
    item.setDescription(description == null ? "" : description.trim()); item.setSortOrder(Math.max(0, sortOrder)); item.setEnabled(enabled);
  }

  private String required(String value, String label) { if (value == null || value.isBlank()) throw new IllegalArgumentException(label + "不能为空。"); return value.trim(); }
  private String empty(String value) { return value == null || value.isBlank() ? null : value.trim(); }
  private String optionalUrl(String value, String label) { return value == null || value.isBlank() ? null : webUrl(value, label); }
  private String webUrl(String value, String label) {
    try { var uri = URI.create(required(value, label)); if (!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) throw new IllegalArgumentException(); return uri.toString(); }
    catch (IllegalArgumentException error) { throw new IllegalArgumentException(label + "必须是有效的 http 或 https 地址。"); }
  }
  private void validateSlug(String slug) { if (slug == null || !slug.trim().matches("[a-z0-9-]{1,80}")) throw new IllegalArgumentException("Slug 只能使用小写字母、数字和连字符。"); }
}
