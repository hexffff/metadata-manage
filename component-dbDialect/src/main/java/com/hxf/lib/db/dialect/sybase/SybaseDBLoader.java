package com.hxf.lib.db.dialect.sybase;

import com.hxf.lib.db.dialect.def.DefaultDBLoader;

/**
 * @author Renquan.li<黎仁全><renquan.li@audaque.com>
 */
public class SybaseDBLoader extends DefaultDBLoader {
    //行分隔符
    private final static String lineTermStr;
    //格式化文件路径
//    private String formatFile;

    static {
        String osStr = System.getProperty("os.name").toLowerCase();
        if (osStr.matches("^.*window.*$")) {
            lineTermStr = "\\r\\n";
        } else {
            lineTermStr = "\\n";
        }
    }
    
    public boolean supportCommand() {
        return true;
    }

//    @Override
//    public String generateCommand(SQLLoaderInfo loaderInfo) throws AdqException {
//        //指定导入的编码信息
//        String charaterSet = loaderInfo.getCharaterSet();
//        if (charaterSet == null || charaterSet.isEmpty()) {
//            charaterSet = "utf8";
//        }
//
//        StringBuilder command = new StringBuilder();
//        String remoteServer = checkServer(loaderInfo.getHost(), Short.toString(loaderInfo.getPort()));
//        String connStr = " -U " + loaderInfo.getUserName() 
//                + " -P " + loaderInfo.getPassword();
//        
//        String dataFileName = loaderInfo.getDataFileName();
//        String errorFile = dataFileName + ".err";
//
//        command.append("bcp ").append(loaderInfo.getTable().getName());
//        command.append(" in ");
//        command.append(dataFileName);
//        command.append(connStr);
//        command.append(" -S ").append(remoteServer);
//        command.append(" -F ").append(loaderInfo.getSkipLines() <= 0 ? 1 : loaderInfo.getSkipLines());
//        command.append(" -J ").append(charaterSet);
//        command.append(" -b100000");
//        command.append(" -t \"").append(loaderInfo.getTermStr()).append("\"");
//        command.append(" -r\"").append(lineTermStr).append("\"");
//        command.append(" -c");
//        command.append(" >").append(errorFile).append(" 2>&1");
//
//        return command.toString();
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

    /**
     * 
     * @param host
     * @param port
     * @return 对应host、port的远程服务器别名
     * @throws AudaqueException 
     */
//    private String checkServer(String host, String port) throws AdqException {
//        String result = null;
//        Process p;
//        String execCmd = "@echo %sybase%";
//        String sybaseDir = null;
//        try {
//            if (System.getProperty("os.name").toLowerCase().matches("^.*window.*$")) {
//                if (execCmd.matches("^[cC][mM][dD].*")) {
//                    p = Runtime.getRuntime().exec(execCmd);
//                } else {
//                    p = Runtime.getRuntime().exec("cmd /C " + execCmd);
//                }
//            } else {
//                p = Runtime.getRuntime().exec(execCmd);
//            }
//            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
//            String tmp = null;
//            while ((tmp = br.readLine()) != null) {
//                sybaseDir = tmp;
//            }
//            br.close();
//
//        } catch (IOException ex) {
//            throw new AdqException(ex, "");
//        }
//
//        List<String> serList = new ArrayList<String>();
//        String fileName = sybaseDir + "\\ini\\sql.ini";
//        InputStream is = null;
//        BufferedReader bur = null;
//        try {
//            is = new FileInputStream(new File(fileName));
//            bur = new BufferedReader(new InputStreamReader(is));
//            String rl = null;
//            while ((rl = bur.readLine()) != null) {
//                if (!rl.trim().equals("")) {
//                    serList.add(rl);
//                }
//            }
//        } catch (IOException ex) {
//            throw new AdqException(ex, "");
//        } finally {
//        	if(is != null) {
//        		try {
//					is.close();
//				} catch (IOException e) {
//				}
//        	}
//        	if(bur != null) {
//        		try {
//					bur.close();
//				} catch (IOException e) {
//				}
//        	}
//        }
//
//        String masterName = "master=TCP," + host + "," + port;
//        if (serList.contains(masterName)) {
//            String tmp = serList.get(serList.indexOf(masterName) - 1).trim();
//            result = tmp.substring(1, tmp.length() - 1);
//        } else {
//            String serName = "ase_" + host + "_" + port;
//            int serIndex = 0;
//            while (serList.contains("[" + serName + "]")) {
//                serName = "ase_" + host + "_" + port + "_" + serIndex;
//                serIndex++;
//            }
//            result = serName;
//            serList.add("[" + serName + "]");
//            serList.add(masterName);
//            serList.add("query=TCP," + host + "," + port);
//        }
//        BufferedWriter bw = null;
//        try {
//            bw = new BufferedWriter(new FileWriter(new File(fileName)));
//            int index = 0;
//            for (String serStr : serList) {
//                index++;
//                bw.write(serStr + "\n");
//                if (index % 3 == 0) {
//                    bw.write("\r\n\r\n");
//                }
//            }
//            bw.close();
//        } catch (IOException ex) {
//            throw new AdqException(ex, "");
//        } finally {
//        	if(bw != null) {
//        		try {
//					bw.close();
//				} catch (IOException e) {
//				}
//        	}
//        }
//
//        return result;
//    }
}
