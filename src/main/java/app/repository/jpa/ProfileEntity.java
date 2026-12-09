package app.repository.jpa;

import app.domain.SubscriptionType;
import app.domain.UserProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "profiles")
public class ProfileEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int age;

    @Enumerated(EnumType.STRING)
    @Column(name = "subscription_type", nullable = false)
    private SubscriptionType subscriptionType;

    @Column(nullable = false)
    private double balance;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "profile_watched_media",
            joinColumns = @JoinColumn(name = "profile_id"),
            inverseJoinColumns = @JoinColumn(name = "media_id")
    )
    private List<MediaEntity> watchedMedia = new ArrayList<>();

    protected ProfileEntity() {
    }

    public ProfileEntity(
            String id,
            String name,
            int age,
            SubscriptionType subscriptionType,
            double balance,
            List<MediaEntity> watchedMedia
    ) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.subscriptionType = subscriptionType;
        this.balance = balance;
        this.watchedMedia = new ArrayList<>(watchedMedia);
    }

    public UserProfile toDomain() {
        UserProfile profile = new UserProfile(id, name, age);
        profile.setType(subscriptionType);
        if (balance > 0) {
            profile.addMoney(balance);
        }
        for (MediaEntity media : watchedMedia) {
            profile.addWatchedMedia(media.getId());
        }
        return profile;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public SubscriptionType getSubscriptionType() {
        return subscriptionType;
    }

    public double getBalance() {
        return balance;
    }

    public List<MediaEntity> getWatchedMedia() {
        return watchedMedia;
    }
}
