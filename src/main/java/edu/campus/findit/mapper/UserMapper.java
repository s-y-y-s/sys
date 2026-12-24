package edu.campus.findit.mapper;
import edu.campus.findit.entity.AppUser;
import org.apache.ibatis.annotations.Param;
public interface UserMapper {
    AppUser findByUsername(@Param("username") String username);
    AppUser findById(@Param("id") Long id);
    int insert(AppUser user);
}
