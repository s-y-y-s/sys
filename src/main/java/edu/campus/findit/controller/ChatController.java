package edu.campus.findit.controller;

import edu.campus.findit.entity.*;
import edu.campus.findit.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/chats")
public class ChatController {
    private final ChatService chat;private final AuthService auth;
    public ChatController(ChatService chat,AuthService auth){this.chat=chat;this.auth=auth;}
    private Long user(String header){return auth.requireUser(header!=null&&header.startsWith("Bearer ")?header.substring(7):null);}
    @GetMapping public List<ChatConversation> list(@RequestHeader(value="Authorization",required=false) String h){return chat.list(user(h));}
    @PostMapping public ChatConversation start(@RequestHeader(value="Authorization",required=false) String h,@RequestBody @Valid StartRequest r){return chat.start(r.postId(),user(h));}
    @GetMapping("/{id}/messages") public List<ChatMessage> messages(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id,@RequestParam(defaultValue="0") Long afterId){return chat.messages(id,user(h),Math.max(0,afterId));}
    @PostMapping("/{id}/messages") public ChatMessage send(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id,@RequestBody @Valid MessageRequest r){return chat.send(id,user(h),r.content());}
    public record StartRequest(@NotNull @Min(1) Long postId){}
    public record MessageRequest(@NotBlank @Size(max=1000) String content){}
}
