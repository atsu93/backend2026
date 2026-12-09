package app.api.dto;

import app.domain.MediaItem;
import app.domain.SubscriptionType;
import app.domain.UserProfile;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record ProfileResponse(
        String id,
        String name,
        int age,
        SubscriptionType type,
        double balance,
        List<String> watchedMediaIds,
        List<MediaResponse> watchedMedia
) {
    public ProfileResponse {
        watchedMediaIds = watchedMediaIds == null ? List.of() : List.copyOf(watchedMediaIds);
        watchedMedia = watchedMedia == null ? List.of() : List.copyOf(watchedMedia);
    }

    public static ProfileResponse from(UserProfile profile) {
        return new ProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getAge(),
                profile.getType(),
                profile.getBalance(),
                profile.getWatchedMediaIds(),
                List.of()
        );
    }

    public static ProfileResponse from(UserProfile profile, Map<String, MediaItem> mediaById) {
        List<MediaResponse> mediaList = profile.getWatchedMediaIds().stream()
                .map(mediaById::get)
                .filter(Objects::nonNull)
                .map(MediaResponse::from)
                .toList();
        return new ProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getAge(),
                profile.getType(),
                profile.getBalance(),
                profile.getWatchedMediaIds(),
                mediaList
        );
    }
}
