package lab;

final class Pipeline {
    enum Phase { QUEUED, RUNNING, SUCCESS, FAILED }
    private int attempt;
    private long sequence=-1;
    private Phase phase=Phase.QUEUED;

    synchronized String apply(int run,long revision,Phase next) {
        if (run<attempt || (run==attempt && revision<=sequence)) return "STALE";
        if (run==attempt && (phase==Phase.SUCCESS || phase==Phase.FAILED)) return "TERMINAL";
        if (run==attempt && next.ordinal()<phase.ordinal()) return "REGRESSION";
        attempt=run;
        sequence=revision;
        phase=next;
        return phase.name();
    }
    Phase current() { return phase; }
}
