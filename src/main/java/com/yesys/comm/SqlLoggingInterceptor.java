package com.yesys.comm;

import java.sql.Connection;
import java.time.temporal.TemporalAccessor;
import java.util.Date;
import java.util.List;

import org.apache.ibatis.executor.statement.RoutingStatementHandler;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Intercepts({
    @Signature(type = StatementHandler.class, method = "prepare", args = { Connection.class, Integer.class })
})
public class SqlLoggingInterceptor implements Interceptor {
    private static final Logger logger = LogManager.getLogger(SqlLoggingInterceptor.class);

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        BoundSql boundSql = statementHandler.getBoundSql();
        MetaObject handlerMetaObject = SystemMetaObject.forObject(statementHandler);
        String mappedStatementPath = statementHandler instanceof RoutingStatementHandler
                ? "delegate.mappedStatement" : "mappedStatement";
        MappedStatement mappedStatement = (MappedStatement) handlerMetaObject.getValue(mappedStatementPath);
        String queryId = mappedStatement.getId();
        String shortQueryId = queryId.substring(queryId.lastIndexOf('.') + 1);
        logger.info("SQL [{}] {}", shortQueryId,
                "updateSelf".equals(shortQueryId) ? boundSql.getSql().replaceAll("\\s+", " ").trim() : formatSql(boundSql, statementHandler.getParameterHandler().getParameterObject()));
        return invocation.proceed();
    }

    private String formatSql(BoundSql boundSql, Object parameterObject) {
        String sql = boundSql.getSql().replaceAll("\\s+", " ").trim();
        List<ParameterMapping> parameterMappings = boundSql.getParameterMappings();
        MetaObject metaObject = parameterObject == null ? null : SystemMetaObject.forObject(parameterObject);

        StringBuilder result = new StringBuilder(sql.length() + parameterMappings.size() * 8);
        int mappingIndex = 0;
        for (int index = 0; index < sql.length(); index++) {
            char character = sql.charAt(index);
            if (character == '?' && mappingIndex < parameterMappings.size()) {
                ParameterMapping mapping = parameterMappings.get(mappingIndex++);
                Object value = resolveValue(mapping.getProperty(), boundSql, parameterObject, metaObject);
                result.append(toSqlLiteral(value));
            } else {
                result.append(character);
            }
        }
        return result.toString();
    }

    private Object resolveValue(String property, BoundSql boundSql, Object parameterObject, MetaObject metaObject) {
        if (boundSql.hasAdditionalParameter(property)) {
            return boundSql.getAdditionalParameter(property);
        }
        if (metaObject == null) {
            return parameterObject;
        }
        return metaObject.hasGetter(property) ? metaObject.getValue(property) : parameterObject;
    }

    private String toSqlLiteral(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        if (value instanceof Date || value instanceof TemporalAccessor) {
            return "'" + value + "'";
        }
        if (value instanceof byte[]) {
            return "X'" + toHex((byte[]) value) + "'";
        }
        return "'" + value.toString().replace("'", "''") + "'";
    }

    private String toHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            hex.append(String.format("%02x", value));
        }
        return hex.toString();
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }
}