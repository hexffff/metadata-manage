package com.hxf.lib.db.dialect.sqlserver;

import com.hxf.lib.db.dialect.def.DefaultDBLoader;

/**
 * @author Renquan.li<黎仁全><renquan.li@audaque.com>
 */
public class SQLServerDBLoader extends DefaultDBLoader {
    //行分隔符

//    private final static String lineTermStr;
//    //格式化文件路径
//    private String formatFile;
//
//    static {
//        String osStr = System.getProperty("os.name").toLowerCase();
//        if (osStr.matches("^.*window.*$")) {
//            lineTermStr = "\\r\\n";
//        } else {
//            lineTermStr = "\\n";
//        }
//    }
//
//    public boolean supportCommand() {
//        return false;
//    }
//    
//    public void checkEnv(String host) throws AdqException {
//        try {
//            List<String> ipList = new ArrayList<String>();
//
//            Enumeration<NetworkInterface> netInterfaces = NetworkInterface.getNetworkInterfaces();
//            while (netInterfaces.hasMoreElements()) {
//
//                NetworkInterface ni = netInterfaces.nextElement();
//                Enumeration<InetAddress> ips = ni.getInetAddresses();
//                while (ips.hasMoreElements()) {
//                    ipList.add((ips.nextElement()).getHostAddress());
//                }
//            }
//
//            //应用程序和Sqlserver服务器不在同一台主机,无法执行SQLServer数据库装载.
//            if (!ipList.contains(host)) {
//                throw new AdqException("xx");
//            }
//        } catch (SocketException ex) {
//            throw new AdqException("xx");
//        }
//    }

//    @Override
//    public String generateCommand(SQLLoaderInfo loaderInfo) throws AdqException {
//        //检查环境信息
//        checkEnv(loaderInfo.getHost());
//
//        String dataFileName = loaderInfo.getDataFileName();
//        //生成字段格式化文件
//        this.formatFile = dataFileName + ".fmt";
//        writeFormatFile(loaderInfo);
//
//        String errorFile = dataFileName + ".err";
//        
//        String tableName = loaderInfo.getTable().getName();
//        StringBuilder command = new StringBuilder();
//        command.append("BULK INSERT  ").append(tableName);
//        command.append(" FROM ").append("'").append(dataFileName).append("'");
//        command.append(" WITH (");
//        command.append("BATCHSIZE = 100000,");
//        command.append("FORMATFILE = ").append("'").append(formatFile).append("',");
//        command.append("FIRSTROW = ").append(loaderInfo.getSkipLines() + 1).append(",");
//        command.append("TABLOCK").append(",");
//        command.append("ERRORFILE = ").append("'").append(errorFile).append("')");
//        
//        return command.toString();
//    }

    /**
     * 写字段格式化文件
     * @param fieldInfo 数据库字段信息
     * @param terminateStr 列分隔符
     * @param enclosedStr 记录分隔符
     */
//    private void writeFormatFile(SQLLoaderInfo loaderInfo) throws AdqException {
//        //获得表的字段信息，并确定每个字段在表中的位置
//        List<Column> columns = loaderInfo.getFieldList();
//        Map<String, Integer> columnIndex = new HashMap<String, Integer>();
//        int index = 1;
//        for (Column column : columns) {
//            columnIndex.put(column.getName().toUpperCase(), index++);
//        }
//
//        StringBuilder writeData = new StringBuilder();
//        writeData.append("9.0\n");
//        writeData.append(loaderInfo.getFieldList().size()).append("\n");
//
//        int i = 1;
//        for (Column fileName : columns) {
//            if (i == columns.size()) {
//                writeData.append(i++);
//                writeData.append("       \"SQLCHAR\"       \"\"       \"\"       \"");
//                writeData.append(lineTermStr).append("\"     ");
//                writeData.append(columnIndex.get(fileName.getName().toUpperCase()));
//                writeData.append("     ");
//                writeData.append(fileName);
//                writeData.append("         \"\"\n");
//            } else {
//                writeData.append(i++);
//                writeData.append("       \"SQLCHAR\"       \"\"       \"\"       \"");
//                writeData.append(loaderInfo.getTermStr());
//                writeData.append("\"     ");
//                writeData.append(columnIndex.get(fileName.getName().toUpperCase()));
//                writeData.append("     ");
//                writeData.append(fileName);
//                writeData.append("         \"\"\n");
//            }
//        }
//
//        try {
//            batchCommandFile = new FileOutputStream(formatFile);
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
//    }

//    @Override
//    public void overProcess() throws AdqException {
//        //删除格式化文件
//        if (formatFile != null && !formatFile.isEmpty()) {
//            File file = new File(this.formatFile);
//            if (file.exists()) {
//                file.delete();
//            }
//        }
//    }
}
