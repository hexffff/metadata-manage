/*
 * 
//*******************************************************     
//**版权所有 2011-2013 深圳市华傲数据技术有限公司
//**任何人或组织未经授权，不能修改代码     
//*******************************************************       
 */
package com.hxf.lib.db.dialect.def;


import com.hxf.lib.db.dialect.DBLoader;

import java.io.FileOutputStream;

/**
 * 类名: DefaultDBLoader.java
 * 创建者: lu chang zhu<changzhu.lu@audaque.com>
 * 时间: 2013-4-20, 11:01:40
 */
public abstract class DefaultDBLoader implements DBLoader {

    //命令文件对应的文件名
    protected String batchFile;
    //命令文件流
    protected FileOutputStream batchCommandFile = null;
    //产生的可执行的命令
//    protected String executableCommand = "";

//    @Override
//    public void overProcess() throws AdqException {
//        if (batchCommandFile != null) {
//            try {
//                batchCommandFile.close();
//            } catch (IOException ex) {
//                throw new AdqException(ex, "");
//            }
//            File file = new File(batchFile);
//            if (file.exists()) {
//                file.delete();
//            }
//        }
//    }

//    public String getDbloadError() throws AdqException {
//        return "";
//    }
}
