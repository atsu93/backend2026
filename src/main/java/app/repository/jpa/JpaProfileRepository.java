package app.repository.jpa;

import app.domain.UserProfile;
import app.repository.ProfileRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaProfileRepository implements ProfileRepository {

    private final SpringDataProfileRepository profileJpaRepository;
    private final SpringDataMediaRepository mediaJpaRepository;

    public JpaProfileRepository(
            SpringDataProfileRepository profileJpaRepository,
            SpringDataMediaRepository mediaJpaRepository
    ) {
        this.profileJpaRepository = profileJpaRepository;
        this.mediaJpaRepository = mediaJpaRepository;
    }

    @Override
    public UserProfile save(UserProfile profile) {
        List<MediaEntity> watchedEntities = mediaJpaRepository.findAllById(profile.getWatchedMediaIds());
        ProfileEntity entity = new ProfileEntity(
                profile.getId(),
                profile.getName(),
                profile.getAge(),
                profile.getType(),
                profile.getBalance(),
                watchedEntities
        );
        return profileJpaRepository.save(entity).toDomain();
    }

    @Override
    public Optional<UserProfile> findById(String id) {
        return profileJpaRepository.findByIdWithWatchedMedia(id)
                .map(ProfileEntity::toDomain);
    }

    @Override
    public List<UserProfile> findAll() {
        return profileJpaRepository.findAllWithWatchedMedia().stream()
                .map(ProfileEntity::toDomain)
                .toList();
    }

    @Override
    public boolean deleteById(String id) {
        if (!profileJpaRepository.existsById(id)) {
            return false;
        }
        profileJpaRepository.deleteById(id);
        return true;
    }
}
