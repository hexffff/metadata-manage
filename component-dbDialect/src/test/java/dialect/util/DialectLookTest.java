package dialect.util;///*
// * 
// */
//package com.hxf.lib.db.dialect.util;
//
//import com.hxf.lib.db.dialect.DQLDialect;
//import com.hxf.lib.db.dialect.DialectRepository;
//import com.hxf.lib.db.dialect.MetaDialect;
//
//import java.sql.Connection;
//import java.sql.DriverManager;
//
//import org.junit.After;
//import org.junit.AfterClass;
//import org.junit.BeforeClass;
//import org.junit.Test;
//
///**
// * 类名称： DialectLookTest
// * 描述：
// * 
// * 创建：   changzhu.lu, 2013-4-1 16:06:05
// *
// * 修订历史：（降序）
// * BugID/BacklogID  -  开发人员  日期
// * #  
// */
//public class DialectLookTest {
//
//    private static String getPass(){
//    	return "test1"; 
//    }
//    
//    public DialectLookTest() {
//    }
//
//    @BeforeClass
//    public static void setUpClass() throws Exception {
//    }
//
//    @AfterClass
//    public static void tearDownClass() throws Exception {
//    }
//
//    @After
//    public void tearDown() {
//    }
//
//    @Test
//    public void testLoad() throws Exception {
//    	String password = getPass();
//        Class.forName("oracle.jdbc.driver.OracleDriver");
//        Connection conn = DriverManager.getConnection("jdbc:oracle:thin:@//192.168.1.184:1521/orcl", "test1", password);
//        
//        Object obj = DialectRepository.lookupDialect(conn, MetaDialect.class);
//        System.out.println(obj);
//    }
//}
