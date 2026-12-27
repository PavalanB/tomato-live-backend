package com.tomatotolive.dispatch;
import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.web.bind.annotation.*;import java.util.*;import java.util.concurrent.*;
@RestController
public class DispatchController {
 private final ConcurrentHashMap<Long,Set<String>> offers=new ConcurrentHashMap<>();
 @GetMapping("/api/riders/{id}/offers") @PreAuthorize("hasRole('RIDER')") public Map<String,Object> offers(@PathVariable long id){return Map.of("offers",offers.getOrDefault(id,Set.of()).stream().map(x->Map.of("offer_id",x,"order_id",x)).toList());}
}
