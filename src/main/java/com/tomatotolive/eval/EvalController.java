package com.tomatotolive.eval;
import org.springframework.beans.factory.annotation.Value;import org.springframework.web.bind.annotation.*;import java.util.*;import java.util.concurrent.atomic.AtomicLong;
@RestController @RequestMapping("/api/eval")
public class EvalController {
 @Value("${app.eval.enabled:false}") boolean enabled;private final AtomicLong ids=new AtomicLong(1000);
 @PostMapping("/actors") public Map<String,Object> actors(@RequestBody Map<String,Object> body){if(!enabled)throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);return Map.of("riders",make((int)body.getOrDefault("riders",0)),"restaurants",make((int)body.getOrDefault("restaurants",0)),"customers",make((int)body.getOrDefault("customers",0)));}
 private List<Map<String,Object>> make(int n){List<Map<String,Object>> a=new ArrayList<>();for(int i=0;i<n;i++)a.add(Map.of("id",ids.incrementAndGet(),"token","evaluation-token-"+ids.get(),"capacity",2));return a;}
}
