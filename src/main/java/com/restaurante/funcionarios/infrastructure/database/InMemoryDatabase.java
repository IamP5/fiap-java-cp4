package com.restaurante.funcionarios.infrastructure.database;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public final class InMemoryDatabase {
    private static InMemoryDatabase instance;
    private final Map<String, Map<String, Object>> tables;

    private InMemoryDatabase() {
        this.tables = new ConcurrentHashMap<>();
        initializeTables();
    }

    public static synchronized InMemoryDatabase getInstance() {
        if (instance == null) {
            instance = new InMemoryDatabase();
        }
        return instance;
    }

    private void initializeTables() {
        tables.put("funcionarios", new ConcurrentHashMap<>());
        tables.put("departamentos", new ConcurrentHashMap<>());
    }

    public Map<String, Object> getTable(String tableName) {
        return tables.get(tableName);
    }

    public void put(String tableName, String key, Object value) {
        Map<String, Object> table = tables.get(tableName);
        if (table != null) {
            table.put(key, value);
        }
    }

    public Object get(String tableName, String key) {
        Map<String, Object> table = tables.get(tableName);
        return table != null ? table.get(key) : null;
    }

    public void remove(String tableName, String key) {
        Map<String, Object> table = tables.get(tableName);
        if (table != null) {
            table.remove(key);
        }
    }

    public boolean containsKey(String tableName, String key) {
        Map<String, Object> table = tables.get(tableName);
        return table != null && table.containsKey(key);
    }

    public void clearTable(String tableName) {
        Map<String, Object> table = tables.get(tableName);
        if (table != null) {
            table.clear();
        }
    }

    public void clearAll() {
        for (Map<String, Object> table : tables.values()) {
            table.clear();
        }
    }
}