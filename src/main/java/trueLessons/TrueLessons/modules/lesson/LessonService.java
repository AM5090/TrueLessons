package trueLessons.TrueLessons.modules.lesson;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.lesson.dto.LessonRequest;
import trueLessons.TrueLessons.modules.lesson.dto.LessonResponse;
import trueLessons.TrueLessons.modules.module.Module;
import trueLessons.TrueLessons.modules.module.ModuleRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class LessonService {

  private final LessonRepository lessonRepository;
  private final ModuleRepository moduleRepository;

  public LessonService(LessonRepository lessonRepository, ModuleRepository moduleRepository) {
    this.lessonRepository = lessonRepository;
    this.moduleRepository = moduleRepository;
  }

  @Transactional
  public LessonResponse create(LessonRequest req) {
    Module module = moduleRepository.findById(req.moduleId())
            .orElseThrow(() -> new NotFoundException("Module", req.moduleId()));

    Lesson lesson = Lesson.builder()
            .module(module)
            .title(req.title())
            .content(req.content())
            .videoUrl(req.videoUrl())
            .build();

    return toResponse(lessonRepository.save(lesson));
  }

  public List<LessonResponse> findAll() {
    return lessonRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
  }

  public LessonResponse findById(Long id) {
    return toResponse(lessonRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Lesson", id)));
  }

  public List<LessonResponse> findByModule(Long moduleId) {
    if (!moduleRepository.existsById(moduleId)) {
      throw new NotFoundException("Module", moduleId);
    }
    return lessonRepository.findByModuleId(moduleId).stream()
            .map(this::toResponse).collect(Collectors.toList());
  }

  @Transactional
  public LessonResponse update(Long id, LessonRequest req) {
    Lesson l = lessonRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Lesson", id));
    l.setTitle(req.title());
    l.setContent(req.content());
    l.setVideoUrl(req.videoUrl());
    return toResponse(lessonRepository.save(l));
  }

  @Transactional
  public void delete(Long id) {
    Lesson l = lessonRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Lesson", id));
    lessonRepository.delete(l);
  }

  private LessonResponse toResponse(Lesson l) {
    return new LessonResponse(
            l.getId(),
            l.getModule() != null ? l.getModule().getId() : null,
            l.getTitle(),
            l.getContent(),
            l.getVideoUrl()
    );
  }
}