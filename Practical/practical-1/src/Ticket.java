package waypoint.model;

import java.time.Instant;
import java.util.Objects;

/** ENTITY. Invariants:
 *  I1  entry is always present
 *  I2  exit is null, or not before entry
 *  I3  fare is null, or not negative
 *  I4  fare exists only if exit exists
 *  I5  a closed ticket never reopens
 */
public final class Ticket {
    private final TicketId id;
    private final SpotId spotId;
    private final Instant entry;
    private Instant exit;
    private Money fare;

    private Ticket(TicketId id, SpotId spotId, Instant entry) {
        this.id = Objects.requireNonNull(id, "TicketId must not be null");
        this.spotId = Objects.requireNonNull(spotId, "SpotId must not be null");
        this.entry = Objects.requireNonNull(entry, "entry must not be null");
    }

    public static Ticket open(TicketId id, SpotId spotId, Instant entry) {
        return new Ticket(id, spotId, entry);
    }

    public boolean isOpen() {
        return exit == null;
    }

    public Money fare() {
        return fare;
    }

    public Money close(Instant at, FarePolicy policy) {
        Objects.requireNonNull(at, "exit time must not be null");
        Objects.requireNonNull(policy, "policy must not be null");
        if (!isOpen()) {
            throw new TicketAlreadyClosed("Ticket " + id.value() + " is already closed");
        }
        if (at.isBefore(entry)) {
            throw new IllegalArgumentException("Exit time " + at + " cannot be before entry time " + entry);
        }
        Money computed = Objects.requireNonNull(policy.fareFor(entry, at, spotId), "FarePolicy returned null");
        if (computed.isNegative()) {
            throw new IllegalArgumentException("Computed fare cannot be negative: " + computed);
        }
        this.exit = at;
        this.fare = computed;
        return this.fare;
    }
}
