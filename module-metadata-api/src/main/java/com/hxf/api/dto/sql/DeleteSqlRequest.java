package com.hxf.api.dto.sql;

import com.hxf.lib.db.metamodel.Table;

import java.util.List;

public class DeleteSqlRequest extends BaseSqlRequest {

    private Table table;
    private List<String> columnNames;
    private String where;

    public Table getTable() {
        return table;
    }

    public void setTable(Table table) {
        this.table = table;
    }

    public List<String> getColumnNames() {
        return columnNames;
    }

    public void setColumnNames(List<String> columnNames) {
        this.columnNames = columnNames;
    }

    public String getWhere() {
        return where;
    }

    public void setWhere(String where) {
        this.where = where;
    }
}
