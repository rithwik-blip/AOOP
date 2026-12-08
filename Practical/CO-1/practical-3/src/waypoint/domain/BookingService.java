package waypoint.domain;

import waypoint.infra.jdbc.MySqlTicketStore; // TODO: these imports are the bug
import waypoint.infra.payments.RazorpayClient;
import waypoint.infra.notify.SmsSender;
import java.time.Instant;

public class BookingService {

    public Ticket book(Vehicle v) {
        Spot s = new NearestFirstAllocator(db).allocate(v); // TODO: inject
        Ticket t = new Ticket(TicketId.next(), s.id(), Instant.now()); // TODO: Clock
        double amt = new FareCalculator().calc(v.type(), t); // TODO: FarePolicy port
        new RazorpayClient(KEY).charge(v.ownerId(), amt); // TODO: PaymentGateway port
        new SmsSender().send(v.phone(), "Parked at " + s.id()); // TODO: an event
        new MySqlTicketStore().save(t); // TODO: TicketRepository port
        return t;
    }
}
