package com.hxf.lib.db.metamodel;

import com.hxf.lib.db.util.DirectedGraph;
import com.hxf.lib.db.util.GraphException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.ArrayList;
import java.util.List;

public final class TablesGraph extends DirectedGraph<Table> {

    private static final Log LOGGER = LogFactory.getLog(TablesGraph.class.getName());

    public TablesGraph(final NamedObjectList<Table> tables) {
        if (tables == null) {
            return;
        }
        for (final Table table : tables) {
            addVertex(table);
            for (final ForeignKey foreignKey : table.getForeignKeys()) {
                for (final ForeignKeyColumnReference columnReference : foreignKey.getColumnReferences()) {
                    addDirectedEdge((Table) columnReference.getPrimaryKeyColumn().getParent(), (Table) columnReference.getForeignKeyColumn().getParent());
                }
            }
        }
    }

    /**
     * Set the sort order for tables and views.
     */
    public void setTablesSortIndices() {
        try {
            final List<Table> sortedTables = topologicalSort();
            final List<View> sortedViews = new ArrayList<View>();
            int sortIndex = 0;
            for (final Table table : sortedTables) {
                if (table instanceof View) {
                    sortedViews.add((View) table);
                } else {
                    table.setSortIndex(sortIndex);
                    sortIndex++;
                }
            }
            for (final View view : sortedViews) {
                view.setSortIndex(sortIndex);
                sortIndex++;
            }
        } catch (final GraphException e) {
            LOGGER.error(e.getMessage());
        }
    }
}
