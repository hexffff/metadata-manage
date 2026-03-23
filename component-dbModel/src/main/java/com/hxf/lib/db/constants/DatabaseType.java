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
public enum DatabaseType implements Serializable {
    Unknown("Unknown"),
    Oracle("Oracle"),
    SQLServer("Microsoft SQL Server"),
    SQLServer2000("Microsoft SQL Server 2000"),
    MySQL("MySQL"),
    DB2("DB2"),
    PostgreSQL("PostgreSQL"),
    SQLite("SQLite"),
    BDB("Berkeley DB"),
    Sybase("Sybase"),
    Hive("Hive"),
    Teradata("Teradata"),
    GreenPlum("GreenPlum"),
    HWMPPDB("HWMPPDB"),
    HBase("HBase"),
    Spark("Spark"),
	HWBigdata("HWBigdata"),//华为大数据平台Hive
	GBase("GBase"),
	GaussDB200("GaussDB200"),
    GaussDB100("GaussDB100"),
    DAYU("DAYU"),
    HWHBase("HWHBase"),//华为大数据平台HBase
    ALHive("ALHive"),//阿量大数据平台Hive
    INCEPTOR("Inceptor"),//星环大数据平台Hive
	TDW("TDW"),  //腾讯tbds平台hive
	JDHive("JDHive"),//京东大数据平台
	BMR("BMR"),//百度大数据平台
	DM("DM") //达梦DM8
	; 
    private String name;

    DatabaseType(String name) {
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
    public static DatabaseType getDatabaseType(String name){
    	if(name == null || name.equals("")) 
    		return Unknown;
    	for (DatabaseType dt : DatabaseType.values()) {
			if(name.equalsIgnoreCase(dt.getName())){
				return dt;
			}
		}
    	return Unknown;
    }
    
    /**
     * @Description: hive类型的大数据平台      
     * @Title: isHive
     * @param name
     * @return boolean  
     * @author: huafu.su 
     * @date: 2021年3月5日 下午4:37:05
     */
    public static boolean isHive(String name){
    	DatabaseType dt = getDatabaseType(name);
    	return (Hive.equals(dt) || ALHive.equals(dt)
    			|| INCEPTOR.equals(dt) || BMR.equals(dt)
    			|| TDW.equals(dt)
    			|| JDHive.equals(dt));
    }
    
    /**
     * @Description: hive类型的大数据平台      
     * @Title: isHive
     * @param dt
     * @return boolean  
     * @author: huafu.su 
     * @date: 2021年3月5日 下午4:42:34
     */
    public static boolean isHive(DatabaseType dt){
    	return (Hive.equals(dt) || ALHive.equals(dt)
    			|| INCEPTOR.equals(dt) || BMR.equals(dt)
    			|| TDW.equals(dt)
    			|| JDHive.equals(dt));
    }
    
    /**
     * @Description: HBase类型的大数据平台      
     * @Title: isHBase
     * @param name
     * @return boolean  
     * @author: huafu.su 
     * @date: 2021年3月5日 下午4:38:49
     */
    public static boolean isHBase(String name){
    	DatabaseType dt = getDatabaseType(name);
    	return (HBase.equals(dt) || HWHBase.equals(dt));
    }
    
    /**
     * @Description: HBase类型的大数据平台         
     * @Title: isHBase
     * @param dt
     * @return boolean  
     * @author: huafu.su 
     * @date: 2021年3月5日 下午4:42:59
     */
    public static boolean isHBase(DatabaseType dt){
    	return (HBase.equals(dt) || HWHBase.equals(dt));
    }
    
    /**
     * @Description: HBase、Hive类型的大数据平台      
     * @Title: hasHiveORHbase
     * @param dt
     * @return boolean  
     * @author: huafu.su 
     * @date: 2021年3月5日 下午5:07:15
     */
    public static boolean hasHiveORHbase(String name){
    	DatabaseType dt = getDatabaseType(name);
		return(ALHive.equals(dt) || INCEPTOR.equals(dt)
//				|| HWBigdata.equals(dt) 
				|| Hive.equals(dt) || BMR.equals(dt)
				|| HBase.equals(dt) || HWHBase.equals(dt)
				|| TDW.equals(dt)
				|| JDHive.equals(dt));
	}
    /**
     * @Description: HBase、Hive类型的大数据平台      
     * @Title: hasHiveORHbase
     * @param dt
     * @return boolean  
     * @author: huafu.su 
     * @date: 2021年3月5日 下午5:07:15
     */
    public static boolean hasHiveORHbase(DatabaseType dt){
		return(dt != null && (
				ALHive.equals(dt) || INCEPTOR.equals(dt)
//				|| HWBigdata.equals(dt) 
				|| Hive.equals(dt) || BMR.equals(dt)
				|| HBase.equals(dt) || HWHBase.equals(dt) 
				|| TDW.equals(dt) || JDHive.equals(dt))
				);
	}

}
