package com.qrsignin.dao;

import com.qrsignin.model.Admin;

/**
 * 管理员数据访问接口
 *
 * 【DAO模式（Data Access Object）】
 * 将数据库操作封装在DAO中，Service层只调用DAO的方法，
 * 不需要知道SQL怎么写、连接怎么管理。
 * 好处：换数据库时只需要换DAO实现，Service层不用改。
 */
public interface AdminDao {

    /**
     * 根据用户名查找管理员
     * 用于登录验证：先根据用户名查出记录，再比对密码
     * @param username 用户名
     * @return 管理员对象，未找到返回null
     */
    Admin selectByUsername(String username);
}
