package com.hxf.mcp.security.mapper;

import com.hxf.mcp.security.entity.TokenStats;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

/**
 * Token 统计 Mapper
 */
@Mapper
public interface TokenStatsMapper {

    /**
     * 插入 Token 统计
     */
    @Insert("INSERT INTO mm_mcp_token_stats (token_id, user_id, app_id, stat_date, total_requests, " +
            "success_requests, failed_requests, total_duration_ms, total_response_size, peak_qps) " +
            "VALUES (#{tokenId}, #{userId}, #{appId}, #{statDate}, #{totalRequests}, #{successRequests}, " +
            "#{failedRequests}, #{totalDurationMs}, #{totalResponseSize}, #{peakQps}) " +
            "ON DUPLICATE KEY UPDATE " +
            "total_requests = total_requests + #{totalRequests}, " +
            "success_requests = success_requests + #{successRequests}, " +
            "failed_requests = failed_requests + #{failedRequests}, " +
            "total_duration_ms = total_duration_ms + #{totalDurationMs}, " +
            "total_response_size = total_response_size + #{totalResponseSize}, " +
            "peak_qps = GREATEST(peak_qps, #{peakQps})")
    int insertOrUpdate(TokenStats stats);

    /**
     * 根据 Token ID 和日期查询统计
     */
    @Select("SELECT * FROM mm_mcp_token_stats WHERE token_id = #{tokenId} AND stat_date = #{statDate}")
    TokenStats selectByTokenIdAndDate(@Param("tokenId") String tokenId, @Param("statDate") LocalDate statDate);

    /**
     * 根据 Token ID 查询最近 N 天的统计
     */
    @Select("SELECT * FROM mm_mcp_token_stats WHERE token_id = #{tokenId} AND stat_date >= #{startDate} " +
            "ORDER BY stat_date DESC")
    List<TokenStats> selectRecentStats(@Param("tokenId") String tokenId, @Param("startDate") LocalDate startDate);

    /**
     * 根据用户 ID 查询统计
     */
    @Select("SELECT * FROM mm_mcp_token_stats WHERE user_id = #{userId} AND stat_date >= #{startDate} " +
            "ORDER BY stat_date DESC")
    List<TokenStats> selectByUserId(@Param("userId") String userId, @Param("startDate") LocalDate startDate);

    /**
     * 更新统计峰值 QPS
     */
    @Update("UPDATE mm_mcp_token_stats SET peak_qps = #{peakQps} WHERE token_id = #{tokenId} AND stat_date = #{statDate}")
    int updatePeakQps(@Param("tokenId") String tokenId, @Param("statDate") LocalDate statDate, @Param("peakQps") Integer peakQps);
}
