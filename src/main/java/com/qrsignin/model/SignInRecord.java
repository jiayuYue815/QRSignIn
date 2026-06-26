package com.qrsignin.model;

import java.io.Serializable;

/**
 * 签到记录实体类
 *
 * 对应数据库 sign_in_record 表。
 * 一条记录代表某次签到会话中某位学生的签到行为。
 *
 * 实体关系：
 *   SignInSession (1) -----> (N) SignInRecord   一个签到会话有多条签到记录
 *   Student       (1) -----> (N) SignInRecord   一个学生有多条签到记录
 *
 * 通过 sessionId 和 studentId 两个外键实现关联。
 * 数据库层面有唯一约束 (session_id, student_id)，确保同一个学生在同一次签到中只能签到一次。
 */
public class SignInRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 签到记录ID */
    private Integer id;

    /** 签到会话ID（外键） */
    private Integer sessionId;

    /** 学生ID（外键） */
    private Integer studentId;

    /** 签到时间 */
    private String signTime;

    /** 签到时使用的IP地址 */
    private String ipAddress;

    // ---- 非数据库字段，用于页面展示 ----

    /** 学生姓名 */
    private String studentName;

    /** 学号 */
    private String studentNo;

    /** 签到会话标题 */
    private String sessionTitle;

    public SignInRecord() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSessionId() {
        return sessionId;
    }

    public void setSessionId(Integer sessionId) {
        this.sessionId = sessionId;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getSignTime() {
        return signTime;
    }

    public void setSignTime(String signTime) {
        this.signTime = signTime;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getSessionTitle() {
        return sessionTitle;
    }

    public void setSessionTitle(String sessionTitle) {
        this.sessionTitle = sessionTitle;
    }

    @Override
    public String toString() {
        return "SignInRecord{" +
                "id=" + id +
                ", sessionId=" + sessionId +
                ", studentId=" + studentId +
                ", signTime='" + signTime + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", studentName='" + studentName + '\'' +
                '}';
    }
}
