package edu.campus.findit.mapper;

import org.apache.ibatis.annotations.Param;

public interface SessionMapper {
    int insert(@Param("tokenHash") String tokenHash,@Param("userId") Long userId,@Param("expiresAt") java.time.LocalDateTime expiresAt);
    Long findUserId(@Param("tokenHash") String tokenHash);
    int delete(@Param("tokenHash") String tokenHash);
}
