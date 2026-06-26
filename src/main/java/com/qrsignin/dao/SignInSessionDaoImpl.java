package com.qrsignin.dao;

import com.qrsignin.model.SignInSession;
import com.qrsignin.util.JDBCUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 签到会话DAO实现类
 */
public class SignInSessionDaoImpl implements SignInSessionDao {

    @Override
    public int insert(SignInSession session) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "INSERT INTO sign_in_session(title, clazz_id, token, status) VALUES(?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, session.getTitle());
            pstmt.setInt(2, session.getClazzId());
            pstmt.setString(3, session.getToken());
            pstmt.setInt(4, session.getStatus());
            return pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
        return 0;
    }

    @Override
    public SignInSession selectByToken(String token) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT ss.id, ss.title, ss.clazz_id, ss.token, ss.status, "
                    + "ss.start_time, ss.end_time, ss.create_time, "
                    + "c.name AS clazz_name "
                    + "FROM sign_in_session ss LEFT JOIN clazz c ON ss.clazz_id = c.id "
                    + "WHERE ss.token = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, token);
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
    public SignInSession selectById(Integer id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT ss.id, ss.title, ss.clazz_id, ss.token, ss.status, "
                    + "ss.start_time, ss.end_time, ss.create_time, "
                    + "c.name AS clazz_name "
                    + "FROM sign_in_session ss LEFT JOIN clazz c ON ss.clazz_id = c.id "
                    + "WHERE ss.id = ?";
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
    public List<SignInSession> selectByClazzId(Integer clazzId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignInSession> list = new ArrayList<>();
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT ss.id, ss.title, ss.clazz_id, ss.token, ss.status, "
                    + "ss.start_time, ss.end_time, ss.create_time, "
                    + "c.name AS clazz_name "
                    + "FROM sign_in_session ss LEFT JOIN clazz c ON ss.clazz_id = c.id "
                    + "WHERE ss.clazz_id = ? ORDER BY ss.create_time DESC";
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
    public int updateStatus(Integer id, Integer status) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql;
            if (status == SignInSession.STATUS_IN_PROGRESS) {
                // 开始签到：更新状态为进行中，记录开始时间
                sql = "UPDATE sign_in_session SET status = ?, start_time = NOW() WHERE id = ?";
            } else if (status == SignInSession.STATUS_ENDED) {
                // 结束签到：更新状态为已结束，记录结束时间
                sql = "UPDATE sign_in_session SET status = ?, end_time = NOW() WHERE id = ?";
            } else {
                sql = "UPDATE sign_in_session SET status = ? WHERE id = ?";
            }
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
        return 0;
    }

    @Override
    public int updateToken(Integer id, String newToken) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = JDBCUtil.getConnection();
            String sql = "UPDATE sign_in_session SET token = ? WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newToken);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            JDBCUtil.close(pstmt, conn);
        }
        return 0;
    }

    @Override
    public List<SignInSession> selectAll() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<SignInSession> list = new ArrayList<>();
        try {
            conn = JDBCUtil.getConnection();
            String sql = "SELECT ss.id, ss.title, ss.clazz_id, ss.token, ss.status, "
                    + "ss.start_time, ss.end_time, ss.create_time, "
                    + "c.name AS clazz_name "
                    + "FROM sign_in_session ss LEFT JOIN clazz c ON ss.clazz_id = c.id "
                    + "ORDER BY ss.create_time DESC";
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

    private SignInSession mapRow(ResultSet rs) throws Exception {
        SignInSession session = new SignInSession();
        session.setId(rs.getInt("id"));
        session.setTitle(rs.getString("title"));
        session.setClazzId(rs.getInt("clazz_id"));
        session.setToken(rs.getString("token"));
        session.setStatus(rs.getInt("status"));
        session.setStartTime(rs.getString("start_time"));
        session.setEndTime(rs.getString("end_time"));
        session.setCreateTime(rs.getString("create_time"));
        session.setClazzName(rs.getString("clazz_name"));
        return session;
    }
}
