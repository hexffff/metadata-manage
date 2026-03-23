package com.hxf.lib.db.dialect.hive;

import com.hxf.lib.db.dialect.ProductAnnotation;
import com.hxf.lib.db.dialect.def.DefaultDQLDialect;

/**  

* <p>Title: HiveDQLDialect</p>  

* <p>Description: </p>  

* @author hxf  

* @date 2019年5月8日  

*/

@ProductAnnotation(productName = "Hive")
public class HiveDQLDialect extends DefaultDQLDialect{
	
	@Override
	public String buildPageSQL(String sql, long offset, long limit) {
		if (limit > 0 && offset > 0) {
			sql += " LIMIT "+(offset-1)+","+ limit;
		} else if(limit > 0){
			sql += " LIMIT "+ limit;
		}else{
			sql += " LIMIT 0";
		}
		return sql;
	}
}
