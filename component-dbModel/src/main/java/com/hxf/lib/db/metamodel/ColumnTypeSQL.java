/*
 *
 *
 */
package com.hxf.lib.db.metamodel;

import java.util.Map;
import java.util.TreeMap;

/**
 * 在创建表时，列的类型表达式使用此类生成
 *
 * @author Administrator
 */
public class ColumnTypeSQL implements Comparable<ColumnTypeSQL> {

    private String name;
    private long range;
    private String[] expression;

    public ColumnTypeSQL(String name, long range, String[] expression) throws RuntimeException {
        if (name == null || expression == null || expression.length == 0) {
            throw new RuntimeException("参数不完整");
        }
        this.name = name;
        this.range = range;
        this.expression = expression;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ColumnTypeSQL)) {
            return false;
        }
        ColumnTypeSQL type = (ColumnTypeSQL) obj;
        if (type.getName().equals(getName())) {
            return true;
        }
        if (isSame(type.getExpression(), getExpression())) {
            return true;
        }
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        int hash = 3;
        hash = 37 * hash + (this.getName() != null ? this.getName().hashCode() : 0);
        return hash;
    }

    private boolean isSame(String[] source, String[] target) {
        for (String s : source) {
            for (String t : target) {
                if (s.equals(t)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean expressionDouble() {
        for (int i = 0; i < getExpression().length; i++) {
            String s1 = getExpression()[i];
            for (int j = i + 1; j < getExpression().length; j++) {
                String s2 = getExpression()[j];
                if (s1.equals(s2)) {
                    return true;
                }
            }

        }
        return false;
    }

    @Override
    public int compareTo(ColumnTypeSQL o) {
        if (getRange() > o.getRange()) {
            return 1;
        }
        return -1;
    }

    public String getTypeSql(long length, int precision, int scale, String... params) {
        Map<String, Object> maps = new TreeMap<String, Object>();
        maps.put("${l}", length);
        maps.put("${p}", precision);
        maps.put("${s}", scale);

        if (params != null && params.length != 0) {
            int i = 1;
            for (String s : params) {
                if (s != null) {
                    maps.put("${" + i + "}", s);
                }
            }
        }
        for (String f : getExpression()) {
            String sql = f;
            for (Map.Entry<String, Object> entry : maps.entrySet()) {
                if (f.contains(entry.getKey())) {
                    if (entry.getValue() == null) {
                        continue;
                    } else {
                        sql = sql.replace(entry.getKey(), entry.getValue().toString());
                    }
                }
            }
            return sql;
        }

        return null;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * @return the range
     */
    public long getRange() {
        return range;
    }

    /**
     * @return the expression
     */
    public String[] getExpression() {
        return expression;
    }
}
