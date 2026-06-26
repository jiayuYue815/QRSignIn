package com.qrsignin.service;

import com.qrsignin.dao.ClazzDao;
import com.qrsignin.dao.ClazzDaoImpl;
import com.qrsignin.dao.SignInRecordDao;
import com.qrsignin.dao.SignInRecordDaoImpl;
import com.qrsignin.dao.SignInSessionDao;
import com.qrsignin.dao.SignInSessionDaoImpl;
import com.qrsignin.dao.StudentDao;
import com.qrsignin.dao.StudentDaoImpl;
import com.qrsignin.model.*;

import java.util.List;

/**
 * 签到业务逻辑服务类
 *
 * 【设计思想】Service层 - 业务逻辑的编排者
 *
 * Servlet（控制器）→ Service（业务逻辑）→ DAO（数据访问）
 *
 * Service层的作用：
 *   1. 编排多个DAO的调用（如签到时需要查学生、查会话、插记录）
 *   2. 封装业务规则（如签到前要检查：会话是否进行中？学生是否已签到？）
 *   3. 事务管理（多个DAO操作要么全部成功，要么全部回滚）
 *
 * 这样Servlet只负责"接收请求、调用Service、返回响应"，
 * 业务逻辑集中在Service中，职责清晰，便于测试和维护。
 */
public class SignInService {

    // ---- DAO 实例（通过接口类型引用实现类，体现面向接口编程） ----
    private final ClazzDao clazzDao = new ClazzDaoImpl();
    private final StudentDao studentDao = new StudentDaoImpl();
    private final SignInSessionDao sessionDao = new SignInSessionDaoImpl();
    private final SignInRecordDao recordDao = new SignInRecordDaoImpl();

    // ===================== 班级管理 =====================

    public List<Clazz> listAllClazzes() {
        return clazzDao.selectAll();
    }

    public Clazz getClazzById(Integer id) {
        return clazzDao.selectById(id);
    }

    public boolean addClazz(Clazz clazz) {
        // 业务规则：班级名称不能重复
        Clazz existing = clazzDao.selectByName(clazz.getName());
        if (existing != null) {
            return false;
        }
        return clazzDao.insert(clazz) > 0;
    }

    public boolean deleteClazz(Integer id) {
        return clazzDao.deleteById(id) > 0;
    }

    // ===================== 学生管理 =====================

    public List<Student> listStudentsByClazz(Integer clazzId) {
        return studentDao.selectByClazzId(clazzId);
    }

    public Student getStudentByNo(String studentNo) {
        return studentDao.selectByStudentNo(studentNo);
    }

    public boolean addStudent(Student student) {
        // 业务规则：学号不能重复
        Student existing = studentDao.selectByStudentNo(student.getStudentNo());
        if (existing != null) {
            return false;
        }
        return studentDao.insert(student) > 0;
    }

    public int countStudentsByClazz(Integer clazzId) {
        return studentDao.countByClazzId(clazzId);
    }

    // ===================== 签到会话管理 =====================

    /**
     * 创建签到会话
     *
     * 【业务流程】
     * 1. 生成唯一Token
     * 2. 创建SignInSession对象
     * 3. 持久化到数据库
     *
     * @return 创建成功的SignInSession（含生成的token），失败返回null
     */
    public SignInSession createSession(String title, Integer clazzId) {
        SignInSession session = new SignInSession();
        session.setTitle(title);
        session.setClazzId(clazzId);
        session.setToken(com.qrsignin.util.QRCodeUtil.generateToken());
        session.setStatus(SignInSession.STATUS_NOT_STARTED);

        if (sessionDao.insert(session) > 0) {
            return sessionDao.selectByToken(session.getToken());
        }
        return null;
    }

    /**
     * 开始签到
     * 将会话状态从"未开始"改为"进行中"
     */
    public boolean startSession(Integer sessionId) {
        SignInSession session = sessionDao.selectById(sessionId);
        if (session == null || session.getStatus() != SignInSession.STATUS_NOT_STARTED) {
            return false;
        }
        return sessionDao.updateStatus(sessionId, SignInSession.STATUS_IN_PROGRESS) > 0;
    }

    /**
     * 结束签到
     * 将会话状态从"进行中"改为"已结束"
     */
    public boolean endSession(Integer sessionId) {
        SignInSession session = sessionDao.selectById(sessionId);
        if (session == null || session.getStatus() != SignInSession.STATUS_IN_PROGRESS) {
            return false;
        }
        return sessionDao.updateStatus(sessionId, SignInSession.STATUS_ENDED) > 0;
    }

    public SignInSession getSessionByToken(String token) {
        return sessionDao.selectByToken(token);
    }

    public SignInSession getSessionById(Integer id) {
        return sessionDao.selectById(id);
    }

    /**
     * 刷新签到会话的Token（动态二维码核心功能）
     *
     * 【动态二维码原理】
     * 每次刷新时生成新的UUID token并更新数据库，
     * 旧token立即失效，旧二维码扫出来的链接无法再签到。
     * 这样可以防止学生截图转发二维码给别人代签。
     *
     * @param sessionId 签到会话ID
     * @return 更新后的SignInSession（含新token），失败返回null
     */
    public SignInSession refreshToken(Integer sessionId) {
        SignInSession session = sessionDao.selectById(sessionId);
        if (session == null || session.getStatus() != SignInSession.STATUS_IN_PROGRESS) {
            return null;
        }
        String newToken = com.qrsignin.util.QRCodeUtil.generateToken();
        if (sessionDao.updateToken(sessionId, newToken) > 0) {
            return sessionDao.selectById(sessionId);
        }
        return null;
    }

    public List<SignInSession> listSessionsByClazz(Integer clazzId) {
        return sessionDao.selectByClazzId(clazzId);
    }

    // ===================== 签到记录管理 =====================

    /**
     * 学生签到 - 核心业务方法
     *
     * 【业务规则校验】签到前必须依次检查：
     * 1. 签到会话是否存在
     * 2. 签到会话是否正在进行中
     * 3. 学号对应的学生是否存在
     * 4. 学生是否属于该签到会话的班级
     * 5. 学生是否已经签过到（防重复签到）
     *
     * 任何一条不满足，都返回包含错误信息的Result对象。
     * 只有全部通过，才执行签到（插入签到记录）。
     *
     * @param token    签到令牌
     * @param studentNo 学号
     * @param ipAddress 签到IP
     * @return 签到结果
     */
    public Result<String> signIn(String token, String studentNo, String ipAddress) {
        // 1. 检查签到会话
        SignInSession session = sessionDao.selectByToken(token);
        if (session == null) {
            return Result.error(404, "签到链接无效");
        }

        // 2. 检查签到是否正在进行中
        if (!session.isInProgress()) {
            if (session.isEnded()) {
                return Result.error(400, "签到已结束");
            } else {
                return Result.error(400, "签到尚未开始");
            }
        }

        // 3. 检查学生是否存在
        Student student = studentDao.selectByStudentNo(studentNo);
        if (student == null) {
            return Result.error(404, "学号不存在，请检查后重试");
        }

        // 4. 检查学生是否属于该班级
        if (!student.getClazzId().equals(session.getClazzId())) {
            return Result.error(403, "您不属于该签到班级");
        }

        // 5. 检查是否重复签到
        if (recordDao.existsBySessionAndStudent(session.getId(), student.getId())) {
            return Result.error(400, "您已经签过到了，无需重复签到");
        }

        // 6. 执行签到
        SignInRecord record = new SignInRecord();
        record.setSessionId(session.getId());
        record.setStudentId(student.getId());
        record.setIpAddress(ipAddress);

        if (recordDao.insert(record) > 0) {
            return Result.success("签到成功！" + student.getName() + "，欢迎！",
                    student.getName());
        }

        return Result.error("签到失败，请稍后重试");
    }

    /**
     * 获取签到统计信息
     */
    public List<SignInRecord> getSignInRecords(Integer sessionId) {
        return recordDao.selectBySessionId(sessionId);
    }

    /**
     * 获取缺勤学生列表
     */
    public List<SignInRecord> getAbsentStudents(Integer sessionId, Integer clazzId) {
        return recordDao.selectAbsentBySessionId(sessionId, clazzId);
    }

    /**
     * 统计某次签到的已签人数
     */
    public int countSignedIn(Integer sessionId) {
        return recordDao.countBySessionId(sessionId);
    }
}
