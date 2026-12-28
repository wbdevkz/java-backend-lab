package lab;

final class Reconciler {
    record Snapshot(int generation,int observed,int desired,int actual,boolean owned) {}
    static String plan(Snapshot s) {
        if (!s.owned) return "FOREIGN_OWNER";
        if (s.generation!=s.observed) return "WAIT_FOR_STATUS";
        if (s.desired==s.actual) return "STABLE";
        return s.desired>s.actual?"SCALE_UP":"SCALE_DOWN";
    }
}
