package lab;

import java.util.List;

final class Maintenance {
    record Replica(String host,String zone,boolean healthy) {}
    static String assess(List<Replica> copies,String target) {
        if (copies.stream().noneMatch(r->r.host.equals(target))) return "UNKNOWN_HOST";
        long zones=copies.stream().filter(r->r.healthy && !r.host.equals(target))
            .map(Replica::zone).distinct().count();
        return zones>=2?"CAN_DRAIN":"DEFER";
    }
}
