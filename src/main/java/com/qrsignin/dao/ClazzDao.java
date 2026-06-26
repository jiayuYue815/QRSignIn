package com.qrsignin.dao;

import com.qrsignin.model.Clazz;

import java.util.List;

/**
 * 班级DAO接口
 *
 * 【设计模式】DAO模式（Data Access Object）
 *
 * DAO模式的核心思想：将数据访问逻辑与业务逻辑分离。
 *
 * 为什么需要接口？
 *   1. 面向接口编程，而非面向实现编程（依赖倒置原则）
 *   2. 如果将来要从MySQL切换到Oracle，只需要写一个新的实现类
 *   3. 方便单元测试——可以用Mock实现替代真实数据库
 *   4. 接口定义了"做什么"，实现类定义了"怎么做"，职责清晰
 */
public interface ClazzDao {

    /**
     * 新增班级
     * @param clazz 班级对象
     * @return 影响的行数
     */
    int insert(Clazz clazz);

    /**
     * 根据ID删除班级
     * @param id 班级ID
     * @return 影响的行数
     */
    int deleteById(Integer id);

    /**
     * 更新班级信息
     * @param clazz 班级对象（必须含id）
     * @return 影响的行数
     */
    int update(Clazz clazz);

    /**
     * 根据ID查询班级
     * @param id 班级ID
     * @return 班级对象，不存在返回null
     */
    Clazz selectById(Integer id);

    /**
     * 查询所有班级
     * @return 班级列表
     */
    List<Clazz> selectAll();

    /**
     * 根据名称查询班级（用于校验重名）
     * @param name 班级名称
     * @return 班级对象，不存在返回null
     */
    Clazz selectByName(String name);
}
