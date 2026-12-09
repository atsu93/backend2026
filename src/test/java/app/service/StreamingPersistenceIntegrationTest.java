package app.service;

import app.domain.MediaItem;
import app.domain.UserProfile;
import app.repository.MediaRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
        "spring.jpa.properties.hibernate.generate_statistics=true"
})
class StreamingPersistenceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    static final AtomicBoolean FAIL_ON_MEDIA_SAVE = new AtomicBoolean(false);

    @TestConfiguration
    static class FailingMediaRepoConfig {
        @Bean
        @Primary
        MediaRepository failingMediaRepository(@Qualifier("jpaMediaRepository") MediaRepository delegate) {
            return new MediaRepository() {
                @Override
                public MediaItem save(MediaItem mediaItem) {
                    if (FAIL_ON_MEDIA_SAVE.get()) {
                        throw new RuntimeException("Simulated DB failure");
                    }
                    return delegate.save(mediaItem);
                }

                @Override
                public Optional<MediaItem> findById(String id) {
                    return delegate.findById(id);
                }

                @Override
                public List<MediaItem> findAll() {
                    return delegate.findAll();
                }

                @Override
                public boolean deleteById(String id) {
                    return delegate.deleteById(id);
                }
            };
        }
    }

    @BeforeEach
    void resetFlag() {
        FAIL_ON_MEDIA_SAVE.set(false);
    }


    @Autowired
    private StreamingService streamingService;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void savesRelationsAndDeletesMediaSafely() {
        UserProfile profile = streamingService.createProfile("Vika", 22);
        MediaItem movie = streamingService.createMedia("Interstellar", "PG-13", false);

        streamingService.watchMedia(profile.getId(), movie.getId());

        UserProfile fromDb = streamingService.getProfile(profile.getId());
        assertEquals(List.of(movie.getId()), fromDb.getWatchedMediaIds());
        assertEquals(1, streamingService.getMedia(movie.getId()).getViewsCount());

        streamingService.deleteMedia(movie.getId());

        UserProfile afterDelete = streamingService.getProfile(profile.getId());
        assertTrue(afterDelete.getWatchedMediaIds().isEmpty());
    }

    @Test
    void rollsBackBothChangesWhenWatchMediaFailsMidway() {
        UserProfile profile = streamingService.createProfile("Max", 25);
        MediaItem movie = streamingService.createMedia("Matrix", "R", false);

        FAIL_ON_MEDIA_SAVE.set(true);
        try {
            assertThrows(RuntimeException.class,
                    () -> streamingService.watchMedia(profile.getId(), movie.getId()));
        } finally {
            FAIL_ON_MEDIA_SAVE.set(false);
        }

        UserProfile profileAfterRollback = streamingService.getProfile(profile.getId());
        MediaItem mediaAfterRollback = streamingService.getMedia(movie.getId());

        assertTrue(profileAfterRollback.getWatchedMediaIds().isEmpty());
        assertEquals(0, mediaAfterRollback.getViewsCount());
    }


    @Test
    void loadsThirtyProfilesWithWatchedMediaWithoutNPlusOne() {
        MediaItem movie = streamingService.createMedia("Dune", "PG-13", false);
        for (int i = 0; i != 30; i++) {
            UserProfile p = streamingService.createProfile("User-" + i, 20);
            streamingService.watchMedia(p.getId(), movie.getId());
        }

        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();

        var allProfiles = streamingService.getAllProfiles();

        assertTrue(allProfiles.size() >= 30);
        assertEquals(1, stats.getPrepareStatementCount());
    }
}
