package local.thor.dockaudio;

import org.junit.Test;
import static org.junit.Assert.*;
import static local.thor.dockaudio.StreamHealth.Result.*;

public class StreamHealthTest {
    private final StreamHealth stream = new StreamHealth(42, 0);

    @Test public void requiresBothCorrectRouteAndSamples() {
        assertEquals(STARTING, stream.sample(10, 0, 42));
        assertEquals(STARTING, stream.sample(20, 120, null));
        assertEquals(ACTIVE, stream.sample(30, 0, 42));
    }

    @Test public void bluetoothOrSpeakerStopsPlayback() {
        assertEquals(ACTIVE, stream.sample(10, 42, 42));
        assertEquals(OTHER_ROUTE, stream.sample(20, 42, 2));
    }

    @Test public void missingRouteTimesOut() {
        assertEquals(STARTING, stream.sample(1999, 240, null));
        assertEquals(RETRY, stream.sample(2000, 240, null));
    }

    @Test public void shortBufferBackpressureIsNormal() {
        assertEquals(ACTIVE, stream.sample(10, 120, 42));
        assertEquals(ACTIVE, stream.sample(100, 0, 42));
        assertEquals(RETRY, stream.sample(2010, 0, 42));
    }

    @Test public void deadTrackNeedsImmediateReplacement() {
        assertEquals(RETRY, stream.sample(10, -6, 42));
    }

    @Test public void reconnectionStartsFresh() {
        assertEquals(ACTIVE, stream.sample(10, 42, 42));
        StreamHealth next = new StreamHealth(99, 10000);
        assertEquals(STARTING, next.sample(10001, 0, 99));
        assertEquals(ACTIVE, next.sample(10002, 80, 99));
    }

    @Test public void retryDelayIsBounded() {
        assertEquals(1000, StreamHealth.delay(0));
        assertEquals(4000, StreamHealth.delay(2));
        assertEquals(32000, StreamHealth.delay(100));
    }
}
