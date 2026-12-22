package trueLessons.TrueLessons.modules.module;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.course.Course;
import trueLessons.TrueLessons.modules.course.CourseRepository;
import trueLessons.TrueLessons.modules.module.dto.ModuleRequest;
import trueLessons.TrueLessons.modules.module.dto.ModuleResponse;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ModuleService {

  private final ModuleRepository moduleRepository;
  private final CourseRepository courseRepository;

  public ModuleService(ModuleRepository moduleRepository, CourseRepository courseRepository) {
    this.moduleRepository = moduleRepository;
    this.courseRepository = courseRepository;
  }

  @Transactional
  public ModuleResponse create(ModuleRequest req) {
    Course course = courseRepository.findById(req.courseId())
            .orElseThrow(() -> new NotFoundException("Course", req.courseId()));

    Module module = Module.builder()
            .course(course)
            .title(req.title())
            .orderIndex(req.orderIndex())
            .description(req.description())
            .build();

    return toResponse(moduleRepository.save(module));
  }

  public List<ModuleResponse> findAll() {
    return moduleRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
  }

  public ModuleResponse findById(Long id) {
    return toResponse(moduleRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Module", id)));
  }

  public List<ModuleResponse> findByCourse(Long courseId) {
    if (!courseRepository.existsById(courseId)) {
      throw new NotFoundException("Course", courseId);
    }
    return moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId).stream()
            .map(this::toResponse).collect(Collectors.toList());
  }

  @Transactional
  public ModuleResponse update(Long id, ModuleRequest req) {
    Module m = moduleRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Module", id));
    m.setTitle(req.title());
    m.setOrderIndex(req.orderIndex());
    m.setDescription(req.description());
    return toResponse(moduleRepository.save(m));
  }

  @Transactional
  public void delete(Long id) {
    Module m = moduleRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Module", id));
    moduleRepository.delete(m);
  }

  private ModuleResponse toResponse(Module m) {
    return new ModuleResponse(
            m.getId(),
            m.getCourse() != null ? m.getCourse().getId() : null,
            m.getTitle(),
            m.getOrderIndex(),
            m.getDescription()
    );
  }
}