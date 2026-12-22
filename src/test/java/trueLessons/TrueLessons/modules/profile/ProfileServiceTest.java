package trueLessons.TrueLessons.modules.profile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.profile.dto.ProfileRequest;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

  @Mock ProfileRepository profileRepository;
  @Mock UserRepository userRepository;
  @InjectMocks ProfileService profileService;

  @Test
  void create_throwsConflict_whenProfileExists() {
    User user = User.builder().id(1L).build();
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    when(profileRepository.findByUserId(1L)).thenReturn(Optional.of(
            Profile.builder().id(2L).user(user).build()));

    assertThatThrownBy(() -> profileService.create(new ProfileRequest(1L, "bio", null)))
            .isInstanceOf(ConflictException.class);
    verify(profileRepository, never()).save(any());
  }

  @Test
  void findByUser_throwsNotFound() {
    when(profileRepository.findByUserId(1L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> profileService.findByUser(1L))
            .isInstanceOf(NotFoundException.class);
  }
}