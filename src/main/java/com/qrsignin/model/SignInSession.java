package com.qrsignin.model;

import java.io.Serializable;

/**
 * 签到会话实体类
 *
 * 对应数据库 sign_in_session 表。
 * 一次签到活动 = 一个签到会话（SignInSession）。
 *
 * 核心安全设计 —— Token（令牌）机制：
 * 每次签到会话都有一个唯一的 token，这个 token 被编码到二维码中。
 * 学生扫码签到时，URL 中携带 token，服务器通过 token 找到对应的签到会话。
 * 这样做的好处：
 *   1. 防伪造：不知道 token 的人无法伪造签到链接
 *   2. 防重放：每次签到会话的 token 不同，旧的二维码无法再用于签到
 *   3. 可过期：签到会话有状态（未开始/进行中/已结束），过期的二维码自动失效
 */
public class SignInSession implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 签到会话ID */
    private Integer id;

    /** 签到标题（如"第3次课签到"） */
    private String title;

    /** 班级ID（外键） */
    private Integer clazzId;

    /**
     * 签到令牌 —— 核心安全字段
     * 这是一个随机生成的字符串，编码进二维码的URL中。
     * 学生扫码后，浏览器发送的请求中包含此token，
     * 服务器通过token查找对应的签到会话。
     */
    private String token;

    /** 签到状态：0-未开始，1-进行中，2-已结束 */
    private Integer status;

    /** 签到开始时间 */
    private String startTime;

    /** 签到结束时间 */
    private String endTime;

    /** 创建时间 */
    private String createTime;

    /** 班级名称（非数据库字段，用于页面展示） */
    private String clazzName;

    /** 该会话的已签到人数（非数据库字段，统计用） */
    private int signedCount;

    /** 该会话对应班级的总人数（非数据库字段，统计用） */
    private int totalCount;

    // ---- 状态常量 ----
    public static final int STATUS_NOT_STARTED = 0;
    public static final int STATUS_IN_PROGRESS = 1;
    public static final int STATUS_ENDED = 2;

    public SignInSession() {
    }

    /**
     * 判断签到是否正在进行
     * 这是将业务逻辑封装在实体类中的做法——对象不仅持有数据，还提供与自身相关的行为。
     */
    public boolean isInProgress() {
        return status != null && status == STATUS_IN_PROGRESS;
    }

    /**
     * 判断签到是否已结束
     */
    public boolean isEnded() {
        return status != null && status == STATUS_ENDED;
    }

    /**
     * 获取签到率的百分比
     * 将计算逻辑封装在实体类中，避免在 Servlet 中进行运算，
     * 体现"信息专家"原则：谁拥有数据，谁就负责与该数据相关的计算。
     */
    public double getSignInRate() {
        if (totalCount == 0) {
            return 0.0;
        }
        return (double) signedCount / totalCount * 100;
    }

    // ---- Getter / Setter ----

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getClazzId() {
        return clazzId;
    }

    public void setClazzId(Integer clazzId) {
        this.clazzId = clazzId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getClazzName() {
        return clazzName;
    }

    public void setClazzName(String clazzName) {
        this.clazzName = clazzName;
    }

    public int getSignedCount() {
        return signedCount;
    }

    public void setSignedCount(int signedCount) {
        this.signedCount = signedCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    @Override
    public String toString() {
        return "SignInSession{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", clazzId=" + clazzId +
                ", token='" + token + '\'' +
                ", status=" + status +
                ", startTime='" + startTime + '\'' +
                ", endTime='" + endTime + '\'' +
                '}';
    }
}
