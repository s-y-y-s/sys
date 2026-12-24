package edu.campus.findit.service;

import edu.campus.findit.entity.*;
import edu.campus.findit.mapper.ChatMapper;
import edu.campus.findit.mapper.FindPostMapper;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChatService {
    private final ChatMapper chat; private final FindPostMapper posts;
    public ChatService(ChatMapper chat,FindPostMapper posts){this.chat=chat;this.posts=posts;}
    public List<ChatConversation> list(Long user){return chat.list(user);}
    public ChatConversation require(Long id,Long user){ChatConversation c=chat.find(id,user);if(c==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"会话不存在或无权查看");return c;}
    public ChatConversation start(Long postId,Long user){
        FindPost p=posts.findById(postId);if(p==null)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"帖子不存在");
        if(user.equals(p.getUserId()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"这是你自己的帖子，请在消息中心等待他人联系");
        ChatConversation c=chat.findForPost(postId,user);
        if(c==null){c=new ChatConversation();c.setPostId(postId);c.setPostTitle(p.getTitle());c.setOwnerUserId(p.getUserId());c.setVisitorUserId(user);try{chat.create(c);}catch(DuplicateKeyException e){c=chat.findForPost(postId,user);}}
        return require(c.getId(),user);
    }
    @Transactional public List<ChatMessage> messages(Long id,Long user,Long after){require(id,user);chat.markRead(id,user);return chat.messages(id,after);}
    @Transactional public ChatMessage send(Long id,Long user,String content){require(id,user);String text=content==null?"":content.trim();if(text.isEmpty()||text.length()>1000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"消息须为 1–1000 个字符");ChatMessage m=new ChatMessage();m.setConversationId(id);m.setSenderUserId(user);m.setContent(text);chat.send(m);chat.touch(id);return chat.messages(id,m.getId()-1).stream().findFirst().orElse(m);}
}
