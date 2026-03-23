package com.hxf.mcp.security.mapper;

import com.hxf.mcp.security.entity.McpToken;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * MCP Token Mapper
 */
@Mapper
public interface McpTokenMapper {

    /**
     * 插入 Token
     */
    @Insert("INSERT INTO mm_mcp_token (id, token_hash, user_id, username, token_type, app_id, app_name, " +
            "status, permissions, rate_limit_config, qps_limit, daily_limit, issued_at, expires_at, created_by, metadata) " +
            "VALUES (#{id}, #{tokenHash}, #{userId}, #{username}, #{tokenType}, #{appId}, #{appName}, " +
            "#{status}, #{permissions}, #{rateLimitConfig}, #{qpsLimit}, #{dailyLimit}, #{issuedAt}, #{expiresAt}, #{createdBy}, #{metadata})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(McpToken token);

    /**
     * 根据 Token 哈希查询
     */
    @Select("SELECT * FROM mm_mcp_token WHERE token_hash = #{tokenHash}")
    McpToken selectByTokenHash(String tokenHash);

    /**
     * 根据 ID 查询
     */
    @Select("SELECT * FROM mm_mcp_token WHERE id = #{id}")
    McpToken selectById(String id);

    /**
     * 根据用户 ID 查询 Token 列表
     */
    @Select("SELECT * FROM mm_mcp_token WHERE user_id = #{userId} ORDER BY issued_at DESC")
    List<McpToken> selectByUserId(String userId);

    /**
     * 根据应用 ID 查询 Token 列表
     */
    @Select("SELECT * FROM mm_mcp_token WHERE app_id = #{appId} ORDER BY issued_at DESC")
    List<McpToken> selectByAppId(String appId);

    /**
     * 更新 Token（部分字段）
     */
    @Update("UPDATE mm_mcp_token SET last_used_at = #{lastUsedAt} WHERE id = #{id}")
    int updateLastUsedAt(@Param("id") String id, @Param("lastUsedAt") LocalDateTime lastUsedAt);

    /**
     * 更新 Token 状态
     */
    @Update("UPDATE mm_mcp_token SET status = #{status}, revoked_at = #{revokedAt}, revoke_reason = #{revokeReason} WHERE id = #{id}")
    int updateStatus(@Param("id") String id, @Param("status") String status,
                     @Param("revokedAt") LocalDateTime revokedAt, @Param("revokeReason") String revokeReason);

    /**
     * 更新 Token 过期时间
     */
    @Update("UPDATE mm_mcp_token SET expires_at = #{expiresAt} WHERE id = #{id}")
    int updateExpiresAt(@Param("id") String id, @Param("expiresAt") LocalDateTime expiresAt);

    /**
     * 删除 Token
     */
    @Delete("DELETE FROM mm_mcp_token WHERE id = #{id}")
    int deleteById(String id);

    /**
     * 查询过期的 Token
     */
    @Select("SELECT * FROM mm_mcp_token WHERE expires_at < NOW() AND status = 'active'")
    List<McpToken> selectExpiredTokens();
}
