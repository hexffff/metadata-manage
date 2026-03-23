package com.hxf.mcp.security.mapper;

import com.hxf.mcp.security.entity.AuditLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审计日志 Mapper
 */
@Mapper
public interface AuditLogMapper {

    /**
     * 插入审计日志
     */
    @Insert("INSERT INTO mm_mcp_audit_log (request_id, token_id, user_id, username, app_id, client_ip, " +
            "request_method, request_path, request_params, tool_name, tool_args, response_status, " +
            "response_size, error_message, request_time, response_time, duration_ms, user_agent) " +
            "VALUES (#{requestId}, #{tokenId}, #{userId}, #{username}, #{appId}, #{clientIp}, " +
            "#{requestMethod}, #{requestPath}, #{requestParams}, #{toolName}, #{toolArgs}, #{responseStatus}, " +
            "#{responseSize}, #{errorMessage}, #{requestTime}, #{responseTime}, #{durationMs}, #{userAgent})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AuditLog auditLog);

    /**
     * 根据 Token ID 查询审计日志
     */
    @Select("SELECT * FROM mm_mcp_audit_log WHERE token_id = #{tokenId} ORDER BY request_time DESC LIMIT #{limit}")
    List<AuditLog> selectByTokenId(@Param("tokenId") String tokenId, @Param("limit") int limit);

    /**
     * 根据用户 ID 查询审计日志
     */
    @Select("SELECT * FROM mm_mcp_audit_log WHERE user_id = #{userId} ORDER BY request_time DESC LIMIT #{limit}")
    List<AuditLog> selectByUserId(@Param("userId") String userId, @Param("limit") int limit);

    /**
     * 根据时间范围查询审计日志
     */
    @Select("SELECT * FROM mm_mcp_audit_log WHERE request_time >= #{startTime} AND request_time <= #{endTime} " +
            "ORDER BY request_time DESC LIMIT #{limit}")
    List<AuditLog> selectByTimeRange(@Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime,
                                     @Param("limit") int limit);

    /**
     * 根据工具名称查询审计日志
     */
    @Select("SELECT * FROM mm_mcp_audit_log WHERE tool_name = #{toolName} ORDER BY request_time DESC LIMIT #{limit}")
    List<AuditLog> selectByToolName(@Param("toolName") String toolName, @Param("limit") int limit);

    /**
     * 根据请求 ID 查询审计日志
     */
    @Select("SELECT * FROM mm_mcp_audit_log WHERE request_id = #{requestId}")
    AuditLog selectByRequestId(@Param("requestId") String requestId);
}
