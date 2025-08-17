package com.example.db;

import org.apache.commons.dbcp2.BasicDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DBUtil {
    private static final BasicDataSource dataSource = new BasicDataSource();

    static {
        Properties props = new Properties();
        try(InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if(in == null) throw new IllegalStateException("db.properties not found in classpath");
            props.load(in);
            dataSource.setUrl(props.getProperty("db.url"));
            dataSource.setUsername(props.getProperty("db.user"));
            dataSource.setPassword(props.getProperty("db.password"));
            dataSource.setInitialSize(2);
            dataSource.setMaxTotal(10);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
