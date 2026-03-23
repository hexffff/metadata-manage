package dialect;

import com.hxf.lib.db.constants.DatabaseType;
import com.hxf.lib.db.dialect.*;
import com.hxf.lib.db.metamodel.Table;
import com.hxf.lib.db.metamodel.UuDBException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * @author: hexiaofei
 * @date: 2026-02-03 14:50
 */
public class DialectTest {

    public static void main(String[] args) {
        DBServices services = DBServices.instance();
        try {
            DDLDialect ddlDialect = services.lookup(DatabaseType.MySQL, DDLDialect.class);
            DMLDialect dmlDialect = services.lookup(DatabaseType.MySQL, DMLDialect.class);
            DQLDialect dqlDialect = services.lookup(DatabaseType.MySQL, DQLDialect.class);
            MetaDialect metaDialect = services.lookup(DatabaseType.MySQL, MetaDialect.class);

            HikariConfig config = new HikariConfig();
            // 2. 配置数据库连接的核心参数（请替换为你的实际值）
            config.setJdbcUrl("jdbc:mysql://localhost:3306/test1");
            config.setUsername("root");
            config.setPassword("your_password");
            config.setDriverClassName("com.mysql.cj.jdbc.Driver"); // MySQL驱动

            // 3. 配置连接池的关键参数（可选，但推荐）
            config.setMaximumPoolSize(20);      // 最大连接数
            config.setMinimumIdle(5);          // 最小空闲连接
            config.setConnectionTimeout(30000); // 连接超时时间(毫秒)
            config.setIdleTimeout(600000);     // 连接最大空闲时间(毫秒)
            config.setMaxLifetime(1800000);    // 连接的最大生命周期(毫秒)

            DataSource ds = new HikariDataSource(config);
            try {
                Connection conn = ds.getConnection();
                Table table = metaDialect.getTable(conn, "test1", "sk_base_info" );
                System.out.println(table.getRemarks());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }


        } catch (UuDBException e) {
            throw new RuntimeException(e);
        }

    }
}
