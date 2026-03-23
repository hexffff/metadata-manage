package com.hxf.lib.db.dialect.util;

import org.apache.commons.dbutils.DbUtils;

import javax.sql.DataSource;
import java.sql.*;

public class ExecuteRunner {

    public static void execute(Connection conn, String sql) throws SQLException {
        if (conn == null) {
            throw new SQLException("Null connection");
        }

        if (sql == null) {
            throw new SQLException("Null SQL statement");
        }

        Statement stmt = null;

        try {
            stmt = conn.createStatement();
            stmt.execute(sql);
        } finally {
            DbUtils.closeQuietly(stmt);
        }
    }

    public static void execute(Connection conn, String sql, Object... params) throws SQLException {
        if (conn == null) {
            throw new SQLException("Null connection");
        }

        if (sql == null) {
            throw new SQLException("Null SQL statement");
        }

        PreparedStatement stmt = null;
        try {
            stmt = conn.prepareStatement(sql);

            int paramsCount = params == null ? 0 : params.length;
            int stmtCount = paramsCount;
            try {
                ParameterMetaData pmd = stmt.getParameterMetaData();
                stmtCount = pmd.getParameterCount();
            } catch (SQLException e) {
            }

            if (stmtCount != paramsCount) {
                throw new SQLException("Wrong number of parameters: expected "
                        + stmtCount + ", was given " + paramsCount);
            }
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    if (params[i] != null) {
                        stmt.setObject(i + 1, params[i]);
                    } else {
                        stmt.setNull(i + 1, Types.VARCHAR);
                    }
                }
            }
            stmt.execute(sql);
        } finally {
            DbUtils.closeQuietly(stmt);
        }
    }

    public static void execute(DataSource datasource, String sql, Object... params) throws SQLException {
        if (datasource == null) {
            throw new SQLException("Null datasource");
        }

        if (sql == null) {
            throw new SQLException("Null SQL statement");
        }

        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = datasource.getConnection();
            stmt = conn.prepareStatement(sql);

            int paramsCount = params == null ? 0 : params.length;
            int stmtCount = paramsCount;
            try {
                ParameterMetaData pmd = stmt.getParameterMetaData();
                stmtCount = pmd.getParameterCount();
            } catch (SQLException e) {
            }

            if (stmtCount != paramsCount) {
                throw new SQLException("Wrong number of parameters: expected "
                        + stmtCount + ", was given " + paramsCount);
            }
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    if (params[i] != null) {
                        stmt.setObject(i + 1, params[i]);
                    } else {
                        stmt.setNull(i + 1, Types.VARCHAR);
                    }
                }
            }
            stmt.execute(sql);
        } finally {
            DbUtils.closeQuietly(stmt);
            DbUtils.closeQuietly(conn);
        }
    }

    public static void execute(DataSource datasource, String sql) throws SQLException {
        if (datasource == null) {
            throw new SQLException("Null datasource");
        }

        if (sql == null) {
            throw new SQLException("Null SQL statement");
        }

        Connection conn = null;
        Statement stmt = null;
        try {
            conn = datasource.getConnection();
            stmt = conn.createStatement();
            stmt.execute(sql);
        } finally {
            DbUtils.closeQuietly(stmt);
            DbUtils.closeQuietly(conn);
        }
    }

    public static int executeDML(Connection conn, String sql, Object... params) throws SQLException {
        if (conn == null) {
            throw new SQLException("Null connection");
        }

        if (sql == null) {
            throw new SQLException("Null SQL statement");
        }

        PreparedStatement stmt = null;
        try {
            stmt = conn.prepareStatement(sql);

            int paramsCount = params == null ? 0 : params.length;
            int stmtCount = paramsCount;
            try {
                ParameterMetaData pmd = stmt.getParameterMetaData();
                stmtCount = pmd.getParameterCount();
            } catch (SQLException e) {
            }

            if (stmtCount != paramsCount) {
                throw new SQLException("Wrong number of parameters: expected "
                        + stmtCount + ", was given " + paramsCount);
            }
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    if (params[i] != null) {
                        stmt.setObject(i + 1, params[i]);
                    } else {
                        stmt.setNull(i + 1, Types.VARCHAR);
                    }
                }
            }
            return stmt.executeUpdate(sql);
        } finally {
            DbUtils.closeQuietly(stmt);
        }
    }

    public static boolean executeDDL(Connection conn, String sql, Object... params) throws SQLException {
        if (conn == null) {
            throw new SQLException("Null connection");
        }

        if (sql == null) {
            throw new SQLException("Null SQL statement");
        }

        PreparedStatement stmt = null;
        try {
            stmt = conn.prepareStatement(sql);

            int paramsCount = params == null ? 0 : params.length;
            int stmtCount = paramsCount;
            try {
                ParameterMetaData pmd = stmt.getParameterMetaData();
                stmtCount = pmd.getParameterCount();
            } catch (SQLException e) {
            }

            if (stmtCount != paramsCount) {
                throw new SQLException("Wrong number of parameters: expected "
                        + stmtCount + ", was given " + paramsCount);
            }
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    if (params[i] != null) {
                        stmt.setObject(i + 1, params[i]);
                    } else {
                        stmt.setNull(i + 1, Types.VARCHAR);
                    }
                }
            }
            return stmt.execute();
        } finally {
            DbUtils.closeQuietly(stmt);
        }
    }
}
