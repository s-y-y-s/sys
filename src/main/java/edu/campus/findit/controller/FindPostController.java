package edu.campus.findit.controller;

import edu.campus.findit.entity.FindPost;
import edu.campus.findit.service.FindPostService;
import edu.campus.findit.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController @Validated @RequestMapping("/api/posts")
public class FindPostController {
    private final FindPostService service;
    private final AuthService auth;
    public FindPostController(FindPostService service,AuthService auth){this.service=service;this.auth=auth;}
    private Long user(String header){return auth.requireUser(header!=null&&header.startsWith("Bearer ")?header.substring(7):null);}
    @GetMapping public List<FindPost> list(@RequestHeader(value="Authorization",required=false) String h,@RequestParam(required=false) String type,@RequestParam(required=false) String category,@RequestParam(required=false) String status,@RequestParam(required=false) Long userId){Long current=user(h);if(userId!=null&&!userId.equals(current))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"不能查看其他账号的个人信息");return service.list(type,category,status,userId==null?null:current);}
    @GetMapping("/{id}") public FindPost get(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id){user(h);FindPost post=service.find(id);if(post==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"信息不存在");return post;}
    @GetMapping("/{id}/contact") public Map<String,String> contact(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id){user(h);FindPost post=service.find(id);if(post==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"信息不存在");return Map.of("publisherName",post.getPublisherName()==null?"发布者":post.getPublisherName(),"contact",post.getContact()==null?"":post.getContact());}
    @GetMapping("/{id}/matches") public List<Map<String,Object>> matches(@PathVariable Long id){FindPost post=service.find(id);if(post==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"信息不存在");return service.matches(post);}
    @PostMapping public FindPost create(@RequestHeader(value="Authorization",required=false) String h,@RequestBody @Valid PostRequest request){FindPost p=request.toEntity();p.setUserId(user(h));return service.create(p);}
    @PutMapping("/{id}") public Map<String,Boolean> update(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id,@RequestBody @Valid PostRequest request){FindPost p=request.toEntity();p.setUserId(user(h));p.setId(id);if(!service.update(p))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"记录不存在或已处理");return Map.of("success",true);}
    @PatchMapping("/{id}/status") public Map<String,Boolean> status(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id,@RequestBody @Valid StatusRequest request){if(!service.setStatus(id,user(h),request.status()))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"记录不存在");return Map.of("success",true);}
    @DeleteMapping("/{id}") public Map<String,Boolean> delete(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id){if(!service.delete(id,user(h)))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"记录不存在");return Map.of("success",true);}

    public record PostRequest(@NotBlank @Pattern(regexp="LOST|FOUND") String postType,
      @NotBlank @Size(max=80) String title,@NotBlank @Size(max=30) String category,@NotBlank @Size(max=30) String color,
      @NotBlank @Size(max=80) String location,@NotNull LocalDate eventDate,@Size(max=500) String description,
      @NotBlank @Size(max=100) String contact){
        FindPost toEntity(){FindPost p=new FindPost();p.setPostType(postType);p.setTitle(title);p.setCategory(category);p.setColor(color);p.setLocation(location);p.setEventDate(eventDate);p.setDescription(description);p.setContact(contact);return p;}
    }
    public record StatusRequest(@NotBlank @Pattern(regexp="OPEN|MATCHED|CLOSED") String status){}
}
