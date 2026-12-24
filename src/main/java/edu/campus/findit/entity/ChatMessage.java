package edu.campus.findit.entity;

import java.time.LocalDateTime;

public class ChatMessage {
    private Long id; private Long conversationId; private Long senderUserId; private String senderName;
    private String content; private Boolean read; private LocalDateTime createdAt;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Long getConversationId(){return conversationId;} public void setConversationId(Long v){conversationId=v;}
    public Long getSenderUserId(){return senderUserId;} public void setSenderUserId(Long v){senderUserId=v;}
    public String getSenderName(){return senderName;} public void setSenderName(String v){senderName=v;}
    public String getContent(){return content;} public void setContent(String v){content=v;}
    public Boolean getRead(){return read;} public void setRead(Boolean v){read=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
