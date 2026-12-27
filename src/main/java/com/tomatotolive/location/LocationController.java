package com.tomatotolive.location;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;import java.time.Instant;import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.ResponseEntity;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/riders")
public class LocationController {
 public record Location(@NotNull Double lat,@NotNull Double lng){}
 public record StoredLocation(double lat,double lng,Instant updatedAt){}
 private final ConcurrentHashMap<Long,StoredLocation> locations=new ConcurrentHashMap<>();
 @PostMapping("/{id}/location") @PreAuthorize("hasRole('RIDER')") public ResponseEntity<?> update(@PathVariable long id,@Valid @RequestBody Location l){if(Math.abs(l.lat())>90||Math.abs(l.lng())>180)return ResponseEntity.badRequest().body("Invalid coordinates");locations.put(id,new StoredLocation(l.lat(),l.lng(),Instant.now()));return ResponseEntity.ok(java.util.Map.of("status","updated"));}
 @GetMapping("/{id}/location") @PreAuthorize("hasAnyRole('ADMIN','RESTAURANT')") public StoredLocation get(@PathVariable long id){return locations.get(id);}
}
