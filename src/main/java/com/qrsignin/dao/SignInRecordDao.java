package com.qrsignin.dao;

import com.qrsignin.model.SignInRecord;

import java.util.List;

/**
 * 签到记录DAO接口
 */
public interface SignInRecordDao {

    /** 学生签到（插入一条签到记录） */
    int insert(SignInRecord record);

    /** 查询某次签到会话的所有记录 */
    List<SignInRecord> selectBySessionId(Integer sessionId);

    /** 查询某学生在某次签到中是否已签到（防重复签到） */
    boolean existsBySessionAndStudent(Integer sessionId, Integer studentId);

    /** 统计某次签到会话的已签到人数 */
    int countBySessionId(Integer sessionId);

    /** 查询某次签到会话中未签到的学生列表（用于统计缺勤） */
    List<SignInRecord> selectAbsentBySessionId(Integer sessionId, Integer clazzId);
}
