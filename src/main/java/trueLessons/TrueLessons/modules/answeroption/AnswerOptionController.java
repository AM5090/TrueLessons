package trueLessons.TrueLessons.modules.answeroption;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.answeroption.dto.AnswerOptionRequest;
import trueLessons.TrueLessons.modules.answeroption.dto.AnswerOptionResponse;

import java.util.List;

@RestController
@RequestMapping("/api/answer-options")
public class AnswerOptionController {

  private final AnswerOptionService answerOptionService;

  public AnswerOptionController(AnswerOptionService answerOptionService) {
    this.answerOptionService = answerOptionService;
  }

  @PostMapping
  public ResponseEntity<AnswerOptionResponse> create(@Valid @RequestBody AnswerOptionRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(answerOptionService.create(req));
  }

  @GetMapping("/{id}")
  public AnswerOptionResponse findById(@PathVariable Long id) {
    return answerOptionService.findById(id);
  }

  @GetMapping("/by-question/{questionId}")
  public List<AnswerOptionResponse> findByQuestion(@PathVariable Long questionId) {
    return answerOptionService.findByQuestion(questionId);
  }

  @PutMapping("/{id}")
  public AnswerOptionResponse update(@PathVariable Long id, @Valid @RequestBody AnswerOptionRequest req) {
    return answerOptionService.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    answerOptionService.delete(id);
  }
}