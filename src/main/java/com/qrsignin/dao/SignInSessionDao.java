package com.qrsignin.dao;

import com.qrsignin.model.SignInSession;

import java.util.List;

/**
 * 签到会话DAO接口
 */
public interface SignInSessionDao {

    int insert(SignInSession session);

    /** 根据token查询签到会话（学生扫码签到时使用） */
    SignInSession selectByToken(String token);

    SignInSession selectById(Integer id);

    /** 查询指定班级的所有签到会话 */
    List<SignInSession> selectByClazzId(Integer clazzId);

    /** 更新签到状态（开始/结束签到） */
    int updateStatus(Integer id, Integer status);

    /** 更新签到会话的Token（动态二维码刷新时使用） */
    int updateToken(Integer id, String newToken);

    /** 查询所有签到会话 */
    List<SignInSession> selectAll();
}
