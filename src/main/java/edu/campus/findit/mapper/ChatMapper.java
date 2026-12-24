package edu.campus.findit.mapper;
import edu.campus.findit.entity.ChatConversation;
import edu.campus.findit.entity.ChatMessage;
import java.util.List;
import org.apache.ibatis.annotations.Param;
public interface ChatMapper {
    List<ChatConversation> list(@Param("userId") Long userId);
    ChatConversation find(@Param("id") Long id,@Param("userId") Long userId);
    ChatConversation findForPost(@Param("postId") Long postId,@Param("visitorUserId") Long visitorUserId);
    int create(ChatConversation conversation);
    List<ChatMessage> messages(@Param("conversationId") Long conversationId,@Param("afterId") Long afterId);
    int send(ChatMessage message);
    int touch(@Param("id") Long id);
    int markRead(@Param("conversationId") Long conversationId,@Param("userId") Long userId);
}
