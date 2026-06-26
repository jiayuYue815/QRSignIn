package com.qrsignin.dao;

import com.qrsignin.model.Student;

import java.util.List;

/**
 * 学生DAO接口
 */
public interface StudentDao {

    int insert(Student student);

    int deleteById(Integer id);

    int update(Student student);

    Student selectById(Integer id);

    /** 根据学号查询学生 */
    Student selectByStudentNo(String studentNo);

    /** 查询指定班级的所有学生 */
    List<Student> selectByClazzId(Integer clazzId);

    /** 查询所有学生 */
    List<Student> selectAll();

    /** 统计指定班级的学生人数 */
    int countByClazzId(Integer clazzId);
}
