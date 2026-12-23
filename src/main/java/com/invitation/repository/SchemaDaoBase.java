package com.invitation.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.util.Assert;
import com.invitation.base.exception.*;

/**
 * SQL dùng metadata cố định trong DAO, giá trị luôn qua named parameter.
 * where/orderBy chỉ nhận SQL tin cậy từ mã nguồn, không lấy trực tiếp từ request.
 * Gọi thao tác khóa và ghi trong transaction của Facade.
 */
abstract class SchemaDaoBase<E extends JdbcEntityBase> {
    protected final NamedParameterJdbcTemplate jdbc;
    private final String table;
    private final List<String> keys;
    private final Set<String> columns, insertable, updatable, json, arrays;
    private final String generatedKey;
    private final RowMapper<E> mapper;

    protected SchemaDaoBase(NamedParameterJdbcTemplate jdbc, String table, List<String> keys,
            Set<String> columns, Set<String> insertable, Set<String> updatable,
            Set<String> json, Set<String> arrays, String generatedKey, RowMapper<E> mapper) {
        this.jdbc=jdbc; this.table=table; this.keys=List.copyOf(keys);
        this.columns=Set.copyOf(columns); this.insertable=Set.copyOf(insertable);
        this.updatable=Set.copyOf(updatable); this.json=Set.copyOf(json); this.arrays=Set.copyOf(arrays);
        this.generatedKey=generatedKey; this.mapper=mapper;
    }

    private String live() { return columns.contains("deleted_flag") ? " AND deleted_flag=FALSE" : ""; }
    private String keyWhere() { return keys.stream().map(k -> k+"=:_key_"+k).collect(Collectors.joining(" AND ")); }
    private MapSqlParameterSource params(Map<String, ?> key) {
        Assert.isTrue(key.keySet().equals(new HashSet<>(keys)), "Invalid primary key columns");
        var p=new MapSqlParameterSource();
        key.forEach((k,v) -> { Assert.notNull(v,"Primary key is required"); p.addValue("_key_"+k,v); });
        return p;
    }
    protected E findKey(Map<String, ?> key, boolean lock, Integer expected) throws NotFoundException, LockFailureException {
        var list=jdbc.query("SELECT * FROM "+table+" WHERE "+keyWhere()+live()+(lock?" FOR UPDATE":""),params(key),mapper);
        if(list.isEmpty()) throw new NotFoundException(table,key);
        if(expected!=null) {
            Integer actual=jdbc.queryForObject("SELECT update_count FROM "+table+" WHERE "+keyWhere()+live(),params(key),Integer.class);
            if(!expected.equals(actual)) throw new LockFailureException(table,key);
        }
        return list.get(0);
    }
    protected E readKey(Map<String, ?> key) throws NotFoundException {
        try { return findKey(key,false,null); }
        catch(LockFailureException impossible) { throw new IllegalStateException(impossible); }
    }
    public List<E> query(String where, Map<String, ?> params) { return query(where,null,params); }
    public List<E> query(String where, String orderBy, Map<String, ?> params) {
        Assert.hasText(where,"where is required");
        return jdbc.query("SELECT * FROM "+table+" WHERE ("+where+")"+live()
            +(orderBy==null?"":" ORDER BY "+orderBy),params,mapper);
    }
    public long count(String where, Map<String, ?> params) {
        Assert.hasText(where,"where is required");
        Long n=jdbc.queryForObject("SELECT count(*) FROM "+table+" WHERE ("+where+")"+live(),params,Long.class);
        return n==null?0:n;
    }
    private String valueSql(String c) {
        if(json.contains(c)) return "CAST(:"+c+" AS jsonb)";
        if(arrays.contains(c)) return "CAST(:"+c+" AS text[])";
        return ":"+c;
    }
    private MapSqlParameterSource values(E e,Set<String> allowed) {
        var p=new MapSqlParameterSource();
        e.getChangedValues().forEach((c,v) -> {
            Assert.isTrue(allowed.contains(c),"Column cannot be written: "+table+"."+c);
            p.addValue(c,arrays.contains(c)&&v!=null?textArray((String[])v):v);
        });
        return p;
    }
    // PostgreSQL array literal được bind như một giá trị, không nối vào câu SQL.
    private static String textArray(String[] array) {
        return Arrays.stream(array).map(v -> v==null?"NULL":"\""+v.replace("\\","\\\\").replace("\"","\\\"")+"\"")
            .collect(Collectors.joining(",","{","}"));
    }
    protected Long insertRow(E e) throws DuplicateException {
        var p=values(e,insertable);
        var names=e.getChangedValues().keySet();
        String sql="INSERT INTO "+table+(names.isEmpty()?" DEFAULT VALUES":" ("+String.join(",",names)+") VALUES ("
            +names.stream().map(this::valueSql).collect(Collectors.joining(","))+")");
        try {
            Long id=null;
            if(generatedKey!=null) id=jdbc.queryForObject(sql+" RETURNING "+generatedKey,p,Long.class);
            else jdbc.update(sql,p);
            e.clearChanged();
            return id;
        } catch(DuplicateKeyException ex) { throw new DuplicateException(table,ex); }
    }
    protected void updateRow(E e,Map<String, ?> key,Integer expected) throws NotFoundException,LockFailureException,DuplicateException {
        var p=values(e,updatable); p.addValues(params(key).getValues());
        if(e.getChangedValues().isEmpty()) return;
        String set=e.getChangedValues().keySet().stream().map(c -> c+"="+valueSql(c)).collect(Collectors.joining(","));
        if(columns.contains("updated_at")) set+=",updated_at=now()";
        if(columns.contains("update_count")) {
            Assert.notNull(expected,"update_count is required");
            set+=",update_count=update_count+1";
            p.addValue("_expected",expected);
        }
        String sql="UPDATE "+table+" SET "+set+" WHERE "+keyWhere()+live()
            +(columns.contains("update_count")?" AND update_count=:_expected":"");
        try {
            if(jdbc.update(sql,p)==0) {
                readKey(key);
                throw new LockFailureException(table,key);
            }
        } catch(DuplicateKeyException ex) { throw new DuplicateException(table,ex); }
        // RowMapper của DAO đồng bộ lại version/time ở các lớp con sau khi ghi.
        e.clearChanged();
    }
    protected void deleteKey(Map<String, ?> key,int expected) throws NotFoundException,LockFailureException {
        Assert.isTrue(columns.contains("deleted_flag")&&columns.contains("update_count"),"Soft delete is not supported");
        var p=params(key).addValue("_expected",expected);
        if(jdbc.update("UPDATE "+table+" SET deleted_flag=TRUE,update_count=update_count+1,updated_at=now() WHERE "
                +keyWhere()+live()+" AND update_count=:_expected",p)==0) {
            readKey(key); throw new LockFailureException(table,key);
        }
    }
    protected void removeKey(Map<String, ?> key) throws NotFoundException {
        if(jdbc.update("DELETE FROM "+table+" WHERE "+keyWhere(),params(key))==0) throw new NotFoundException(table,key);
    }
    protected static String[] readTextArray(ResultSet rs,String column) throws SQLException {
        var array=rs.getArray(column);
        if(array==null) return null;
        try { return (String[])array.getArray(); } finally { array.free(); }
    }
    protected static void mapConventionColumns(ResultSet rs,TableEntityBase e) throws SQLException {
        e.setCreatedAt(rs.getObject("created_at",OffsetDateTime.class));
        e.setUpdatedAt(rs.getObject("updated_at",OffsetDateTime.class));
        e.setDeletedFlag(rs.getObject("deleted_flag",Boolean.class));
        e.setUpdateCount(rs.getObject("update_count",Integer.class));
    }
}
