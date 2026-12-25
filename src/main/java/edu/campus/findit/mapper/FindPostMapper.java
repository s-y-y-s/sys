package edu.campus.findit.mapper;

import edu.campus.findit.entity.FindPost;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

public interface FindPostMapper {
    List<FindPost> findAll(@Param("type") String type,@Param("category") String category,@Param("status") String status,
      @Param("userId") Long userId,@Param("campus") String campus,@Param("building") String building,
      @Param("dateFrom") java.time.LocalDate dateFrom,@Param("dateTo") java.time.LocalDate dateTo);
    List<Map<String,String>> filterOptions();
    FindPost findById(@Param("id") Long id);
    FindPost findByIdForOwner(@Param("id") Long id,@Param("userId") Long userId);
    int insert(FindPost post);
    int update(FindPost post);
    int updateStatus(@Param("id") Long id,@Param("userId") Long userId,@Param("status") String status);
    int delete(@Param("id") Long id,@Param("userId") Long userId);
}
