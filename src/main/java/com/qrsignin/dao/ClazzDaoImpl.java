package com.qrsignin.dao;

import com.qrsignin.model.Clazz;
import com.qrsignin.util.JDBCUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 班级DAO实现类
 *
 * 【JDBC操作的核心流程】
 * 1. 获取连接 Connection
 * 2. 创建预处理语句 PreparedStatement（防止SQL注入）
 * 3. 设置参数并执行
 * 4. 处理结果集 ResultSet
 * 5. 关闭资源
 *
 * 【关键安全措施】PreparedStatement 防止SQL注入
 *
 * 错误写法（字符串拼接）：
 *   String sql = "SELECT * FROM clazz WHERE name = '" + name + "'";
 *   如果 name = "'; DROP TABLE clazz; --" 就会执行恶意SQL！
 *
 * 正确写法（PreparedStatement参数化查询）：
 *   String sql = "SELECT * FROM clazz WHERE name = ?";
 *   pstmt.setString(1, name);
 * 数据库驱动会自动对参数进行转义，杜绝SQL注入风险。
 */
public class ClazzDaoImpl implements ClazzDao {

    @Override
    public int insert(Clazz clazz) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "INSERT INTO clazz(name, description) VALUES(?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, clazz.getName());
            pstmt.setString(2, clazz.getDescription());
            return pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
        return 0;
    }

    @Override
    public int deleteById(Integer id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "DELETE FROM clazz WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
        return 0;
    }

    @Override
    public int update(Clazz clazz) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "UPDATE clazz SET name = ?, description = ? WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, clazz.getName());
            pstmt.setString(2, clazz.getDescription());
            pstmt.setInt(3, clazz.getId());
            return pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
        return 0;
    }

    @Override
    public Clazz selectById(Integer id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT id, name, description, create_time FROM clazz WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return null;
    }

    @Override
    public List<Clazz> selectAll() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Clazz> list = new ArrayList<>();
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT id, name, description, create_time FROM clazz ORDER BY id DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return list;
    }

    @Override
    public Clazz selectByName(String name) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT id, name, description, create_time FROM clazz WHERE name = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return null;
    }

    /**
     * 将ResultSet的当前行映射为Clazz对象
     *
     * 这是ORM（Object-Relational Mapping）的简化版本。
     * 数据库中的"行"→ Java中的"对象"
     * 数据库中的"列"→ Java中的"属性"
     *
     * 提取为单独方法的好处：
     *   1. 避免在多个查询方法中重复相同的映射代码（DRY原则）
     *   2. 如果表结构变化，只需要改这一个方法
     */
    private Clazz mapRow(ResultSet rs) throws Exception {
        Clazz clazz = new Clazz();
        clazz.setId(rs.getInt("id"));
        clazz.setName(rs.getString("name"));
        clazz.setDescription(rs.getString("description"));
        clazz.setCreateTime(rs.getString("create_time"));
        return clazz;
    }
}
