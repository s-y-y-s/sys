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
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController @Validated @RequestMapping("/api/posts")
public class FindPostController {
    private final FindPostService service;
    private final AuthService auth;
    private final Path uploadRoot=Paths.get(System.getenv().getOrDefault("FINDIT_UPLOAD_DIR","uploads/items")).toAbsolutePath().normalize();
    public FindPostController(FindPostService service,AuthService auth){this.service=service;this.auth=auth;}
    private Long user(String header){return auth.requireUser(header!=null&&header.startsWith("Bearer ")?header.substring(7):null);}
    @GetMapping public List<FindPost> list(@RequestHeader(value="Authorization",required=false) String h,@RequestParam(required=false) String type,@RequestParam(required=false) String category,@RequestParam(required=false) String status,@RequestParam(required=false) Long userId,@RequestParam(required=false) String campus,@RequestParam(required=false) String building,@RequestParam(required=false) LocalDate dateFrom,@RequestParam(required=false) LocalDate dateTo){Long current=user(h);if(userId!=null&&!userId.equals(current))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"不能查看其他账号的个人信息");if(dateFrom!=null&&dateTo!=null&&dateFrom.isAfter(dateTo))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"开始日期不能晚于结束日期");return service.list(type,category,status,userId==null?null:current,campus,building,dateFrom,dateTo);}
    @GetMapping("/filter-options") public List<Map<String,String>> filterOptions(@RequestHeader(value="Authorization",required=false) String h){user(h);return service.filterOptions();}
    @GetMapping("/{id}") public FindPost get(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id){user(h);FindPost post=service.find(id);if(post==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"信息不存在");return post;}
    @GetMapping("/{id}/contact") public Map<String,String> contact(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id){user(h);FindPost post=service.find(id);if(post==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"信息不存在");return Map.of("publisherName",post.getPublisherName()==null?"发布者":post.getPublisherName(),"contact",post.getContact()==null?"":post.getContact());}
    @GetMapping("/{id}/matches") public List<Map<String,Object>> matches(@PathVariable Long id){FindPost post=service.find(id);if(post==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"信息不存在");return service.matches(post);}
    @PostMapping(consumes="multipart/form-data") public FindPost create(@RequestHeader(value="Authorization",required=false) String h,@Valid @ModelAttribute PostRequest request,@RequestPart(value="photo",required=false) MultipartFile photo){FindPost p=request.toEntity();p.setUserId(user(h));if(photo!=null&&!photo.isEmpty())p.setPhotoPath(savePhoto(photo));return service.create(p);}
    @PutMapping(value="/{id}",consumes="multipart/form-data") public Map<String,Boolean> update(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id,@Valid @ModelAttribute PostRequest request,@RequestPart(value="photo",required=false) MultipartFile photo){Long owner=user(h);FindPost p=request.toEntity();p.setUserId(owner);p.setId(id);FindPost old=service.findForOwner(id,owner);if(old==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"记录不存在或无权编辑");p.setPhotoPath(photo!=null&&!photo.isEmpty()?savePhoto(photo):old.getPhotoPath());if(!service.update(p))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"记录不存在或已处理");return Map.of("success",true);}
    @PatchMapping("/{id}/status") public Map<String,Boolean> status(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id,@RequestBody @Valid StatusRequest request){if(!service.setStatus(id,user(h),request.status()))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"记录不存在");return Map.of("success",true);}
    @DeleteMapping("/{id}") public Map<String,Boolean> delete(@RequestHeader(value="Authorization",required=false) String h,@PathVariable Long id){if(!service.delete(id,user(h)))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"记录不存在");return Map.of("success",true);}

    private String savePhoto(MultipartFile photo){
        if(photo.getSize()>5L*1024*1024)throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"照片不能超过 5 MB");
        String ext=detectImageType(photo);try{Files.createDirectories(uploadRoot);String name=UUID.randomUUID()+"."+ext;Path target=uploadRoot.resolve(name).normalize();if(!target.startsWith(uploadRoot))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"照片路径无效");photo.transferTo(target);return "/uploads/items/"+name;}catch(IOException ex){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"照片保存失败，请重试");}
    }
    private String detectImageType(MultipartFile photo){try{byte[] b=photo.getBytes();if(b.length>=3&&(b[0]&255)==255&&(b[1]&255)==216&&(b[2]&255)==255)return "jpg";if(b.length>=8&&(b[0]&255)==137&&b[1]==80&&b[2]==78&&b[3]==71)return "png";if(b.length>=12&&b[0]=='R'&&b[1]=='I'&&b[2]=='F'&&b[3]=='F'&&b[8]=='W'&&b[9]=='E'&&b[10]=='B'&&b[11]=='P')return "webp";}catch(IOException ignored){}throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"上传内容不是有效的 JPEG、PNG 或 WebP 图片");}

    public record PostRequest(@NotBlank @Pattern(regexp="LOST|FOUND") String postType,
      @NotBlank @Size(max=80) String title,@NotBlank @Size(max=30) String category,@NotBlank @Size(max=30) String color,
      @NotBlank @Size(max=50) String campus,@NotBlank @Size(max=80) String building,
      @NotBlank @Size(max=80) String location,@NotNull LocalDate eventDate,@Size(max=500) String description,
      @NotBlank @Size(max=100) String contact){
        FindPost toEntity(){FindPost p=new FindPost();p.setPostType(postType);p.setTitle(title);p.setCategory(category);p.setColor(color);p.setCampus(campus);p.setBuilding(building);p.setLocation(location);p.setEventDate(eventDate);p.setDescription(description);p.setContact(contact);return p;}
    }
    public record StatusRequest(@NotBlank @Pattern(regexp="OPEN|MATCHED|CLOSED") String status){}
}
