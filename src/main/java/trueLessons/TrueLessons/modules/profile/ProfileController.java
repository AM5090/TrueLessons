package trueLessons.TrueLessons.modules.profile;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.profile.dto.ProfileRequest;
import trueLessons.TrueLessons.modules.profile.dto.ProfileResponse;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

  private final ProfileService profileService;

  public ProfileController(ProfileService profileService) {
    this.profileService = profileService;
  }

  @PostMapping
  public ResponseEntity<ProfileResponse> create(@Valid @RequestBody ProfileRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(profileService.create(req));
  }

  @GetMapping("/{id}")
  public ProfileResponse findById(@PathVariable Long id) {
    return profileService.findById(id);
  }

  @GetMapping("/by-user/{userId}")
  public ProfileResponse findByUser(@PathVariable Long userId) {
    return profileService.findByUser(userId);
  }

  @PutMapping("/{id}")
  public ProfileResponse update(@PathVariable Long id, @Valid @RequestBody ProfileRequest req) {
    return profileService.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    profileService.delete(id);
  }
}