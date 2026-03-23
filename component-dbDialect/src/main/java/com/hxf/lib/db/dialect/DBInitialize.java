package com.hxf.lib.db.dialect;


import com.hxf.lib.db.metamodel.UuDBException;

import java.sql.Connection;

/**
 *
 * @author yd
 */
public interface DBInitialize {

    void initialize(Connection connection) throws UuDBException;
}
