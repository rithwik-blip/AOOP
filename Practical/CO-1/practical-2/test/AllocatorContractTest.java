import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

/** ONE suite. Every implementation must pass it, unchanged.
 * RULE: no branch anywhere in this file on which implementation is running. */
class AllocatorContractTest {

    static Stream<SpotAllocator> implementations() {
        return Stream.of(new NearestFirstAllocator(threeFreeSpots()),
                new LevelBalancingAllocator(threeFreeSpots()),
                new SizeFitAllocator(threeFreeSpots()));
    }

    @ParameterizedTest @MethodSource("implementations")
    void neverReturnsNull(SpotAllocator a) {
        assertNotNull(a.allocate(car()));
    }

    @ParameterizedTest @MethodSource("implementations")
    void allocatedSpotIsNoLongerFree(SpotAllocator a) {
        assertFalse(a.allocate(car()).isFree());
    }
}
