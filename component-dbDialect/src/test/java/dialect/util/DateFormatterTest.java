package dialect.util;//package com.hxf.lib.db.dialect.util;
//
//import junit.framework.TestCase;
//
///**
// *
// * @author yd
// */
//public class DateFormatterTest extends TestCase {
//
//    public void test() {
//        DatetimeFormatter dc = new DatetimeFormatter();
//        System.out.println(dc.initcap("abc ccc 11cc"));
//
//        //String date_str = "18/07/2002 17:02:23.23";
//        //String date_fmt = "DD/MM/YYYY HH24:MI:SS.ms
//        String date_str = "2012-10/12 20:10-30@99999";
//        String date_fmt = "YYYY-MM/DD HH24:MI-SS@US";
//        DatetimeFormatter.Tm tm = dc.to_timestamp(date_str, date_fmt);
//        System.out.println(tm);
//
//        String str_fmt = "YYYY-MM-DD W DDD MONTH BC PM Q CC MS US NS";
//        String str = dc.timestamp_to_char(tm, str_fmt);
//        System.out.println(str);
//    }
//}
