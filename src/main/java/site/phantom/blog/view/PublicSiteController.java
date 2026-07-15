package site.phantom.blog.view;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import site.phantom.blog.catalog.MusicTrackRepository;
import site.phantom.blog.catalog.FriendLinkRepository;
import site.phantom.blog.catalog.PhotoWallRepository;
import site.phantom.blog.interaction.GuestbookMessage;
import site.phantom.blog.interaction.GuestbookRepository;
import site.phantom.blog.interaction.MessageStatus;
import site.phantom.blog.post.CategoryRepository;
import site.phantom.blog.post.PostDtos;
import site.phantom.blog.post.PostService;

@Controller
public class PublicSiteController {
  private final PostService posts;
  private final CategoryRepository categories;
  private final MusicTrackRepository tracks;
  private final FriendLinkRepository links;
  private final PhotoWallRepository photos;
  private final GuestbookRepository messages;
  private final MarkdownRenderer markdown;

  public PublicSiteController(PostService posts, CategoryRepository categories, MusicTrackRepository tracks, FriendLinkRepository links, PhotoWallRepository photos, GuestbookRepository messages, MarkdownRenderer markdown) {
    this.posts = posts; this.categories = categories; this.tracks = tracks; this.links = links; this.photos = photos; this.messages = messages; this.markdown = markdown;
  }

  @GetMapping("/")
  String landing(Model model) { common(model); model.addAttribute("trackCount", tracks.findByEnabledTrueOrderBySortOrderAscIdAsc().size()); return "landing"; }

  @GetMapping("/articles")
  String home(@RequestParam(required = false) String q, @RequestParam(required = false) String category, Model model) {
    common(model); model.addAttribute("posts", posts.publicList(1, 24, q, category, null).items());
    model.addAttribute("query", q == null ? "" : q); model.addAttribute("selectedCategory", category == null ? "" : category); return "index";
  }

  @GetMapping("/articles/{slug}")
  String article(@PathVariable String slug, Model model) {
    common(model);
    var post = posts.publicDetail(slug);
    model.addAttribute("post", post);
    model.addAttribute("contentHtml", markdown.render(post.contentMd()));
    return "article";
  }

  @GetMapping("/archives")
  String archives(Model model) { common(model); model.addAttribute("posts", posts.publicList(1, 100, null, null, null).items()); return "archives"; }

  @GetMapping("/games")
  String games(Model model) { common(model); return "games"; }

  @GetMapping("/music")
  String music(Model model) { common(model); model.addAttribute("tracks", tracks.findByEnabledTrueOrderBySortOrderAscIdAsc()); return "music"; }

  @GetMapping("/links")
  String links(Model model) { common(model); model.addAttribute("links", links.findByEnabledTrueOrderBySortOrderAscIdAsc()); return "links"; }

  @GetMapping("/photos")
  String photos(Model model) { common(model); model.addAttribute("photos", photos.findByEnabledTrueOrderBySortOrderAscIdAsc()); return "photos"; }

  @GetMapping("/guestbook")
  String guestbook(Model model) { common(model); model.addAttribute("messages", messages.findByStatusOrderByCreatedAtDesc(MessageStatus.APPROVED, PageRequest.of(0, 30, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent()); return "guestbook"; }

  @PostMapping("/guestbook")
  String leaveMessage(@RequestParam(defaultValue = "匿名访客") @Size(max = 50) String nickname, @RequestParam @Size(max = 300) String content, HttpServletRequest request, RedirectAttributes redirect) {
    if (content == null || content.isBlank()) { redirect.addFlashAttribute("error", "请写下留言内容后再发送。"); return "redirect:/guestbook"; }
    var message = new GuestbookMessage(); message.setNickname(nickname == null || nickname.isBlank() ? "匿名访客" : nickname.trim()); message.setContent(content.trim()); message.setIpHash(request.getRemoteAddr()); messages.save(message);
    redirect.addFlashAttribute("notice", "留言已收到，审核通过后会出现在这里。"); return "redirect:/guestbook";
  }

  @GetMapping("/about")
  String about(Model model) { common(model); return "about"; }

  private void common(Model model) {
    List<PostDtos.PostView> recent = posts.publicList(1, 5, null, null, null).items();
    model.addAttribute("categories", categories.findAll()); model.addAttribute("recentPosts", recent);
    model.addAttribute("links", links.findByEnabledTrueOrderBySortOrderAscIdAsc());
  }
}
