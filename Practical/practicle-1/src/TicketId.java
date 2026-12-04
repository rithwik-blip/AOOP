package waypoint.model;

import java.util.Objects;

public record TicketId(String value) {
    public TicketId {
        Objects.requireNonNull(value, "TicketId must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("TicketId must not be blank");
        }
    }
}
