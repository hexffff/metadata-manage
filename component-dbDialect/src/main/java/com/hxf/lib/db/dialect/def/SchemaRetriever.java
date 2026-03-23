package com.hxf.lib.db.dialect.def;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hxf.lib.core.exception.UuException;
import com.hxf.lib.db.dialect.DBServices;
import com.hxf.lib.db.dialect.MetaDialect;
import com.hxf.lib.db.metamodel.Schema;
import com.hxf.lib.db.metamodel.UuDBException;
import com.hxf.lib.db.util.MetadataResultSet;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;


final class SchemaRetriever extends AbstractRetriever {

    private static final Log LOGGER = LogFactory.getLog(SchemaRetriever.class.getName());
    private final boolean supportsCatalog;
    private final boolean supportsSchema;

    public SchemaRetriever(final Connection connection) throws UuException {
        super(connection);
        MetaDialect metaDialect = DBServices.instance().lookup(connection, MetaDialect.class);
        supportsCatalog = metaDialect.supportCatalog();
        supportsSchema = metaDialect.supportSchema();
    }

    private Set<String> retrieveAllCatalogs() throws UuException {
        final Set<String> catalogNames = new HashSet<String>();

        if (supportsCatalog) {
            try {
                final List<String> metaDataCatalogNames = readResultsVector(getMetaData().getCatalogs());
                for (final String catalogName : metaDataCatalogNames) {
                    catalogNames.add(quoted(catalogName));
                }
            } catch (final SQLException e) {
                LOGGER.error(e.getMessage(), e);
            }
            LOGGER.error("Retrieved catalogs:"+ catalogNames);
        }

        return catalogNames;
    }

    public Collection<Schema> retrieveAllSchemas(final long retrieveRule) throws UuException {
        final Set<Schema> schemaRefs = new HashSet<Schema>();
        final Set<String> allCatalogNames = retrieveAllCatalogs();
        if (supportsSchema) {
            MetadataResultSet results = null;
            try {
                results = new MetadataResultSet(getMetaData().getSchemas());
                while (results.next()) {
                    final String catalogName;
                    if (supportsCatalog) {
                        catalogName = quoted(results.getString("TABLE_CATALOG"));
                    } else {
                        catalogName = null;
                    }
                    final String schemaName = quoted(results.getString("TABLE_SCHEM"));
                    LOGGER.info(String.format("Retrieving schema: %s --> %s",
                            catalogName,
                            schemaName));
                    if (catalogName == null) {
                        if (allCatalogNames.isEmpty()) {
                            schemaRefs.add(new Schema(null, schemaName));
                        } else {
                            for (final String expectedCatalogName : allCatalogNames) {
                                schemaRefs.add(new Schema(expectedCatalogName, schemaName));
                            }
                        }
                    } else {
                        schemaRefs.add(new Schema(catalogName, schemaName));
                    }
                }
            } catch (final SQLException ex) {
                throw new UuDBException(ex, "");
            } finally {
                try {
                	if(results != null)
                		results.close();
                } catch (SQLException ex) {
                }
            }
        } else {
            for (final String catalogName : allCatalogNames) {
                LOGGER.info(String.format("Retrieving schema: %s --> %s", catalogName, null));
                schemaRefs.add(new Schema(catalogName, null));
            }
        }

        return schemaRefs;
    }
}
