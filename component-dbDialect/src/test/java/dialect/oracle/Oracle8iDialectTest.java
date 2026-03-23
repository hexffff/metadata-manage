/*
 * 
//*******************************************************     
//**版权所有 2011-2013 深圳市华傲数据技术有限公司
//**任何人或组织未经授权，不能修改代码     
//*******************************************************       
 */
package dialect.oracle;

import java.sql.Array;

/**
 * 类名: Oracle8iDialectTest.java
 * 创建者: lu chang zhu<changzhu.lu   >
 * 时间: 2013-4-17, 11:19:49
 */
public class Oracle8iDialectTest {

    public static void testOracle8iDialect() {
//        Oracle8iDialect dialect = new Oracle8iDialect();
//        Map map = dialect.getSupportDataTypes();
//        for (Iterator it = map.keySet().iterator(); it.hasNext();) {
//            String object = (String) it.next();
//            System.out.print("Name=" + object);
//            System.out.println(" Integer=" + map.get(object));
//        }
//        System.out.println("=============================================================");
    }

    public static void testOracle9iDialect() {
//        Oracle9iDialect dialect = new Oracle9iDialect();
//        Map map = dialect.getSupportDataTypes();
//        for (Iterator it = map.keySet().iterator(); it.hasNext();) {
//            String object = (String) it.next();
//            System.out.print("Name=" + object);
//            System.out.println(" Integer=" + map.get(object));
//        }
    }

    public static void main(String[] args) {
        System.out.println("xx:"+Array.class.getName());
//        testOracle9iDialect();
    }
}
