package com.hxf.lib.db.metamodel;

import java.util.ArrayList;
import java.util.Collection;

/**
 * 数据库列模型,描述列基本信息
 *
 * @author changzhu.lu  <changzhu.lu@audaque.com>
 */

public class Column extends AbstractColumn<Table> {

    private static final long serialVersionUID = 3834591019449528633L;
    private String defaultValue;
    private boolean isPartOfPrimaryKey;
    private boolean isPartOfUniqueIndex;
    private Column referencedColumn;
    private final NamedObjectList<Privilege<Column>> privileges = new NamedObjectList<Privilege<Column>>();
    private String columnFamily;

    public Column(final Table parent, final String name) {
        super(parent, name);
    }

    public Column() {

    }

    public Collection<ForeignKeyColumnReference> getForeignKeyColumnReferences() {
        if (this.getParent() != null) {
            return this.getParent().getForeignKeyReferencess(this);
        } else {
            return null;
        }
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public Privilege<Column> getPrivilege(final String name) {
        return privileges.lookup(this, name);
    }

    public Collection<Privilege<Column>> getPrivileges() {
        return new ArrayList<Privilege<Column>>(privileges.values());
    }

    public Column getReferencedColumn() {
        return referencedColumn;
    }

    public boolean isPartOfForeignKey() {
        return referencedColumn != null;
    }

    public boolean isPartOfPrimaryKey() {
        return isPartOfPrimaryKey;
    }

    public boolean isPartOfUniqueIndex() {
        return isPartOfUniqueIndex;
    }

    public boolean getIsPartOfUniqueIndex() {
        return isPartOfUniqueIndex;
    }

    public void addPrivilege(final Privilege<Column> privilege) {
        privileges.add(privilege);
    }

    public void setDefaultValue(final String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public boolean getIsPartOfPrimaryKey() {
        return isPartOfPrimaryKey;
    }

    public void setPartOfPrimaryKey(final boolean partOfPrimaryKey) {
        isPartOfPrimaryKey = partOfPrimaryKey;
    }

    public void setPartOfUniqueIndex(final boolean partOfUniqueIndex) {
        isPartOfUniqueIndex = partOfUniqueIndex;
    }

    public void setReferencedColumn(final Column referencedColumn) {
        this.referencedColumn = referencedColumn;
    }

    public String getColumnFamily() {
        return columnFamily;
    }

    public void setColumnFamily(String columnFamily) {
        this.columnFamily = columnFamily;
    }
}
