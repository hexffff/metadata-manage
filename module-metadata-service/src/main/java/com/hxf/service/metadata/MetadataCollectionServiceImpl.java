package com.hxf.service.metadata;

import com.hxf.api.dto.datasource.DatasourceResponse;
import com.hxf.api.dto.metadata.MetadataCollectRequest;
import com.hxf.api.dto.metadata.MetadataCollectionResponse;
import com.hxf.api.dto.metadata.MetadataQueryRequest;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.lib.db.metamodel.Table;
import com.hxf.service.datasource.DatasourceService;
import com.hxf.service.exception.BadRequestException;
import com.hxf.service.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class MetadataCollectionServiceImpl implements MetadataCollectionService {

    private final LiveMetadataExplorer liveMetadataExplorer;
    private final MetadataSnapshotStore metadataSnapshotStore;
    private final DatasourceService datasourceService;

    public MetadataCollectionServiceImpl(LiveMetadataExplorer liveMetadataExplorer,
                                         MetadataSnapshotStore metadataSnapshotStore,
                                         DatasourceService datasourceService) {
        this.liveMetadataExplorer = liveMetadataExplorer;
        this.metadataSnapshotStore = metadataSnapshotStore;
        this.datasourceService = datasourceService;
    }

    @Override
    public List<MetadataCollectionResponse> listCollections() {
        return metadataSnapshotStore.listCollections();
    }

    @Override
    public List<Schema> listSourceSchemas(String datasourceId) {
        if (!StringUtils.hasText(datasourceId)) {
            throw new BadRequestException("采集管理必须先选择数据源");
        }
        return liveMetadataExplorer.getSchemas(datasourceId);
    }

    @Override
    public MetadataCollectionResponse collect(MetadataCollectRequest request) {
        if (request == null || !StringUtils.hasText(request.getDatasourceId())) {
            throw new BadRequestException("采集请求必须提供 datasourceId");
        }
        DatasourceResponse datasource = datasourceService.get(request.getDatasourceId());
        MetadataQueryRequest queryRequest = new MetadataQueryRequest();
        queryRequest.setDatasourceId(datasource.getId());
        queryRequest.setSchemaName(normalizeSchemaName(request.getSchemaName()));
        queryRequest.setInclude("columns,primaryKeys,foreignKeys,indexes");
        LocalDateTime collectedAt = LocalDateTime.now();
        try {
            List<Table> tables = liveMetadataExplorer.getTables(queryRequest);
            metadataSnapshotStore.replaceSnapshots(datasource, queryRequest.getSchemaName(), tables, collectedAt);
            MetadataCollectionResponse response = buildResponse(datasource, queryRequest.getSchemaName(), "SUCCESS",
                    tables.size(), "采集完成", collectedAt);
            metadataSnapshotStore.recordCollection(response);
            return response;
        } catch (RuntimeException ex) {
            MetadataCollectionResponse response = buildResponse(datasource, queryRequest.getSchemaName(), "FAILED",
                    0, ex.getMessage(), collectedAt);
            metadataSnapshotStore.recordCollection(response);
            if (ex instanceof ServiceException) {
                throw ex;
            }
            throw new BadRequestException(ex.getMessage());
        }
    }

    private MetadataCollectionResponse buildResponse(DatasourceResponse datasource,
                                                     String schemaName,
                                                     String status,
                                                     int tableCount,
                                                     String message,
                                                     LocalDateTime collectedAt) {
        MetadataCollectionResponse response = new MetadataCollectionResponse();
        response.setId(UUID.randomUUID().toString().replace("-", ""));
        response.setDatasourceId(datasource.getId());
        response.setDatasourceName(datasource.getName());
        response.setDbType(datasource.getDbType());
        response.setSchemaName(schemaName);
        response.setStatus(status);
        response.setTableCount(tableCount);
        response.setMessage(message);
        response.setCollectedAt(collectedAt);
        return response;
    }

    private String normalizeSchemaName(String schemaName) {
        return StringUtils.hasText(schemaName) ? schemaName.trim() : "";
    }
}
