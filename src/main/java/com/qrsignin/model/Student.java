package com.qrsignin.model;

import java.io.Serializable;

/**
 * 学生实体类
 *
 * 对应数据库 student 表。
 * 学生与班级之间是多对一关系：一个班级有多个学生，一个学生只属于一个班级。
 * 这里通过 clazzId 字段体现关联关系（外键映射）。
 */
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 学生ID，对应数据库主键 */
    private Integer id;

    /** 学号，唯一标识一个学生 */
    private String studentNo;

    /** 学生姓名 */
    private String name;

    /** 所属班级ID（外键） */
    private Integer clazzId;

    /** 创建时间 */
    private String createTime;

    /** 所属班级名称（非数据库字段，用于页面展示的冗余数据） */
    private String clazzName;

    public Student() {
    }

    public Student(String studentNo, String name, Integer clazzId) {
        this.studentNo = studentNo;
        this.name = name;
        this.clazzId = clazzId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getClazzId() {
        return clazzId;
    }

    public void setClazzId(Integer clazzId) {
        this.clazzId = clazzId;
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

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", studentNo='" + studentNo + '\'' +
                ", name='" + name + '\'' +
                ", clazzId=" + clazzId +
                ", clazzName='" + clazzName + '\'' +
                '}';
    }
}
