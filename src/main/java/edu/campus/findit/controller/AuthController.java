package edu.campus.findit.controller;

import edu.campus.findit.entity.AppUser;
import edu.campus.findit.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController @Validated @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth){this.auth=auth;}
    @PostMapping("/login") public Map<String,Object> login(@RequestBody Map<String,String> body){
        AppUser user=auth.login(body.get("username"),body.get("password"));
        return Map.of("id",user.getId(),"username",user.getUsername(),"displayName",user.getDisplayName(),"token",auth.createSession(user.getId()));
    }
    @PostMapping("/register") public Map<String,Object> register(@RequestBody @Valid RegisterRequest request){
        AppUser user=auth.register(request.username(),request.password(),request.displayName());
        return Map.of("id",user.getId(),"username",user.getUsername(),"displayName",user.getDisplayName(),"token",auth.createSession(user.getId()));
    }
    @PostMapping("/logout") public Map<String,Boolean> logout(@RequestHeader(value="Authorization",required=false) String header){auth.logout(bearer(header));return Map.of("success",true);}
    private String bearer(String h){return h!=null&&h.startsWith("Bearer ")?h.substring(7):null;}
    public record RegisterRequest(@NotBlank @Pattern(regexp="[A-Za-z0-9_]{4,24}") String username,
      @NotBlank @Size(min=8,max=72) String password,@NotBlank @Size(max=60) String displayName){}
}
