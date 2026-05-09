package com.hxf.api.dto.metadata;

/**
 * 元数据查询模式。
 * <p>
 * 用于区分实时查询（live）和快照查询（snapshot）。
 */
public enum MetadataMode {

    /**
     * 快照模式：从已采集的元数据中查询（默认）。
     * <p>
     * 数据来源：{@code mm_metadata_snapshot} 表。
     */
    SNAPSHOT,

    /**
     * 实时模式：直接从数据源连接查询最新元数据。
     * <p>
     * 数据来源：数据库连接实时查询。
     * 注意：此模式需要数据库连接，性能可能较慢。
     */
    LIVE;

    /**
     * 从字符串解析 MetadataMode，默认 SNAPSHOT。
     */
    public static MetadataMode fromString(String mode) {
        if (mode == null) {
            return SNAPSHOT;
        }
        try {
            return valueOf(mode.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return SNAPSHOT;
        }
    }
}
