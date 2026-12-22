package trueLessons.TrueLessons.modules.user;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.user.dto.UserRequest;
import trueLessons.TrueLessons.modules.user.dto.UserResponse;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @PostMapping
  public ResponseEntity<UserResponse> create(@Valid @RequestBody UserRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(req));
  }

  @GetMapping
  public List<UserResponse> findAll() {
    return userService.findAll();
  }

  @GetMapping("/{id}")
  public UserResponse findById(@PathVariable Long id) {
    return userService.findById(id);
  }

  @GetMapping("/by-email")
  public UserResponse findByEmail(@RequestParam String email) {
    return userService.findByEmail(email);
  }

  @GetMapping("/by-role")
  public List<UserResponse> findByRole(@RequestParam User.Role role) {
    return userService.findByRole(role);
  }

  @PutMapping("/{id}")
  public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest req) {
    return userService.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    userService.delete(id);
  }
}