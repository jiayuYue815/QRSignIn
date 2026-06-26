package com.qrsignin.model;

/**
 * 管理员实体类
 *
 * 【实体类（Entity/Model/POJO）】
 * 实体类对应数据库中的一张表，类的属性对应表的字段。
 * 它是Java面向对象思想和关系型数据库之间的桥梁。
 *
 * Java中的对象 = 数据库中的记录（一行）
 * Admin对象  ↔  admin表中的一行
 * admin.username ↔  admin表的username列
 */
public class Admin {

    private Integer id;
    private String username;
    private String password;
    private String createTime;

    public Admin() {}

    public Admin(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "Admin{id=" + id + ", username='" + username + "'}";
    }
}
