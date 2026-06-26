package com.qrsignin.dao;

import com.qrsignin.model.Student;
import com.qrsignin.util.JDBCUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生DAO实现类
 */
public class StudentDaoImpl implements StudentDao {

    @Override
    public int insert(Student student) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "INSERT INTO student(student_no, name, clazz_id) VALUES(?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, student.getStudentNo());
            pstmt.setString(2, student.getName());
            pstmt.setInt(3, student.getClazzId());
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
            String sql = "DELETE FROM student WHERE id = ?";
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
    public int update(Student student) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "UPDATE student SET student_no = ?, name = ?, clazz_id = ? WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, student.getStudentNo());
            pstmt.setString(2, student.getName());
            pstmt.setInt(3, student.getClazzId());
            pstmt.setInt(4, student.getId());
            return pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
        return 0;
    }

    @Override
    public Student selectById(Integer id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT s.id, s.student_no, s.name, s.clazz_id, s.create_time, "
                    + "c.name AS clazz_name "
                    + "FROM student s LEFT JOIN clazz c ON s.clazz_id = c.id "
                    + "WHERE s.id = ?";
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
    public Student selectByStudentNo(String studentNo) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT s.id, s.student_no, s.name, s.clazz_id, s.create_time, "
                    + "c.name AS clazz_name "
                    + "FROM student s LEFT JOIN clazz c ON s.clazz_id = c.id "
                    + "WHERE s.student_no = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentNo);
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
    public List<Student> selectByClazzId(Integer clazzId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Student> list = new ArrayList<>();
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT s.id, s.student_no, s.name, s.clazz_id, s.create_time, "
                    + "c.name AS clazz_name "
                    + "FROM student s LEFT JOIN clazz c ON s.clazz_id = c.id "
                    + "WHERE s.clazz_id = ? ORDER BY s.student_no";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clazzId);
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
    public List<Student> selectAll() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Student> list = new ArrayList<>();
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT s.id, s.student_no, s.name, s.clazz_id, s.create_time, "
                    + "c.name AS clazz_name "
                    + "FROM student s LEFT JOIN clazz c ON s.clazz_id = c.id "
                    + "ORDER BY s.student_no";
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
    public int countByClazzId(Integer clazzId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM student WHERE clazz_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clazzId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return 0;
    }

    private Student mapRow(ResultSet rs) throws Exception {
        Student student = new Student();
        student.setId(rs.getInt("id"));
        student.setStudentNo(rs.getString("student_no"));
        student.setName(rs.getString("name"));
        student.setClazzId(rs.getInt("clazz_id"));
        student.setCreateTime(rs.getString("create_time"));
        student.setClazzName(rs.getString("clazz_name"));
        return student;
    }
}
