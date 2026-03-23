package com.hxf.api.dto.sql;

import com.hxf.lib.db.metamodel.Table;

import java.util.List;

public class InsertSqlRequest extends BaseSqlRequest {

    private Table table;
    private List<String> columnNames;
    private String batchSelectSql;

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

    public String getBatchSelectSql() {
        return batchSelectSql;
    }

    public void setBatchSelectSql(String batchSelectSql) {
        this.batchSelectSql = batchSelectSql;
    }
}
