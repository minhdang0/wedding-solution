package com.invitation.repository;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Theo dõi cột được sửa cho Entity JDBC, kể cả bảng không có cột quy ước. */
public abstract class JdbcEntityBase {
    private final Map<String, Object> changedValues = new LinkedHashMap<>();

    protected final void markChanged(String column, Object value) {
        changedValues.put(column, value);
    }

    final Map<String, Object> getChangedValues() {
        return Collections.unmodifiableMap(changedValues);
    }

    public final void clearChanged() {
        changedValues.clear();
    }
}
