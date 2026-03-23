package com.hxf.service.controller;

import com.hxf.api.MetadataCollectionApi;
import com.hxf.api.dto.common.ApiResponse;
import com.hxf.api.dto.metadata.MetadataCollectRequest;
import com.hxf.api.dto.metadata.MetadataCollectionResponse;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.service.metadata.MetadataCollectionService;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MetadataCollectionController implements MetadataCollectionApi {

    private final MetadataCollectionService metadataCollectionService;

    public MetadataCollectionController(MetadataCollectionService metadataCollectionService) {
        this.metadataCollectionService = metadataCollectionService;
    }

    @Override
    public ApiResponse<List<MetadataCollectionResponse>> listCollections() {
        return ApiResponse.success(metadataCollectionService.listCollections());
    }

    @Override
    public ApiResponse<List<Schema>> listSourceSchemas(String datasourceId) {
        return ApiResponse.success(metadataCollectionService.listSourceSchemas(datasourceId));
    }

    @Override
    public ApiResponse<MetadataCollectionResponse> collect(MetadataCollectRequest request) {
        return ApiResponse.success(metadataCollectionService.collect(request));
    }
}
