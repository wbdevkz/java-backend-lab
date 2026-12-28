package lab;

import java.time.Instant;
import java.util.List;

final class Access {
    record Grant(String principal,String resource,Instant expires,boolean allow) {}
    static String decide(List<Grant> grants,String user,String resource,Instant now) {
        boolean allowed=false;
        for (Grant g:grants) {
            if (!g.principal.equals(user) || !g.resource.equals(resource) || !now.isBefore(g.expires)) continue;
            if (!g.allow) return "EXPLICIT_DENY";
            allowed=true;
        }
        return allowed?"ALLOW":"DEFAULT_DENY";
    }
}
