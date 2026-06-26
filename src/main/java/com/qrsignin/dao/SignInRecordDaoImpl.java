package com.qrsignin.dao;

import com.qrsignin.model.SignInRecord;
import com.qrsignin.util.JDBCUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 签到记录DAO实现类
 */
public class SignInRecordDaoImpl implements SignInRecordDao {

    @Override
    public int insert(SignInRecord record) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "INSERT INTO sign_in_record(session_id, student_id, ip_address) VALUES(?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, record.getSessionId());
            pstmt.setInt(2, record.getStudentId());
            pstmt.setString(3, record.getIpAddress());
            return pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
        return 0;
    }

    @Override
    public List<SignInRecord> selectBySessionId(Integer sessionId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignInRecord> list = new ArrayList<>();
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT r.id, r.session_id, r.student_id, r.sign_time, r.ip_address, "
                    + "s.student_no, s.name AS student_name, "
                    + "ss.title AS session_title "
                    + "FROM sign_in_record r "
                    + "LEFT JOIN student s ON r.student_id = s.id "
                    + "LEFT JOIN sign_in_session ss ON r.session_id = ss.id "
                    + "WHERE r.session_id = ? ORDER BY r.sign_time";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, sessionId);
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
    public boolean existsBySessionAndStudent(Integer sessionId, Integer studentId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM sign_in_record WHERE session_id = ? AND student_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, sessionId);
            pstmt.setInt(2, studentId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return false;
    }

    @Override
    public int countBySessionId(Integer sessionId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT COUNT(*) FROM sign_in_record WHERE session_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, sessionId);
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

    @Override
    public List<SignInRecord> selectAbsentBySessionId(Integer sessionId, Integer clazzId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignInRecord> list = new ArrayList<>();
        try {
            conn = JDBCUtil.getConnection();
            // 查询未签到的学生：在班级中但不在签到记录中的学生
            String sql = "SELECT s.id, s.student_no, s.name AS student_name "
                    + "FROM student s "
                    + "WHERE s.clazz_id = ? "
                    + "AND s.id NOT IN ("
                    + "  SELECT r.student_id FROM sign_in_record r WHERE r.session_id = ?"
                    + ") "
                    + "ORDER BY s.student_no";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clazzId);
            pstmt.setInt(2, sessionId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                SignInRecord record = new SignInRecord();
                record.setStudentId(rs.getInt("id"));
                record.setStudentNo(rs.getString("student_no"));
                record.setStudentName(rs.getString("student_name"));
                list.add(record);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(rs, pstmt, conn);
        }
        return list;
    }

    private SignInRecord mapRow(ResultSet rs) throws Exception {
        SignInRecord record = new SignInRecord();
        record.setId(rs.getInt("id"));
        record.setSessionId(rs.getInt("session_id"));
        record.setStudentId(rs.getInt("student_id"));
        record.setSignTime(rs.getString("sign_time"));
        record.setIpAddress(rs.getString("ip_address"));
        record.setStudentNo(rs.getString("student_no"));
        record.setStudentName(rs.getString("student_name"));
        record.setSessionTitle(rs.getString("session_title"));
        return record;
    }
}
