package com.hxf.lib.db.metamodel;

import com.hxf.lib.db.constants.DatabaseObject;

public final class Synonym extends AbstractDatabaseObject {

    private static final long serialVersionUID = -5980593047288755771L;
    private DatabaseObject referencedObject;

    public Synonym(final Schema schema, final String name) {
        super(schema, name);
    }
    public Synonym(){

    }
    public DatabaseObject getReferencedObject() {
        return referencedObject;
    }

    public void setReferencedObject(final DatabaseObject referencedObject) {
        if (referencedObject == null) {
            throw new IllegalArgumentException("Referenced object not provided");
        }
        this.referencedObject = referencedObject;
    }
}
