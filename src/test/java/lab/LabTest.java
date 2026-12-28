package lab;

import java.nio.file.*;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class LabTest {
    @Autowired TestRestTemplate api;
    @Autowired Debits bank;
    @Autowired ObjectMapper json;

    @Test void idempotencyConflict(){
        var w=bank.open();
        var key=UUID.randomUUID();
        try {
            assertEquals(Debits.Result.APPLIED,bank.charge(w,key,10000));
            assertEquals(Debits.Result.REPLAY,bank.charge(w,key,10000));
            assertEquals(Debits.Result.CONFLICT,bank.charge(w,key,2));
            assertThrows(IllegalArgumentException.class,()->bank.charge(w,key,-1));
            assertEquals(0,bank.balance(w));
        } finally {bank.close(w);}
    }

    @Test void localDemo(){
        assertTrue(api.getForObject("/",String.class).contains("Java Backend Lab"));
        assertTrue(api.getForObject("/runs.js",String.class).contains("Debits"));
    }

    @Test void invalidRoute(){
        assertEquals(400,api.postForEntity("/api/run/Unknown?alternate=true",null,String.class).getStatusCode().value());
    }

    @Test void replay() throws Exception {
        var data=new LinkedHashMap<String,List<Lab.Run>>();
        for(var scenario:Lab.Scenario.values()){
            var pair=new ArrayList<Lab.Run>();
            for(boolean alt:List.of(false,true)){
                var response=api.postForEntity("/api/run/"+scenario+"?alternate="+alt,null,Lab.Run.class);
                assertEquals(200,response.getStatusCode().value());
                var run=response.getBody();
                var trace=run.trace();
                switch(scenario){
                    case Debits -> {
                        assertEquals(alt?3:1,Collections.frequency(trace,"APPLIED"));
                        assertEquals(alt?5:7,Collections.frequency(trace,alt?"INSUFFICIENT":"REPLAY"));
                        assertEquals(alt?"1000 cents remaining":"7000 cents remaining",run.state());
                    }
                    case CloudQuota -> {
                        assertEquals(alt?1:4,Collections.frequency(trace,"RESERVED"));
                        assertEquals(alt?"2 / 8 vCPU":"8 / 8 vCPU",run.state());
                    }
                    case Pipeline -> assertEquals(List.of("RUNNING","SUCCESS","STALE",alt?"RUNNING":"TERMINAL"),trace);
                    case Access -> assertEquals(List.of("DEFAULT_DENY",alt?"ALLOW":"EXPLICIT_DENY"),trace);
                    case ReviewQueue -> {
                        assertEquals(1,Collections.frequency(trace,"CLAIMED"));
                        assertEquals(7,Collections.frequency(trace,alt?"REPLAY":"TAKEN"));
                    }
                    case Releases -> assertEquals(alt?"v1 → v2 → v1 → v3":"v1 → v2 → v1",run.state());
                    case Reconciler -> assertEquals(List.of("WAIT_FOR_STATUS",alt?"FOREIGN_OWNER":"SCALE_UP"),trace);
                    case Maintenance -> assertEquals(List.of(alt?"CAN_DRAIN":"DEFER","CAN_DRAIN"),trace);
                    case Delivery -> assertEquals(alt?List.of("API-7"):List.of("WEB-3","API-7"),trace);
                }
                pair.add(run);
            }
            data.put(scenario.name(),pair);
        }
        if(Boolean.getBoolean("record"))
            Files.writeString(Path.of("docs/runs.js"),"const recordings="+json.writeValueAsString(data)+";");
    }
}
