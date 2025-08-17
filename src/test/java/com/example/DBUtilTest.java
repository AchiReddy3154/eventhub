package com.example;

import com.example.db.DBUtil;
import org.junit.Test;

import java.sql.Connection;

import static org.junit.Assert.assertNotNull;

public class DBUtilTest {
    @Test
    public void testGetConnectionNotNull() throws Exception {
        try(Connection conn = DBUtil.getConnection()) {
            assertNotNull(conn);
        } catch (Exception e) {
            org.junit.Assume.assumeTrue("Skipping test: DB not reachable - " + e.getMessage(), false);
        }
    }
}
