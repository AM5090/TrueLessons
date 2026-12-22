package trueLessons.TrueLessons.modules.tag;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import trueLessons.TrueLessons.common.exception.ConflictException;
import trueLessons.TrueLessons.common.exception.NotFoundException;
import trueLessons.TrueLessons.modules.tag.dto.TagRequest;
import trueLessons.TrueLessons.modules.tag.dto.TagResponse;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TagService {

  private final TagRepository tagRepository;

  public TagService(TagRepository tagRepository) {
    this.tagRepository = tagRepository;
  }

  @Transactional
  public TagResponse create(TagRequest req) {
    if (tagRepository.findByName(req.name()).isPresent()) {
      throw new ConflictException("Tag " + req.name() + " already exists");
    }
    return toResponse(tagRepository.save(Tag.builder().name(req.name()).build()));
  }

  public List<TagResponse> findAll() {
    return tagRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
  }

  public TagResponse findById(Long id) {
    return toResponse(tagRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Tag", id)));
  }

  public List<TagResponse> search(String part) {
    return tagRepository.findByNameContainingIgnoreCase(part).stream()
            .map(this::toResponse).collect(Collectors.toList());
  }

  @Transactional
  public TagResponse update(Long id, TagRequest req) {
    Tag t = tagRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Tag", id));
    t.setName(req.name());
    return toResponse(tagRepository.save(t));
  }

  @Transactional
  public void delete(Long id) {
    Tag t = tagRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Tag", id));
    tagRepository.delete(t);
  }

  private TagResponse toResponse(Tag t) {
    return new TagResponse(t.getId(), t.getName());
  }
}