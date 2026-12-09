package app.repository.jpa;

import app.domain.MediaItem;
import app.repository.MediaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaMediaRepository implements MediaRepository {

    private final SpringDataMediaRepository jpaRepository;

    public JpaMediaRepository(SpringDataMediaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public MediaItem save(MediaItem media) {
        MediaEntity saved = jpaRepository.save(MediaEntity.fromDomain(media));
        return saved.toDomain();
    }

    @Override
    public Optional<MediaItem> findById(String id) {
        return jpaRepository.findById(id).map(MediaEntity::toDomain);
    }

    @Override
    public List<MediaItem> findAll() {
        return jpaRepository.findAll().stream()
                .map(MediaEntity::toDomain)
                .toList();
    }

    @Override
    public boolean deleteById(String id) {
        if (!jpaRepository.existsById(id)) {
            return false;
        }
        jpaRepository.deleteById(id);
        return true;
    }
}
