package com.hxf.service.datasource;

import java.util.List;
import java.util.Optional;

/**
 * 数据源 Repository 接口
 * 封装 mm_datasource 表的数据库操作
 */
public interface DatasourceRepository {

    /**
     * 保存数据源（插入或更新）
     */
    ManagedDatasource save(ManagedDatasource datasource);

    /**
     * 根据 ID 查询数据源
     */
    Optional<ManagedDatasource> findById(String id);

    /**
     * 查询所有数据源
     */
    List<ManagedDatasource> findAll();

    /**
     * 删除数据源
     */
    void deleteById(String id);

    /**
     * 清空默认标志
     */
    void clearDefaultFlags();

    /**
     * 检查是否存在默认数据源
     */
    boolean hasAnyDefault();

    /**
     * 设置指定 ID 的数据源为默认
     */
    void setAsDefault(String id);

    /**
     * 刷新缓存 - 从数据库重新加载所有数据源
     */
    List<ManagedDatasource> refreshCache();
}
