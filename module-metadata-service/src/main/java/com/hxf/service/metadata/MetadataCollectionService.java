package com.hxf.service.metadata;

import com.hxf.api.dto.metadata.MetadataCollectRequest;
import com.hxf.api.dto.metadata.MetadataCollectionResponse;
import com.hxf.lib.db.metamodel.Schema;

import java.util.List;

public interface MetadataCollectionService {

    List<MetadataCollectionResponse> listCollections();

    List<Schema> listSourceSchemas(String datasourceId);

    MetadataCollectionResponse collect(MetadataCollectRequest request);
}
