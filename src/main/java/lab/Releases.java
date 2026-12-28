package lab;

import java.util.ArrayList;
import java.util.List;

final class Releases {
    private final List<String> history=new ArrayList<>();
    synchronized String promote(int expected,String artifact) {
        if (expected!=history.size()) return "STALE_VERSION";
        history.add(artifact);
        return "PROMOTED";
    }
    synchronized String rollback(int expected,int target) {
        if (target<1 || target>history.size()) return "UNKNOWN_RELEASE";
        return promote(expected,history.get(target-1));
    }
    synchronized List<String> history() { return List.copyOf(history); }
}
