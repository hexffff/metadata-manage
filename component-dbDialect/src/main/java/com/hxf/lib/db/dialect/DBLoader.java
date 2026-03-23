package com.hxf.lib.db.dialect;

/**
 *导入文本文件到数据库
 * @author Renquan.li<黎仁全><renquan.li@audaque.com>
 */
public interface DBLoader {

    //是否支持命令行
//    public boolean supportCommand();

    /**
     * @param conn 数据库对应的连接
     * @param loaderInfo
     * @throws AdqException
     */
//    public String generateCommand(SQLLoaderInfo loaderInfo) throws AdqException;

    /**
     * @param command generateCommand步骤生成的命令，执行这条命令
     */
//    public void execCommand(Connection conn) throws AdqException;
    /**
     * 命令执行完成后的相关处理，比如删除中间文件，垃圾回收等
     * @throws AudaqueException 
     */
//    public void overProcess() throws AdqException;

    /**
     * 获得数据库装载错误信息
     * @return
     * @throws AudaqueException 
     */
//    public String getDbloadError() throws AdqException;
}
