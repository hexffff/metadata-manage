package com.hxf.api.dto.metadata;

/**
 * 元数据查询请求。
 * <p>
 * 支持通过 {@link #mode} 字段指定查询模式：
 * <ul>
 *   <li>{@code snapshot}（默认）：从已采集的快照查询</li>
 *   <li>{@code live}：从数据源实时查询</li>
 * </ul>
 */
public class MetadataQueryRequest {

    private String datasourceId;
    private String schemaName;
    private String include;
    private String keyword;
    private String mode;  // "snapshot" 或 "live"，字符串类型便于 Spring MVC 绑定

    public String getDatasourceId() {
        return datasourceId;
    }

    public void setDatasourceId(String datasourceId) {
        this.datasourceId = datasourceId;
    }

    public String getSchemaName() {
        return schemaName;
    }

    public void setSchemaName(String schemaName) {
        this.schemaName = schemaName;
    }

    public String getInclude() {
        return include;
    }

    public void setInclude(String include) {
        this.include = include;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    /**
     * 查询模式：{@code snapshot}（默认）或 {@code live}。
     * <p>
     * 返回 {@link MetadataMode} 枚举，便于 Service 层使用。
     */
    public MetadataMode getMode() {
        return MetadataMode.fromString(mode);
    }

    /**
     * 设置查询模式（字符串形式，便于 Spring MVC 绑定）。
     */
    public void setMode(String mode) {
        this.mode = mode;
    }
}
