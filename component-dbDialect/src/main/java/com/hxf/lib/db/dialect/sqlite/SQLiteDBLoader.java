package com.hxf.lib.db.dialect.sqlite;

import com.hxf.lib.core.exception.UuException;
import com.hxf.lib.db.dialect.def.DefaultDBLoader;
import com.hxf.lib.db.metamodel.SQLLoaderInfo;

import java.io.FileOutputStream;
import java.io.IOException;

/**
 *
 * @author Administrator
 */
public class SQLiteDBLoader extends DefaultDBLoader {

    public boolean supportCommand() {
        return true;
    }

    public String generateCommand(SQLLoaderInfo loaderInfo) throws UuException {
        String dbFile = loaderInfo.getDataFileName();
        //System.out.println(writeData);
        batchFile = dbFile + ".sql";
        //执行命令
        String executableCommand = "sqlite3 " + dbFile + " < " + batchFile;
        //命令文件的内容
        StringBuilder writeData = new StringBuilder();
        writeData.append(".separator '");
        writeData.append(loaderInfo.getTermStr());
        writeData.append("'\n");
        writeData.append(".import ");
        writeData.append(loaderInfo.getDataFileName());
        writeData.append(" ");
        writeData.append(loaderInfo.getTable().getName());
        writeData.append("\n");
        writeData.append(".quit\n");

        try {
            batchCommandFile = new FileOutputStream(dbFile + ".sql");
        } catch (IOException ex) {
            throw new UuException(ex, "");
        }
        try {
            batchCommandFile.write(writeData.toString().getBytes());
        } catch (IOException ex) {
            throw new UuException(ex, "");
        }
        try {
            batchCommandFile.close();
        } catch (IOException ex) {
            throw new UuException(ex, "");
        }

        return executableCommand + writeData.toString();
    }
}
