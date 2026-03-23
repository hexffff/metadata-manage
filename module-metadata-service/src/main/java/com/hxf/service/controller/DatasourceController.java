package com.hxf.service.controller;

import com.hxf.api.DatasourceApi;
import com.hxf.api.dto.common.ApiResponse;
import com.hxf.api.dto.datasource.DatasourceCreateRequest;
import com.hxf.api.dto.datasource.DatasourceResponse;
import com.hxf.api.dto.datasource.DatasourceTestResponse;
import com.hxf.api.dto.datasource.DatasourceUpdateRequest;
import com.hxf.service.datasource.DatasourceService;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DatasourceController implements DatasourceApi {

    private final DatasourceService datasourceService;

    public DatasourceController(DatasourceService datasourceService) {
        this.datasourceService = datasourceService;
    }

    @Override
    public ApiResponse<DatasourceResponse> createDatasource(DatasourceCreateRequest request) {
        return ApiResponse.success(datasourceService.create(request));
    }

    @Override
    public ApiResponse<List<DatasourceResponse>> listDatasources() {
        return ApiResponse.success(datasourceService.list());
    }

    @Override
    public ApiResponse<DatasourceResponse> getDatasource(String id) {
        return ApiResponse.success(datasourceService.get(id));
    }

    @Override
    public ApiResponse<DatasourceResponse> updateDatasource(String id, DatasourceUpdateRequest request) {
        return ApiResponse.success(datasourceService.update(id, request));
    }

    @Override
    public ApiResponse<Void> deleteDatasource(String id) {
        datasourceService.delete(id);
        return ApiResponse.<Void>success("删除成功", null);
    }


    @Override
    public ApiResponse<DatasourceTestResponse> testDatasource(String id) {
        return ApiResponse.success(datasourceService.test(id));
    }
}
