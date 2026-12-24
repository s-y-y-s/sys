package edu.campus.findit.service;

import edu.campus.findit.entity.AppUser;
import edu.campus.findit.mapper.SessionMapper;
import edu.campus.findit.mapper.UserMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserMapper users; private final SessionMapper sessions;
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
    public AuthService(UserMapper users,SessionMapper sessions){this.users=users;this.sessions=sessions;}
    public AppUser login(String username,String password){AppUser u=users.findByUsername(username);if(u==null||password==null||!encoder.matches(password,u.getPassword()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"账号或密码不正确");return u;}
    public AppUser register(String username,String password,String displayName){if(users.findByUsername(username)!=null)throw new ResponseStatusException(HttpStatus.CONFLICT,"该账号已注册");AppUser u=new AppUser();u.setUsername(username);u.setPassword(encoder.encode(password));u.setDisplayName(displayName.trim());users.insert(u);return u;}
    public String createSession(Long userId){String token=UUID.randomUUID()+"."+UUID.randomUUID();sessions.insert(hash(token),userId,java.time.LocalDateTime.now().plusDays(30));return token;}
    public Long requireUser(String token){if(token==null||token.isBlank())throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"请先登录");Long id=sessions.findUserId(hash(token));if(id==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"登录已失效，请重新登录");return id;}
    public void logout(String token){if(token!=null&&!token.isBlank())sessions.delete(hash(token));}
    private String hash(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
}
