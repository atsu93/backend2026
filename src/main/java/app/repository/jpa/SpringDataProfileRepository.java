package app.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataProfileRepository extends JpaRepository<ProfileEntity, String> {

    @Query("SELECT DISTINCT p FROM ProfileEntity p LEFT JOIN FETCH p.watchedMedia")
    List<ProfileEntity> findAllWithWatchedMedia();

    @Query("SELECT p FROM ProfileEntity p LEFT JOIN FETCH p.watchedMedia WHERE p.id = :id")
    Optional<ProfileEntity> findByIdWithWatchedMedia(@Param("id") String id);
}
