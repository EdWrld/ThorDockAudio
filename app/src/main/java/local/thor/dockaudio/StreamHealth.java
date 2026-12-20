package local.thor.dockaudio;

/** Decisions based on observations from one AudioTrack. Times are monotonic milliseconds. */
final class StreamHealth {
    enum Result { STARTING, ACTIVE, RETRY, OTHER_ROUTE }

    private final int port;
    private long lastWrite;
    private long lastRoute;
    private boolean primed;

    StreamHealth(int port, long now) {
        this.port = port;
        lastRoute = lastWrite = now;
    }

    Result sample(long now, int written, Integer actualPort) {
        if (written < 0) return Result.RETRY;
        if (actualPort != null && actualPort != port) return Result.OTHER_ROUTE;
        if (written > 0) {
            primed = true;
            lastWrite = now;
        }
        if (actualPort != null) lastRoute = now;
        if (now - lastRoute >= 2000 || now - lastWrite >= 2000) return Result.RETRY;
        return primed && actualPort != null ? Result.ACTIVE : Result.STARTING;
    }

    static int delay(int failures) {
        return 1000 << Math.min(5, failures);
    }
}
