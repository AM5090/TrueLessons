package trueLessons.TrueLessons.modules.quiz;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import trueLessons.TrueLessons.modules.answeroption.AnswerOption;
import trueLessons.TrueLessons.modules.answeroption.AnswerOptionRepository;
import trueLessons.TrueLessons.modules.module.ModuleRepository;
import trueLessons.TrueLessons.modules.question.Question;
import trueLessons.TrueLessons.modules.question.QuestionRepository;
import trueLessons.TrueLessons.modules.quizsubmission.QuizSubmission;
import trueLessons.TrueLessons.modules.quizsubmission.QuizSubmissionRepository;
import trueLessons.TrueLessons.modules.quizsubmission.dto.QuizSubmissionRequest;
import trueLessons.TrueLessons.modules.user.User;
import trueLessons.TrueLessons.modules.user.UserRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

  @Mock QuizRepository quizRepository;
  @Mock ModuleRepository moduleRepository;
  @Mock QuestionRepository questionRepository;
  @Mock AnswerOptionRepository answerOptionRepository;
  @Mock QuizSubmissionRepository quizSubmissionRepository;
  @Mock UserRepository userRepository;
  @InjectMocks QuizService quizService;

  @Test
  void take_calculatesScoreCorrectly() {
    User student = User.builder().id(1L).name("S").role(User.Role.STUDENT).build();

    AnswerOption correct1 = AnswerOption.builder().id(10L).text("A").isCorrect(true).build();
    AnswerOption wrong1 = AnswerOption.builder().id(11L).text("B").isCorrect(false).build();
    Question q1 = Question.builder().id(100L).text("Q1").options(List.of(correct1, wrong1)).build();

    AnswerOption correct2 = AnswerOption.builder().id(20L).text("C").isCorrect(true).build();
    AnswerOption wrong2 = AnswerOption.builder().id(21L).text("D").isCorrect(false).build();
    Question q2 = Question.builder().id(101L).text("Q2").options(List.of(correct2, wrong2)).build();

    Quiz quiz = Quiz.builder().id(200L).title("Quiz")
            .questions(List.of(q1, q2)).build();

    when(userRepository.findById(1L)).thenReturn(Optional.of(student));
    when(quizRepository.findWithQuestionsById(200L)).thenReturn(Optional.of(quiz));
    when(quizRepository.findQuestionsWithOptionsByQuizId(200L)).thenReturn(quiz.getQuestions());
    when(quizSubmissionRepository.save(any())).thenAnswer(inv -> {
      QuizSubmission qs = inv.getArgument(0);
      qs.setId(300L);
      return qs;
    });

    var result = quizService.take(new QuizSubmissionRequest(
            200L, 1L, Map.of("100", 10L, "101", 21L)));

    assertThat(result.score()).isEqualTo(50);
  }

  @Test
  void take_throwsValidation_whenOptionDoesNotBelongToQuestion() {
    User student = User.builder().id(1L).role(User.Role.STUDENT).build();
    AnswerOption opt = AnswerOption.builder().id(10L).isCorrect(true).build();
    Question q = Question.builder().id(100L).options(List.of(opt)).build();
    Quiz quiz = Quiz.builder().id(200L).questions(List.of(q)).build();

    when(userRepository.findById(1L)).thenReturn(Optional.of(student));
    when(quizRepository.findWithQuestionsById(200L)).thenReturn(Optional.of(quiz));
    when(quizRepository.findQuestionsWithOptionsByQuizId(200L)).thenReturn(quiz.getQuestions());

    assertThatThrownBy(() -> quizService.take(
            new QuizSubmissionRequest(200L, 1L, Map.of("100", 999L))))
            .isInstanceOf(trueLessons.TrueLessons.common.exception.ValidationException.class);
  }
}