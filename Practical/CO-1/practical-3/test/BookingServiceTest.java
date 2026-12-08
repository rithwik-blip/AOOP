import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.*;

/** Must run with no database, no network, no sleeps, under 50 ms. */
class BookingServiceTest {

    private final Clock fixed = Clock.fixed(Instant.parse("2026-03-01T10:00:00Z"), ZoneOffset.UTC);

    @Test void chargesTheQuotedFareAndPersistsTheTicket() {
        var payments = new FakeGateway();
        var tickets  = new InMemoryTicketRepository();
        var events   = new RecordingEvents();
        var service  = new BookingService(
                new FakeAllocator(spot("S1")), (t, v) -> Money.rupees(40),
                payments, tickets, events, fixed);

        Ticket t = service.book(car());

        assertEquals(Money.rupees(40), payments.lastCharge());
        assertTrue(tickets.byId(t.id()).isPresent());
        assertTrue(events.published(BookingConfirmed.class));
    }

    @Test void aFailingNotifierDoesNotFailTheBooking() {
        // TODO: prove that a throwing subscriber cannot break book()
    }
}
