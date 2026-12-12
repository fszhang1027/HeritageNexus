package com.sheng.heritagenexus.common.time;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

// 迁移期间同时读取历史 VARCHAR 日期、日期时间和 MySQL DATETIME，不做时区换算。
@MappedTypes(LocalDateTime.class)
public class LocalTimeHandler extends BaseTypeHandler<LocalDateTime> {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, LocalDateTime value, JdbcType type)
            throws SQLException {
        ps.setString(i, value.format(FORMAT));
    }

    private LocalDateTime parse(String raw) throws SQLException {
        if (raw == null || raw.isBlank()) return null;
        String value = raw.trim();
        try {
            return value.length() == 10 ? LocalDate.parse(value).atStartOfDay()
                    : LocalDateTime.parse(value.replace(' ', 'T'));
        } catch (DateTimeParseException ex) {
            throw new SQLException("日期格式错误，请检查历史时间字段", ex);
        }
    }

    @Override
    public LocalDateTime getNullableResult(ResultSet rs, String name) throws SQLException {
        return parse(rs.getString(name));
    }

    @Override
    public LocalDateTime getNullableResult(ResultSet rs, int index) throws SQLException {
        return parse(rs.getString(index));
    }

    @Override
    public LocalDateTime getNullableResult(CallableStatement cs, int index) throws SQLException {
        return parse(cs.getString(index));
    }
}
