package edu.campus.findit.entity;

import java.time.LocalDateTime;

public class ChatConversation {
    private Long id; private Long postId; private Long visitorUserId; private Long ownerUserId;
    private String postTitle; private Long peerUserId; private String peerName; private String lastMessage;
    private Integer unreadCount; private LocalDateTime updatedAt;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Long getPostId(){return postId;} public void setPostId(Long v){postId=v;}
    public Long getVisitorUserId(){return visitorUserId;} public void setVisitorUserId(Long v){visitorUserId=v;}
    public Long getOwnerUserId(){return ownerUserId;} public void setOwnerUserId(Long v){ownerUserId=v;}
    public String getPostTitle(){return postTitle;} public void setPostTitle(String v){postTitle=v;}
    public Long getPeerUserId(){return peerUserId;} public void setPeerUserId(Long v){peerUserId=v;}
    public String getPeerName(){return peerName;} public void setPeerName(String v){peerName=v;}
    public String getLastMessage(){return lastMessage;} public void setLastMessage(String v){lastMessage=v;}
    public Integer getUnreadCount(){return unreadCount;} public void setUnreadCount(Integer v){unreadCount=v;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
}
