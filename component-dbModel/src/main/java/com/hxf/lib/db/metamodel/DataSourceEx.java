package com.hxf.lib.db.metamodel;

import com.hxf.lib.db.constants.DatabaseDriver;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

/**
 * 类名称： DBSource
 * 描述：
 * 
 * 创建：   changzhu.lu, 2013-4-1 14:34:21
 *
 * 修订历史：（降序）
 * BugID/BacklogID  -  开发人员  日期
 * #  
 */
public class DataSourceEx implements DataSource, Serializable {

    private static final long serialVersionUID = -4904243490805975570L;
    private DatabaseDriver databaseType;       //数据库类型
    private String dbConUrl;                  //数据库连接地址
    private String userName;                   //用户名称
    private String password;                    //密码
    private String driverProperties;            //驱动参数

    public DatabaseDriver getDatabaseType() {
        return databaseType;
    }

    public void setDatabaseType(DatabaseDriver databaseType) {
        this.databaseType = databaseType;
    }

    public String getDbConUrl() {
        return dbConUrl;
    }

    public void setDbConUrl(String dbConUrl) {
        this.dbConUrl = dbConUrl;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    

    public String getDriverProperties() {
		return driverProperties;
	}

	public void setDriverProperties(String driverProperties) {
		this.driverProperties = driverProperties;
	}

	@Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final DataSourceEx other = (DataSourceEx) obj;

        if ((this.databaseType == null) ? (other.databaseType != null) : !this.databaseType.equals(other.databaseType)) {
            return false;
        }

        if ((this.dbConUrl == null) ? (other.dbConUrl != null) : !this.dbConUrl.equals(other.dbConUrl)) {
            return false;
        }
        if ((this.userName == null) ? (other.userName != null) : !this.userName.equals(other.userName)) {
            return false;
        }
        if ((this.password == null) ? (other.password != null) : !this.password.equals(other.password)) {
            return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 97 * hash + (this.databaseType != null ? this.databaseType.hashCode() : 0);
        hash = 97 * hash + (this.dbConUrl != null ? this.dbConUrl.hashCode() : 0);
        hash = 97 * hash + (this.userName != null ? this.userName.hashCode() : 0);
        hash = 97 * hash + (this.password != null ? this.password.hashCode() : 0);

        return hash;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return null;
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return null;
    }

    @Override
    public PrintWriter getLogWriter() throws SQLException {
        return null;
    }

    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {
    }

    @Override
    public void setLoginTimeout(int seconds) throws SQLException {
    }

    @Override
    public int getLoginTimeout() throws SQLException {
        return -1;
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return null;
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (isWrapperFor(DataSourceEx.class)) {
            return (T) this;
        }
        return null;
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return iface.isAssignableFrom(DataSourceEx.class);
    }
}
