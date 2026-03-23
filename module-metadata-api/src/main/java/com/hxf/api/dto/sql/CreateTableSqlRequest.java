package com.hxf.api.dto.sql;

import com.hxf.lib.db.metamodel.Table;

public class CreateTableSqlRequest extends BaseSqlRequest {

    private Table table;

    public Table getTable() {
        return table;
    }

    public void setTable(Table table) {
        this.table = table;
    }
}
