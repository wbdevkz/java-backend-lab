package lab;

import java.util.Comparator;
import java.util.List;

final class Delivery {
    record Issue(String id,int blockedDays,int daysLeft,boolean done) {}
    static List<String> agenda(List<Issue> tasks) {
        return tasks.stream().filter(t->!t.done && t.blockedDays>0)
            .sorted(Comparator.comparingInt(Issue::daysLeft)
                .thenComparing(Comparator.comparingInt(Issue::blockedDays).reversed())
                .thenComparing(Issue::id))
            .map(Issue::id).toList();
    }
}
