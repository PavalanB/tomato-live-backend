package com.tomatotolive.tracking;
import org.springframework.http.MediaType;import org.springframework.web.bind.annotation.*;import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;import java.io.IOException;import java.util.concurrent.*;
@RestController
public class TrackingController {
 @GetMapping(value="/api/orders/{id}/track",produces=MediaType.TEXT_EVENT_STREAM_VALUE)
 public SseEmitter track(@PathVariable long id){SseEmitter emitter=new SseEmitter(300000L);try{emitter.send(SseEmitter.event().name("tracking").data(java.util.Map.of("order_id",id,"status","tracking_stream_connected","note","Connect order status publisher here")));}catch(IOException e){emitter.completeWithError(e);}return emitter;}
}
