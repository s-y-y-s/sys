package edu.campus.findit.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class FindPost {
    private Long id; private Long userId; private String postType; private String title;
    private String category; private String color; private String campus; private String building; private String location; private LocalDate eventDate;
    private String description; private String photoPath; private String contact; private String status; private String publisherName; private LocalDateTime createdAt;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
    public String getPostType(){return postType;} public void setPostType(String v){postType=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getColor(){return color;} public void setColor(String v){color=v;}
    public String getCampus(){return campus;} public void setCampus(String v){campus=v;}
    public String getBuilding(){return building;} public void setBuilding(String v){building=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public LocalDate getEventDate(){return eventDate;} public void setEventDate(LocalDate v){eventDate=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getPhotoPath(){return photoPath;} public void setPhotoPath(String v){photoPath=v;}
    @JsonIgnore public String getContact(){return contact;} public void setContact(String v){contact=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getPublisherName(){return publisherName;} public void setPublisherName(String v){publisherName=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
