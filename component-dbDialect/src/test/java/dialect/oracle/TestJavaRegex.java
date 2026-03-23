package dialect.oracle;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author Administrator
 */
public class TestJavaRegex {

    final static String tableNamePattern = "OPB_\\w*BUS\\w*";
    final static String tableName = "OPB_BCF_BUSCOMPS_";

    public static void main(String[] args) {
        Pattern pattern = Pattern.compile(tableNamePattern);

        Matcher matcher = pattern.matcher(tableName);
        if (matcher.matches()) {
            System.out.println("match!");
        }
    }

    
}
