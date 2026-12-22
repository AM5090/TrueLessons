package trueLessons.TrueLessons.modules.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.user.dto.UserRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock UserRepository userRepository;
  @InjectMocks UserService userService;

  @Test
  void create_throwsConflict_whenEmailExists() {
    when(userRepository.existsByEmail("a@b.com")).thenReturn(true);

    assertThatThrownBy(() -> userService.create(
            new UserRequest("Name", "a@b.com", User.Role.STUDENT)))
            .isInstanceOf(ConflictException.class);
    verify(userRepository, never()).save(any());
  }

  @Test
  void findById_throwsNotFound() {
    when(userRepository.findById(1L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userService.findById(1L))
            .isInstanceOf(NotFoundException.class);
  }

  @Test
  void update_throwsConflict_whenNewEmailTaken() {
    User existing = User.builder().id(1L).email("old@b.com").role(User.Role.STUDENT).build();
    when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
    when(userRepository.existsByEmail("new@b.com")).thenReturn(true);

    assertThatThrownBy(() -> userService.update(1L,
            new UserRequest("N", "new@b.com", User.Role.STUDENT)))
            .isInstanceOf(ConflictException.class);
  }
}