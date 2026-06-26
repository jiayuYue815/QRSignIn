package com.qrsignin.dao;

import com.qrsignin.model.Admin;
import com.qrsignin.util.JDBCUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 管理员DAO实现类
 *
 * 【JDBC查询流程】
 * 1. 从连接池获取连接 Connection
 * 2. 创建 PreparedStatement（预编译SQL，防SQL注入）
 * 3. 设置参数并执行查询
 * 4. 处理 ResultSet 结果集
 * 5. 关闭资源（归还连接）
 */
public class AdminDaoImpl implements AdminDao {

    @Override
    public Admin selectByUsername(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            // 使用?占位符，防止SQL注入攻击
            String sql = "SELECT id, username, password, create_time FROM admin WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                Admin admin = new Admin();
                admin.setId(rs.getInt("id"));
                admin.setUsername(rs.getString("username"));
                admin.setPassword(rs.getString("password"));
                admin.setCreateTime(rs.getString("create_time"));
                return admin;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return null;
    }
}
