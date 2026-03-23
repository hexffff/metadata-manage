package com.hxf.lib.db.constants;

import java.io.Serializable;

/**
 * 类名称： DatabaseType
 * 描述：
 * 
 * 创建：   changzhu.lu, 2013-4-1 16:06:05
 *
 * 修订历史：（降序）
 * BugID/BacklogID  -  开发人员  日期
 * #  
 */
public enum RelationDatabaseType implements Serializable {
    //Unknown("Unknown"),
    Oracle("Oracle"),
    SQLServer("Microsoft SQL Server"),
    SQLServer2000("Microsoft SQL Server 2000"),
    MySQL("MySQL"),
    DB2("DB2"),
    PostgreSQL("PostgreSQL"),
    //SQLite("SQLite"),
    //BDB("Berkeley DB"),
    Sybase("Sybase"),
    //Hive("Hive"),
    Teradata("Teradata"),
    GreenPlum("GreenPlum"),
    HWMPPDB("HWMPPDB"),
    //HBase("HBase"),
    //Spark("Spark"),
	//HWBigdata("HWBigdata"),
	GBase("GBase"),
	GaussDB200("GaussDB200"),
	//SAPBusinessObjects("SAP BusinessObjects"),
	//Tableau("Tableau"),
	//Cognos("Cognos"),
    GaussDB100("GaussDB100");
	
    private String name;

    RelationDatabaseType(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
    
    /**
     * @Description: 根据名字获取枚举      
     * @Title: getDatabaseType
     * @param name
     * @return DatabaseType  
     * @author: huafu.su
     */
//    public static RelationDatabaseType getDatabaseType(String name){
//    	if(name == null || name.equals("")) 
//    		return Unknown;
//    	for (RelationDatabaseType dt : RelationDatabaseType.values()) {
//			if(name.equalsIgnoreCase(dt.getName())){
//				return dt;
//			}
//		}
//    	return Unknown;
//    } 

//    public static DatabaseType getDatabaseType(Connection conn) {
//        try {
//            DatabaseMetaData meta = conn.getMetaData();
//            String sDbms = conn.getMetaData().getDatabaseProductName().trim().toLowerCase();
//            if (sDbms.indexOf("oracle") != -1) {
//                return Oracle;
//            } else if (sDbms.indexOf("db2") != -1) {
//                return DB2;
//            } else if (sDbms.indexOf("sql server") != -1) {
//                return SQLServer;
//            } else if (sDbms.indexOf("postgres") != -1) {
//                return PostgreSQL;
//            } else if (sDbms.indexOf("mysql") != -1) {
//                return MySQL;
//            } else if (sDbms.indexOf("sqlite") != -1) {
//                if (meta.getDriverName().toLowerCase().equals("sqlitejdbc")) {
//                    return SQLite;
//                } else if (meta.getDriverName().toLowerCase().equals("sqlite/jdbc")) {
//                    return BDB;
//                }
//            } else if (sDbms.indexOf("hive") != -1) {
//                return Hive;
//            } else if (sDbms.indexOf("adaptive server enterprise") != -1 || sDbms.indexOf("ase") != -1) {
//                return Sybase;
//            }
//        } catch (SQLException ex) {
//        }
//        return Unknown;
//    }
}
