package lab;

import java.util.HashMap;
import java.util.Map;

final class CloudQuota {
    private final int limit;
    private final Map<String,Integer> reservations=new HashMap<>();
    CloudQuota(int limit) { this.limit=limit; }

    synchronized String reserve(String key,int cores) {
        if (cores<1) throw new IllegalArgumentException();
        Integer prior=reservations.get(key);
        if (prior!=null) return prior==cores?"REPLAY":"CONFLICT";
        if (cores>limit-used()) return "QUOTA_EXCEEDED";
        reservations.put(key,cores);
        return "RESERVED";
    }
    synchronized int used() {
        return reservations.values().stream().mapToInt(Integer::intValue).sum();
    }
}
