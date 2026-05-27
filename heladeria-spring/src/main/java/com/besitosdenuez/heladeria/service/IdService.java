package com.besitosdenuez.heladeria.service;

import java.math.BigDecimal;
import java.util.function.Predicate;

import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.PersistenceContext;

@Service
public class IdService {
    @PersistenceContext
    private EntityManager entityManager;

    public synchronized Long nextId(String tableName, String columnName) {
        String sql = "SELECT NVL(MAX(" + columnName + "), 0) + 1 FROM " + tableName;
        Object value = entityManager.createNativeQuery(sql)
                .setFlushMode(FlushModeType.COMMIT)
                .getSingleResult();
        if (value instanceof BigDecimal decimal) {
            return decimal.longValue();
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(value));
    }

    public synchronized Long nextAvailableId(String tableName, String columnName, Predicate<Long> exists) {
        Long candidate = nextId(tableName, columnName);
        while (exists.test(candidate)) {
            candidate++;
        }
        return candidate;
    }
}
