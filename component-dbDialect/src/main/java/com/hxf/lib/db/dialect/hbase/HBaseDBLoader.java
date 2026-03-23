package com.hxf.lib.db.dialect.hbase;

import com.hxf.lib.db.dialect.def.DefaultDBLoader;

/**
 * @Description: HBase数据加载   
 * @Title:  HBaseDBLoader.java   
 * @Package com.hxf.lib.db.dialect.hbase
 * @author: huafu.su     
 * @date: 2020年2月21日 下午1:51:11
 */
public class HBaseDBLoader extends DefaultDBLoader {

//    public boolean supportCommand() {
//        return false;
//    }
//
//    @Override
//    public String generateCommand(SQLLoaderInfo loaderInfo) throws AdqException {
//        StringBuilder command = new StringBuilder();
//        command.append("load data ");
//        if (loaderInfo.isIsLocal()) {
//            command.append("local ");
//        }
//        command.append("infile '");
//        command.append(loaderInfo.getDataFileName());
//        command.append("' into table ");
//        command.append(loaderInfo.getTable().getName());
//
//        String charaterSet = loaderInfo.getCharaterSet();
//        if (charaterSet != null && !charaterSet.isEmpty()) {
//            command.append("\nCHARACTER SET ");
//            command.append(charaterSet);
//        }
//
//        command.append("\n fields terminated by '");
//        command.append(loaderInfo.getTermStr());
//        command.append("' ENCLOSED BY '");
//        command.append(loaderInfo.getEnclosedStr());
//        command.append("' ESCAPED BY '");
//        command.append(loaderInfo.getEnclosedStr());
//        command.append("'\n LINES TERMINATED BY '");
//        command.append(loaderInfo.getLineTermStr());
//        command.append("' ");
//        command.append("IGNORE ");
//        command.append(loaderInfo.getSkipLines());
//        command.append(" LINES");
//
//        List<Column> fieldList = loaderInfo.getFieldList();
//        if (fieldList != null && !fieldList.isEmpty()) {
//            command.append("(");
//            for (int i = 0; i < fieldList.size(); i++) {
//                if (i == fieldList.size() - 1) {
//                    command.append(fieldList.get(i));
//                    command.append(") ");
//                } else {
//                    command.append(fieldList.get(i));
//                    command.append(",");
//                }
//            }
//        }
//
//        return command.toString();
//    }

//    @Override
//    public void execCommand(Connection conn) throws AdqException {
//        if (executableCommand != null && !executableCommand.isEmpty()) {
//            Statement statement = null;
//            try {
//                statement = conn.createStatement();
//                statement.execute(executableCommand);
//
//            } catch (SQLException ex) {
//                throw new AdqException(ex, "");
//            } finally {
//                try {
//                    statement.close();
//                } catch (SQLException ex) {
//                    throw new AdqException(ex, "");
//                }
//            }
//        }
//    }
}
