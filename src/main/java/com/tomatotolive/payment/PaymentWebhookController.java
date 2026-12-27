package com.tomatotolive.payment;
import org.springframework.beans.factory.annotation.Value;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import javax.crypto.Mac;import javax.crypto.spec.SecretKeySpec;import java.nio.charset.StandardCharsets;import java.security.MessageDigest;import java.time.Instant;import java.util.*;import java.util.concurrent.ConcurrentHashMap;
@RestController @RequestMapping("/api/payments")
public class PaymentWebhookController {
 @Value("${app.payment.webhook-secret}") String secret;
 private final Set<String> processed=ConcurrentHashMap.newKeySet();
 @PostMapping("/webhook") public ResponseEntity<?> webhook(@RequestHeader(value="X-Signature",required=false) String signature,@RequestBody String raw){
  try{if(signature==null)return ResponseEntity.status(401).body(Map.of("message","Missing signature"));String[] p=signature.split(",");String t=p[0].substring(2),v=p[1].substring(3);long ts=Long.parseLong(t);if(Math.abs(Instant.now().getEpochSecond()-ts)>300)return ResponseEntity.status(401).body(Map.of("message","Expired signature"));
   Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));byte[] expected=mac.doFinal((t+"."+raw).getBytes(StandardCharsets.UTF_8));byte[] supplied=HexFormat.of().parseHex(v);if(!MessageDigest.isEqual(expected,supplied))return ResponseEntity.status(401).body(Map.of("message","Invalid signature"));
   String id=raw.replaceAll("(?s).*\"id\"\s*:\s*\"([^\"]+)\".*","$1");boolean fresh=processed.add(id);return ResponseEntity.ok(Map.of("received",true,"duplicate",!fresh));
  }catch(Exception e){return ResponseEntity.badRequest().body(Map.of("message","Malformed webhook"));}
 }
}
