package com.hxf.lib.db.dialect.bdb;

import com.hxf.lib.db.dialect.def.DefaultDBLoader;

/**
 *
 * @author changzhu.lu<changzhu.lu@audaque.com>
 */
public class BDBDBLoader extends DefaultDBLoader {

//    @Override
//    public boolean supportCommand() {
//        return false;
//    }
//    
//    @Override
//    public String generateCommand(SQLLoaderInfo loaderInfo) throws AdqException {
//        String dbFile = loaderInfo.getDataFileName();
//        batchFile = dbFile + ".sql";
//        //执行命令
//        String executableCommand = "dbsql " + dbFile + " < " + batchFile;
//        //命令文件的内容
//        StringBuilder writeData = new StringBuilder();
//        writeData.append(".separator '");
//        writeData.append(loaderInfo.getTermStr());
//        writeData.append("'\n");
//        writeData.append(".import ");
//        writeData.append(loaderInfo.getDataFileName());
//        writeData.append(" ");
//        writeData.append(loaderInfo.getTable().getName()).append("\n");
//        writeData.append(".quit\n");
//
//        try {
//            batchCommandFile = new FileOutputStream(dbFile + ".sql");
//        } catch (IOException ex) {
//            throw new AdqException(ex, "");
//        }
//        try {
//            batchCommandFile.write(writeData.toString().getBytes());
//        } catch (IOException ex) {
//            throw new AdqException(ex, "");
//        }
//        try {
//            batchCommandFile.close();
//        } catch (IOException ex) {
//            throw new AdqException(ex, "");
//        }
//
//        return executableCommand + writeData.toString();
//    }
}
