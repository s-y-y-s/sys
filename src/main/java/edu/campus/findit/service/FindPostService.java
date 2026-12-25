package edu.campus.findit.service;

import edu.campus.findit.entity.FindPost;
import edu.campus.findit.mapper.FindPostMapper;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class FindPostService {
    private final FindPostMapper mapper;
    public FindPostService(FindPostMapper mapper){this.mapper=mapper;}
    public List<FindPost> list(String type,String category,String status,Long userId,String campus,String building,java.time.LocalDate dateFrom,java.time.LocalDate dateTo){return mapper.findAll(type,category,status,userId,campus,building,dateFrom,dateTo);}
    public List<java.util.Map<String,String>> filterOptions(){return mapper.filterOptions();}
    public FindPost create(FindPost post){post.setStatus("OPEN");mapper.insert(post);return post;}
    public FindPost find(Long id){return mapper.findById(id);}
    public FindPost findForOwner(Long id,Long userId){return mapper.findByIdForOwner(id,userId);}
    public boolean update(FindPost post){return mapper.update(post)>0;}
    public boolean setStatus(Long id,Long userId,String status){return mapper.updateStatus(id,userId,status)>0;}
    public boolean delete(Long id,Long userId){return mapper.delete(id,userId)>0;}

    public List<Map<String,Object>> matches(FindPost source){
        if(source==null || !"OPEN".equals(source.getStatus()))return List.of();
        String opposite="LOST".equals(source.getPostType())?"FOUND":"LOST";
        List<FindPost> candidates=mapper.findAll(opposite,null,"OPEN",null,null,null,null,null);
        List<Map<String,Object>> ranked=new ArrayList<>();
        for(FindPost candidate:candidates){
            int score=0;List<String> reasons=new ArrayList<>();
            if(eq(source.getCategory(),candidate.getCategory())){score+=40;reasons.add("物品类别相同");}
            if(eq(source.getColor(),candidate.getColor())){score+=25;reasons.add("颜色相同");}
            if(locationRelated(source.getLocation(),candidate.getLocation())){score+=20;reasons.add("地点相近或描述有重合");}
            long days=Math.abs(ChronoUnit.DAYS.between(source.getEventDate(),candidate.getEventDate()));
            if(days==0){score+=15;reasons.add("发生日期相同");}else if(days==1){score+=11;reasons.add("发生日期相差 1 天");}else if(days<=3){score+=6;reasons.add("发生日期接近");}
            if(score>=40){Map<String,Object> row=new LinkedHashMap<>();row.put("post",candidate);row.put("score",score);row.put("reasons",reasons);ranked.add(row);}
        }
        ranked.sort((a,b)->Integer.compare((Integer)b.get("score"),(Integer)a.get("score")));
        return ranked.stream().limit(5).toList();
    }
    private boolean eq(String a,String b){return a!=null&&b!=null&&!a.isBlank()&&a.trim().equalsIgnoreCase(b.trim());}
    private boolean locationRelated(String a,String b){
        if(a==null||b==null)return false;String x=a.trim().toLowerCase(),y=b.trim().toLowerCase();
        if(x.contains(y)||y.contains(x))return true;
        Set<String> tokens=new HashSet<>();for(String token:x.split("[\\s，,、/区楼层馆门]+"))if(token.length()>1)tokens.add(token);
        for(String token:y.split("[\\s，,、/区楼层馆门]+"))if(token.length()>1&&tokens.contains(token))return true;
        return false;
    }
}
