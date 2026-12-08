package waypoint.model;

import java.util.Objects;

public record SpotId(String value) {
    public SpotId {
        Objects.requireNonNull(value, "SpotId must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("SpotId must not be blank");
        }
    }
}
