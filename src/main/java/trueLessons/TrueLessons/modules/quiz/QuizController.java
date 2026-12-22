package trueLessons.TrueLessons.modules.quiz;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import trueLessons.TrueLessons.modules.quiz.dto.QuizRequest;
import trueLessons.TrueLessons.modules.quiz.dto.QuizResponse;
import trueLessons.TrueLessons.modules.quizsubmission.dto.QuizSubmissionRequest;
import trueLessons.TrueLessons.modules.quizsubmission.dto.QuizSubmissionResponse;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

  private final QuizService quizService;

  public QuizController(QuizService quizService) {
    this.quizService = quizService;
  }

  @PostMapping
  public ResponseEntity<QuizResponse> create(@Valid @RequestBody QuizRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(quizService.create(req));
  }

  @GetMapping("/{id}")
  public QuizResponse findById(@PathVariable Long id) {
    return quizService.findById(id);
  }

  @GetMapping("/{id}/with-questions")
  public QuizResponse findWithQuestions(@PathVariable Long id) {
    return quizService.findWithQuestions(id);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    quizService.delete(id);
  }

  @PostMapping("/take")
  public ResponseEntity<QuizSubmissionResponse> take(@Valid @RequestBody QuizSubmissionRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(quizService.take(req));
  }

  @GetMapping("/{quizId}/submissions")
  public List<QuizSubmissionResponse> findSubmissionsByQuiz(@PathVariable Long quizId) {
    return quizService.findSubmissionsByQuiz(quizId);
  }

  @GetMapping("/submissions/by-student/{studentId}")
  public List<QuizSubmissionResponse> findSubmissionsByStudent(@PathVariable Long studentId) {
    return quizService.findSubmissionsByStudent(studentId);
  }
}