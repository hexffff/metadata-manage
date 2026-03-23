package com.hxf.lib.db.constants;

import com.hxf.lib.db.metamodel.Schema;

/**
 * Represents a database object.
 */
public interface DatabaseObject extends NamedObject {

    Schema getSchema();
}
