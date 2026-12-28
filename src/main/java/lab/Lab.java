package lab;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
@RestController
public class Lab {
    public static void main(String[] args) { SpringApplication.run(Lab.class,args); }
    private final Debits bank;
    Lab(Debits bank) { this.bank=bank; }

    enum Scenario { Debits, CloudQuota, Pipeline, Access, ReviewQueue, Releases, Reconciler, Maintenance, Delivery }
    record Run(List<String> trace,String state) {}

    // Isolate concurrent tasks from the HTTP executor. Only one experiment at a time.
    private List<String> race(IntFunction<String> action) throws Exception {
        var pool=Executors.newFixedThreadPool(8);
        var gate=new CyclicBarrier(8);
        try {
            List<Callable<String>> tasks=IntStream.range(0,8).mapToObj(i->(Callable<String>)()->{
                gate.await(10,TimeUnit.SECONDS);
                return action.apply(i);
            }).toList();
            var results=new ArrayList<String>();
            for(var future:pool.invokeAll(tasks)) results.add(future.get());
            return results;
        } finally { pool.shutdownNow(); }
    }

    @PostMapping("/api/run/{scenario}")
    synchronized Run run(@PathVariable Scenario scenario,@RequestParam boolean alternate) throws Exception {
        return switch(scenario) {
            case Debits -> {
                UUID wallet=bank.open(), key=UUID.randomUUID();
                try {
                    var r=race(i->bank.charge(wallet,alternate?UUID.randomUUID():key,3000).name());
                    yield new Run(r,bank.balance(wallet)+" cents remaining");
                } finally { bank.close(wallet); }
            }
            case CloudQuota -> {
                var quota=new CloudQuota(8);
                var r=race(i->quota.reserve("vm-"+(alternate?0:i),2));
                yield new Run(r,quota.used()+" / 8 vCPU");
            }
            case Pipeline -> {
                var p=new Pipeline();
                var r=List.of(p.apply(1,1,Pipeline.Phase.RUNNING),p.apply(1,3,Pipeline.Phase.SUCCESS),
                    p.apply(1,2,Pipeline.Phase.RUNNING),p.apply(alternate?2:1,4,Pipeline.Phase.RUNNING));
                yield new Run(r,p.current().name());
            }
            case Access -> {
                var now=Instant.EPOCH;
                var grants=List.of(new Access.Grant("alice","repo",now.plusSeconds(60),true),
                    new Access.Grant("alice","repo",now.plusSeconds(10),false));
                var r=List.of(Access.decide(grants,"alice","other",now),
                    Access.decide(grants,"alice","repo",alternate?now.plusSeconds(10):now));
                yield new Run(r,r.get(1));
            }
            case ReviewQueue -> {
                var q=new ReviewQueue();
                var r=race(i->q.claim("reviewer-"+(alternate?0:i)));
                yield new Run(r,"Owner · "+q.owner());
            }
            case Releases -> {
                var channel=new Releases();
                var r=List.of(channel.promote(0,"v1"),channel.promote(1,"v2"),
                    channel.rollback(2,1),channel.promote(alternate?3:2,"v3"));
                yield new Run(r,String.join(" → ",channel.history()));
            }
            case Reconciler -> {
                var r=List.of(Reconciler.plan(new Reconciler.Snapshot(3,2,4,2,true)),
                    Reconciler.plan(new Reconciler.Snapshot(3,3,4,2,!alternate)));
                yield new Run(r,r.get(1));
            }
            case Maintenance -> {
                var replicas=List.of(new Maintenance.Replica("a","east",true),
                    new Maintenance.Replica("b","west",true),
                    new Maintenance.Replica("c",alternate?"north":"west",true));
                var r=List.of(Maintenance.assess(replicas,"a"),Maintenance.assess(replicas,"b"));
                yield new Run(r,"Host A · "+r.get(0));
            }
            case Delivery -> {
                var r=Delivery.agenda(List.of(new Delivery.Issue("API-7",4,2,false),
                    new Delivery.Issue("WEB-3",1,1,alternate), new Delivery.Issue("DB-2",0,0,false)));
                yield new Run(r,"Discuss first · "+r.get(0));
            }
        };
    }
}
