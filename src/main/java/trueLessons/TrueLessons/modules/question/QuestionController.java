package trueLessons.TrueLessons.modules.question;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.question.dto.QuestionRequest;
import trueLessons.TrueLessons.modules.question.dto.QuestionResponse;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

  private final QuestionService questionService;

  public QuestionController(QuestionService questionService) {
    this.questionService = questionService;
  }

  @PostMapping
  public ResponseEntity<QuestionResponse> create(@Valid @RequestBody QuestionRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(questionService.create(req));
  }

  @GetMapping("/{id}")
  public QuestionResponse findById(@PathVariable Long id) {
    return questionService.findById(id);
  }

  @GetMapping("/by-quiz/{quizId}")
  public List<QuestionResponse> findByQuiz(@PathVariable Long quizId) {
    return questionService.findByQuiz(quizId);
  }

  @PutMapping("/{id}")
  public QuestionResponse update(@PathVariable Long id, @Valid @RequestBody QuestionRequest req) {
    return questionService.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    questionService.delete(id);
  }
}