package dialect.def;///*

import com.hxf.lib.db.constants.IndexColumnSortSequence;
import com.hxf.lib.db.dialect.def.DefaultDDLDialect;
import com.hxf.lib.db.metamodel.ColumnDataType;
import com.hxf.lib.db.metamodel.IndexColumn;
import org.junit.jupiter.api.Test;

import java.util.logging.Level;


//
///**
// * 类名称： DefaultDDLDialectTest
// * 描述：
// *
// * 创建：   Administrator, 2013-3-26 15:41:21
// *
// * 修订历史：（降序）
// * BugID/BacklogID  -  开发人员  日期
// * #  /**/
// */
//public class DefaultDDLDialectTest extends TestCase {

    /*private Schema schema;
    private Table table;
    private Index index;

    public DefaultDDLDialectTest(String testName) {
        super(testName);
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        this.schema = new Schema("test1", "test1");
        this.table = new Table(schema, "OCCOBJ_COMPANY");
        this.index = new Index(table, "idx1");
    }

    @Override
    protected void tearDown() throws Exception {
        super.tearDown();
    }

    @Test
    public void testCreateTable() {
        Column nameColumn = new Column(table, "COMPANY_COMPANYNAME");
//        ColumnDataType nameType = new ColumnDataType(schema, Type.);
//        nameType.set
//        nameColumn.setType(nameType);

        Column idColumn = new Column(table, "ID");
        ColumnDataType idType = new ColumnDataType(schema, null);
//        idColumn.setType(nameType);

        table.addColumn(idColumn);
        table.addColumn(nameColumn);

        DefaultDDLDialect defaultDDLDialect = new DefaultDDLDialect();
        String tableSQL = defaultDDLDialect.createTableSQL(table);
        System.out.println(tableSQL);
    }

    // TODO add test methods here. The name must begin with 'test'. For example:
    public void testCreateIndex() {
        Column column = new Column(table, "COMPANY_COMPANYNAME");
        Column column1 = new Column(table, "ID");
        IndexColumn indexColumn = new IndexColumn(index, column);
        indexColumn.setSortSequence(IndexColumnSortSequence.ascending);
        IndexColumn indexColumn1 = new IndexColumn(index, column1);
        indexColumn1.setSortSequence(IndexColumnSortSequence.descending);

        index.setUnique(true);

        index.addColumn(indexColumn);
        index.addColumn(indexColumn1);

        DefaultDDLDialect defaultDDLDialect = new DefaultDDLDialect();
        try {
        String indexSQL = defaultDDLDialect.createIndexSQL(index);
        System.out.println(indexSQL);
        } catch (AdqException ex) {
            Logger.getLogger(DefaultDDLDialectTest.class.getName()).log(Level.SEVERE, null, ex);
        }
    }*/
//}
