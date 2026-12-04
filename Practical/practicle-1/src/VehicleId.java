package waypoint.model;

import java.util.Objects;

public record VehicleId(String value) {
    public VehicleId {
        Objects.requireNonNull(value, "VehicleId must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("VehicleId must not be blank");
        }
    }
}
