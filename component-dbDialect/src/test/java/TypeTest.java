/**
 *
 * @author Administrator
 */
public class TypeTest {

    public static void main(String[] args) {
        /*
         * Oracle使用字符串存储
         * PreparedStatement.setObject(index,value)
         * 的值
         * 此处说明java.sql.Date和Date这种sql规范中的类型严格对应,而java.util.Date则不能当此任
         * 同理ResultSet.getDate(index)也是java.sql.Date类型
         * 对应oracle时间类型的区别见：
         * 另外参加：OracleTypeTest.java
         * 建议：Oracle读入读出日期类型全部是java.sql.Timestamp类型，不再使用java.util.Date
         */
        System.out.println(new java.util.Date());
        System.out.println(new java.sql.Date(System.currentTimeMillis()));
    }
}
