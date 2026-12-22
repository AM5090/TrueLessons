package trueLessons.TrueLessons.modules.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.user.dto.UserRequest;
import trueLessons.TrueLessons.modules.user.dto.UserResponse;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UserService {

  private final UserRepository userRepository;

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Transactional
  public UserResponse create(UserRequest req) {
    if (userRepository.existsByEmail(req.email())) {
      throw new ConflictException("User with email " + req.email() + " already exists");
    }
    User user = User.builder()
            .name(req.name())
            .email(req.email())
            .role(req.role())
            .build();
    return toResponse(userRepository.save(user));
  }

  public List<UserResponse> findAll() {
    return userRepository.findAll().stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
  }

  public UserResponse findById(Long id) {
    return toResponse(userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("User", id)));
  }

  public UserResponse findByEmail(String email) {
    return toResponse(userRepository.findByEmail(email)
            .orElseThrow(() -> new NotFoundException("User with email " + email)));
  }

  public List<UserResponse> findByRole(User.Role role) {
    return userRepository.findByRole(role).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
  }

  @Transactional
  public UserResponse update(Long id, UserRequest req) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("User", id));

    if (!user.getEmail().equals(req.email()) && userRepository.existsByEmail(req.email())) {
      throw new ConflictException("User with email " + req.email() + " already exists");
    }

    user.setName(req.name());
    user.setEmail(req.email());
    user.setRole(req.role());
    return toResponse(userRepository.save(user));
  }

  @Transactional
  public void delete(Long id) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("User", id));
    userRepository.delete(user);
  }

  private UserResponse toResponse(User u) {
    return new UserResponse(u.getId(), u.getName(), u.getEmail(),
            u.getRole() != null ? u.getRole().name() : null);
  }
}