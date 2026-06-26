package com.qrsignin.model;

import java.io.Serializable;

/**
 * 班级实体类
 *
 * 对应数据库 clazz 表。
 * 体现面向对象的封装思想：将班级的属性（id, name, description, createTime）
 * 和行为（getter/setter）封装在一个类中。
 */
public class Clazz implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 班级ID，对应数据库主键 */
    private Integer id;

    /** 班级名称 */
    private String name;

    /** 班级描述 */
    private String description;

    /** 创建时间 */
    private String createTime;

    public Clazz() {
    }

    public Clazz(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Clazz{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", createTime='" + createTime + '\'' +
                '}';
    }
}
