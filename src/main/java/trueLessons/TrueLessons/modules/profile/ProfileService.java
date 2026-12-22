package trueLessons.TrueLessons.modules.profile;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.profile.dto.ProfileRequest;
import trueLessons.TrueLessons.modules.profile.dto.ProfileResponse;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

@Service
@Transactional(readOnly = true)
public class ProfileService {

  private final ProfileRepository profileRepository;
  private final UserRepository userRepository;

  public ProfileService(ProfileRepository profileRepository, UserRepository userRepository) {
    this.profileRepository = profileRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public ProfileResponse create(ProfileRequest req) {
    User user = userRepository.findById(req.userId())
            .orElseThrow(() -> new NotFoundException("User", req.userId()));

    if (profileRepository.findByUserId(req.userId()).isPresent()) {
      throw new ConflictException("Profile for user " + req.userId() + " already exists");
    }

    Profile profile = Profile.builder()
            .user(user)
            .bio(req.bio())
            .avatarUrl(req.avatarUrl())
            .build();

    return toResponse(profileRepository.save(profile));
  }

  public ProfileResponse findByUser(Long userId) {
    return toResponse(profileRepository.findByUserId(userId)
            .orElseThrow(() -> new NotFoundException("Profile for user " + userId)));
  }

  public ProfileResponse findById(Long id) {
    return toResponse(profileRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Profile", id)));
  }

  @Transactional
  public ProfileResponse update(Long id, ProfileRequest req) {
    Profile p = profileRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Profile", id));
    p.setBio(req.bio());
    p.setAvatarUrl(req.avatarUrl());
    return toResponse(profileRepository.save(p));
  }

  @Transactional
  public void delete(Long id) {
    Profile p = profileRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Profile", id));
    profileRepository.delete(p);
  }

  private ProfileResponse toResponse(Profile p) {
    return new ProfileResponse(
            p.getId(),
            p.getUser() != null ? p.getUser().getId() : null,
            p.getBio(),
            p.getAvatarUrl()
    );
  }
}