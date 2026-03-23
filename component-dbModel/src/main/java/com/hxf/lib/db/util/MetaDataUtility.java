package com.hxf.lib.db.util;

import com.hxf.lib.db.metamodel.Column;

public final class MetaDataUtility {

    public enum Connectivity {

        OneToOne,
        OneToMany;
    }

    public static Connectivity getConnectivity(final Column fkColumn) {
        if (fkColumn == null) {
            return null;
        }
        if (fkColumn.isPartOfPrimaryKey() || fkColumn.isPartOfUniqueIndex()) {
            return Connectivity.OneToOne;
        } else {
            return Connectivity.OneToMany;
        }
    }

    private MetaDataUtility() {
        // Prevent instantiation
    }
}
