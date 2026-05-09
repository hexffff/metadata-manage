package com.hxf.chat.rag;

import com.hxf.chat.rag.RagRetriever;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 元数据快照 RAG 检索器。
 * <p>
 * 实现 {@link RagRetriever} 接口，从 mm_metadata_snapshot 表中检索相关表信息。
 */
@Component
public class MetadataSnapshotRagRetriever implements RagRetriever {
    private static final String QUERY_SQL = "SELECT datasource_name, schema_name, table_name, table_remark, " +
            "column_count, primary_key_count, foreign_key_count " +
            "FROM mm_metadata_snapshot " +
            "WHERE table_name LIKE ? OR table_remark LIKE ? OR table_json LIKE ? " +
            "ORDER BY updated_at DESC LIMIT ?";
    
    private static final int MAX_TOP_K = 20;
    private static final int MIN_TOP_K = 1;
    
    private final JdbcTemplate jdbcTemplate;

    public MetadataSnapshotRagRetriever(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public RagRetriever.RagResult retrieve(String question, int topK) {
        String keyword = buildKeyword(question);
        String likePattern = "%" + keyword + "%";
        int limit = calculateLimit(topK);

        Set<String> referenceSet = new LinkedHashSet<>();
        StringBuilder contextBuilder = new StringBuilder();

        this.jdbcTemplate.query(QUERY_SQL, rs -> {
            String datasourceName = rs.getString("datasource_name");
            String schemaName = rs.getString("schema_name");
            String tableName = rs.getString("table_name");

            String reference = buildReference(datasourceName, schemaName, tableName);
            referenceSet.add(reference);

            appendTableInfo(contextBuilder, rs, datasourceName, schemaName, tableName);
        }, likePattern, likePattern, likePattern, limit);

        return new RagRetriever.RagResult(
                contextBuilder.toString().trim(),
                new ArrayList<>(referenceSet));
    }

    private String buildKeyword(String question) {
        if (question == null || question.isBlank()) {
            return "";
        }
        
        String trimmedQuestion = question.trim();
        String[] words = trimmedQuestion.split("\\s+");
        
        for (String word : words) {
            if (word.length() >= 2) {
                return word;
            }
        }
        
        return trimmedQuestion;
    }

    private int calculateLimit(int topK) {
        if (topK < MIN_TOP_K) {
            return MIN_TOP_K;
        }
        if (topK > MAX_TOP_K) {
            return MAX_TOP_K;
        }
        return topK;
    }

    private String buildReference(String datasourceName, String schemaName, String tableName) {
        StringBuilder refBuilder = new StringBuilder();
        
        // 保持与原始代码完全一致的逻辑
        if (datasourceName != null) {
            refBuilder.append(datasourceName).append("/");
        }
        
        String schema = (schemaName == null || schemaName.isBlank()) ? "default" : schemaName;
        refBuilder.append(schema).append(".").append(tableName);
        
        return refBuilder.toString();
    }

    private void appendTableInfo(StringBuilder builder, java.sql.ResultSet rs, 
                                 String datasourceName, String schemaName, String tableName) throws java.sql.SQLException {
        builder.append("- 表: ").append(tableName)
               .append(" | 数据源: ").append(datasourceName)
               .append(" | Schema: ").append(schemaName)
               .append(" | 字段数: ").append(rs.getInt("column_count"))
               .append(" | 主键数: ").append(rs.getInt("primary_key_count"))
               .append(" | 外键数: ").append(rs.getInt("foreign_key_count"))
               .append(" | 备注: ").append(nullToEmpty(rs.getString("table_remark")))
               .append("\n");
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

}
