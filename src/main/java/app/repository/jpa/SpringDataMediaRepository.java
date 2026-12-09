package app.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataMediaRepository extends JpaRepository<MediaEntity, String> {
}