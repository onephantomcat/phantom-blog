package site.phantom.blog.catalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.*;
import site.phantom.blog.common.ApiResponse;

@RestController @RequestMapping("/api/v1")
public class CatalogController {
  private final FriendLinkRepository links; private final MusicTrackRepository tracks;
  public CatalogController(FriendLinkRepository links, MusicTrackRepository tracks) { this.links = links; this.tracks = tracks; }
  @GetMapping("/links") ApiResponse<List<LinkView>> publicLinks() { return ApiResponse.ok(links.findByEnabledTrueOrderBySortOrderAscIdAsc().stream().map(LinkView::from).toList()); }
  @GetMapping("/music") ApiResponse<List<TrackView>> publicTracks() { return ApiResponse.ok(tracks.findByEnabledTrueOrderBySortOrderAscIdAsc().stream().map(TrackView::from).toList()); }
  @GetMapping("/admin/links") ApiResponse<List<LinkView>> allLinks() { return ApiResponse.ok(links.findAll().stream().map(LinkView::from).toList()); }
  @PostMapping("/admin/links") ApiResponse<LinkView> addLink(@Valid @RequestBody LinkRequest request) { return ApiResponse.ok(LinkView.from(links.save(link(request)))); }
  @PutMapping("/admin/links/{id}") ApiResponse<LinkView> editLink(@PathVariable long id, @Valid @RequestBody LinkRequest request) { var link = links.findById(id).orElseThrow(() -> new NoSuchElementException("友链不存在")); apply(link, request); return ApiResponse.ok(LinkView.from(links.save(link))); }
  @DeleteMapping("/admin/links/{id}") ApiResponse<Void> deleteLink(@PathVariable long id) { if (!links.existsById(id)) throw new NoSuchElementException("友链不存在"); links.deleteById(id); return ApiResponse.ok(null); }
  @GetMapping("/admin/music") ApiResponse<List<TrackView>> allTracks() { return ApiResponse.ok(tracks.findAll().stream().map(TrackView::from).toList()); }
  @PostMapping("/admin/music") ApiResponse<TrackView> addTrack(@Valid @RequestBody TrackRequest request) { return ApiResponse.ok(TrackView.from(tracks.save(track(request)))); }
  @PutMapping("/admin/music/{id}") ApiResponse<TrackView> editTrack(@PathVariable long id, @Valid @RequestBody TrackRequest request) { var track = tracks.findById(id).orElseThrow(() -> new NoSuchElementException("曲目不存在")); apply(track, request); return ApiResponse.ok(TrackView.from(tracks.save(track))); }
  @DeleteMapping("/admin/music/{id}") ApiResponse<Void> deleteTrack(@PathVariable long id) { if (!tracks.existsById(id)) throw new NoSuchElementException("曲目不存在"); tracks.deleteById(id); return ApiResponse.ok(null); }
  public record LinkRequest(@NotBlank @Size(max = 100) String name, @NotBlank @Size(max = 1000) String url, @Size(max = 1000) String avatarUrl, @Size(max = 300) String description, boolean enabled, int sortOrder) { }
  public record TrackRequest(@NotBlank @Size(max = 160) String title, @Size(max = 160) String artist, @Size(max = 1000) String coverUrl, @Size(max = 1000) String sourceUrl, boolean enabled, int sortOrder) { }
  public record LinkView(Long id, String name, String url, String avatarUrl, String description, boolean enabled, int sortOrder) { static LinkView from(FriendLink item) { return new LinkView(item.getId(), item.getName(), item.getUrl(), item.getAvatarUrl(), item.getDescription(), item.isEnabled(), item.getSortOrder()); } }
  public record TrackView(Long id, String title, String artist, String coverUrl, String sourceUrl, boolean enabled, int sortOrder) { static TrackView from(MusicTrack item) { return new TrackView(item.getId(), item.getTitle(), item.getArtist(), item.getCoverUrl(), item.getSourceUrl(), item.isEnabled(), item.getSortOrder()); } }
  private FriendLink link(LinkRequest request) { var item = new FriendLink(); apply(item, request); return item; }
  private MusicTrack track(TrackRequest request) { var item = new MusicTrack(); apply(item, request); return item; }
  private void apply(FriendLink item, LinkRequest request) { item.setName(request.name().trim()); item.setUrl(request.url().trim()); item.setAvatarUrl(empty(request.avatarUrl())); item.setDescription(request.description() == null ? "" : request.description().trim()); item.setEnabled(request.enabled()); item.setSortOrder(request.sortOrder()); }
  private void apply(MusicTrack item, TrackRequest request) { item.setTitle(request.title().trim()); item.setArtist(request.artist() == null ? "" : request.artist().trim()); item.setCoverUrl(empty(request.coverUrl())); item.setSourceUrl(empty(request.sourceUrl())); item.setEnabled(request.enabled()); item.setSortOrder(request.sortOrder()); }
  private String empty(String value) { return value == null || value.isBlank() ? null : value.trim(); }
  @Bean CommandLineRunner bootstrapCatalog() { return args -> {
    if (tracks.count() == 0) {
      tracks.save(track(new TrackRequest("Minecraft - Volume Alpha", "C418 · Minecraft 原声", null, "https://open.spotify.com/album/1TtdtRpeNYliHviOnhWdL7", true, 10)));
      tracks.save(track(new TrackRequest("Stellaris (Original Game Soundtrack)", "Andreas Waldetoft · Paradox Interactive", null, "https://open.spotify.com/album/3LOTQk9G9gEPLvnPI6A5C4", true, 20)));
      tracks.save(track(new TrackRequest("Arcaea Sound Collection: Memories of Serenity", "Various Artists · lowiro", null, "https://open.spotify.com/album/1qooXE916QVKGxX8iJrpxN", true, 30)));
    }
  }; }
}
