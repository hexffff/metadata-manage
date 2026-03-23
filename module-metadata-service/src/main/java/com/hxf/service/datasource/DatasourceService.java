package com.hxf.service.datasource;

import com.hxf.api.dto.datasource.DatasourceCreateRequest;
import com.hxf.api.dto.datasource.DatasourceResponse;
import com.hxf.api.dto.datasource.DatasourceTestResponse;
import com.hxf.api.dto.datasource.DatasourceUpdateRequest;
import com.hxf.lib.db.constants.DatabaseType;

import javax.sql.DataSource;
import java.util.List;

public interface DatasourceService {

    DatasourceResponse create(DatasourceCreateRequest request);

    List<DatasourceResponse> list();

    DatasourceResponse get(String id);

    DatasourceResponse update(String id, DatasourceUpdateRequest request);

    void delete(String id);

    DatasourceTestResponse test(String id);

    DataSource resolveDataSource(String datasourceId);

    DatabaseType resolveDatabaseType(String datasourceId, String explicitDatabaseType);
}
