package com.qrsignin.util;

import com.alibaba.druid.pool.DruidDataSourceFactory;

import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC工具类 - 数据库连接管理
 *
 * 【核心原理】数据库连接池（Connection Pool）
 *
 * 传统方式：每次数据库操作都创建新连接 → 用完关闭。
 * 问题：创建TCP连接、验证密码等操作非常耗时（约100-200ms）。
 *
 * 连接池方式：程序启动时预先创建一批连接放在"池"中，
 * 需要时从池中取，用完归还给池（而不是真正关闭）。
 * 好处：复用连接，避免反复创建/销毁的开销。
 *
 * 我们使用阿里巴巴的Druid连接池，它是目前Java生态中最优秀的连接池之一。
 *
 * 【设计模式】单例模式
 * 整个应用只需要一个数据源（DataSource），因此使用静态代码块在类加载时
 * 唯一初始化一次，保证全局只有一个连接池实例。
 */
public class JDBCUtil {

    /** 全局唯一的数据库连接池 */
    private static DataSource dataSource;

    /**
     * 静态代码块 —— 类加载时执行，且只执行一次
     * 在这里读取配置文件并初始化Druid连接池
     */
    static {
        try {
            Properties props = new Properties();
            // 从classpath下读取数据库配置文件
            InputStream is = JDBCUtil.class.getClassLoader()
                    .getResourceAsStream("db.properties");
            if (is == null) {
                throw new RuntimeException("数据库配置文件 db.properties 未找到！");
            }
            props.load(is);
            // 使用Druid的工厂方法创建数据源
            dataSource = DruidDataSourceFactory.createDataSource(props);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("数据库连接池初始化失败！", e);
        }
    }

    /**
     * 获取数据库连接
     * 从连接池中获取一个可用连接。
     * 连接池会自动管理连接的创建、复用和销毁。
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * 获取数据源（供其他组件使用）
     */
    public static DataSource getDataSource() {
        return dataSource;
    }

    /**
     * 关闭资源 - 查询场景（有ResultSet）
     *
     * 【原理】JDBC资源释放的顺序必须是：ResultSet → PreparedStatement → Connection
     * 因为ResultSet依赖PreparedStatement，PreparedStatement依赖Connection。
     * 先关内层再关外层，避免依赖断裂。
     *
     * 注意：这里的 conn.close() 并不是真正关闭TCP连接，
     * 而是将连接归还给连接池，等待下次复用。
     */
    public static void close(ResultSet rs, PreparedStatement pstmt, Connection conn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (pstmt != null) {
            try {
                pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (conn != null) {
            try {
                conn.close(); // 归还给连接池，而非真正关闭
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 关闭资源 - 增删改场景（无ResultSet）
     */
    public static void close(PreparedStatement pstmt, Connection conn) {
        close(null, pstmt, conn);
    }
}
