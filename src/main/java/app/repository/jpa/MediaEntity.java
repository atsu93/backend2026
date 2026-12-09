package app.repository.jpa;

import app.domain.MediaItem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "media_items")
public class MediaEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(name = "age_rating", nullable = false)
    private String ageRating;

    @Column(name = "is_premium", nullable = false)
    private boolean isPremium;

    @Column(name = "views_count", nullable = false)
    private int viewsCount;

    protected MediaEntity() {
    }

    public MediaEntity(String id, String title, String ageRating, boolean isPremium, int viewsCount) {
        this.id = id;
        this.title = title;
        this.ageRating = ageRating;
        this.isPremium = isPremium;
        this.viewsCount = viewsCount;
    }

    public static MediaEntity fromDomain(MediaItem item) {
        return new MediaEntity(
                item.getId(),
                item.getTitle(),
                item.getAgeRating(),
                item.isPremium(),
                item.getViewsCount()
        );
    }

    public MediaItem toDomain() {
        MediaItem item = new MediaItem(id, title, ageRating, isPremium);
        for (int i = 0; i < viewsCount; i++) {
            item.incrementViews();
        }
        return item;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAgeRating() {
        return ageRating;
    }

    public boolean isPremium() {
        return isPremium;
    }

    public int getViewsCount() {
        return viewsCount;
    }
}
