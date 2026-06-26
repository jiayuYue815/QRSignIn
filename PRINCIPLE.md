# 二维码签到系统 - 代码原理详解

## 一、系统架构总览

```
浏览器 ──HTTP──→ Servlet(控制器) ──调用──→ Service(业务逻辑) ──调用──→ DAO(数据访问) ──SQL──→ MySQL
   │                │                        │                         │
   │                ↓                        ↓                         ↓
   │           转发到JSP              编排业务规则              PreparedStatement
   │           (视图渲染)             事务控制                  结果集映射
   │                │                        │                         │
   └────────────────┘                        │                         │
          HTTP响应                            │                         │
```

这是经典的 **MVC三层架构**：

| 层次 | 职责 | 本项目对应的包 |
|------|------|--------------|
| **Model**（模型） | 数据载体 + 业务数据 | `com.qrsignin.model` |
| **View**（视图） | 页面展示 | `webapp/pages/*.jsp` |
| **Controller**（控制器） | 接收请求、调度 | `com.qrsignin.servlet` |
| **Service**（业务层） | 业务逻辑编排 | `com.qrsignin.service` |
| **DAO**（数据访问层） | 数据库CRUD | `com.qrsignin.dao` |
| **Util**（工具层） | 通用工具方法 | `com.qrsignin.util` |

---

## 二、核心原理1：二维码签到的工作原理

### 2.1 什么是二维码？

二维码(QR Code)本质上就是**文本信息的图形化编码**。你可以把它理解为一个"可视化的超链接"：

```
文本内容："http://192.168.1.100:8080/QRSignIn/sign?token=a1b2c3d4e5f6"
   ↓  QR编码算法
二维码图片（黑白像素矩阵）
   ↓  手机摄像头扫描
还原出文本内容
   ↓  浏览器打开URL
签到页面
```

### 2.2 Token令牌机制（安全核心）

**问题**：如果二维码中的URL只是一个简单的`/sign`，那任何人都可以直接访问这个URL签到，不需要扫码，这就不安全了。

**解决方案**：每次签到会话生成一个唯一的随机Token，编码到URL中：

```
URL = http://服务器地址/QRSignIn/sign?token=a1b2c3d4e5f6...
```

Token的三重安全作用：

| 安全威胁 | Token如何防御 |
|---------|-------------|
| **伪造签到链接** | Token是UUID随机生成的，不可预测 |
| **旧二维码重用** | 每次签到会话Token不同，旧二维码失效 |
| **过期二维码** | 签到结束后会话状态变为"已结束"，Token对应的签到关闭 |

### 2.3 签到完整时序流程

```
教师端                                     服务器                                     学生端
  │                                          │                                          │
  │──创建签到会话──→│                                          │
  │                  生成Token，存入数据库             │
  │          ←返回session(含token)──│                                          │
  │                                          │                                          │
  │──开始签到────→│                                          │
  │                  更新状态为"进行中"               │
  │                                          │                                          │
  │──请求二维码──→│                                          │
  │                  用token构建URL                     │
  │                  将URL编码为QR图片                   │
  │          ←返回Base64图片──│                                          │
  │                                          │                                          │
  │   展示二维码给教室投影                    │                                          │
  │                                          │                                          │
  │                                          │          ←扫描二维码──│
  │                                          │          浏览器打开URL    │
  │                                          │──GET /sign?token=xxx──→│
  │                                          │          ←请求签到页面─│
  │                                          │                                          │
  │                                          │          输入学号提交    │
  │                                          │←──POST /sign──────────│
  │                                          │  1. 查token→签到会话   │
  │                                          │  2. 检查状态是否进行中  │
  │                                          │  3. 查学号→学生信息    │
  │                                          │  4. 检查班级是否匹配   │
  │                                          │  5. 检查是否重复签到   │
  │                                          │  6. 插入签到记录       │
  │                                          │──────返回签到结果──→│
  │                                          │                                          │
  │──结束签到────→│                                          │
  │                  更新状态为"已结束"               │
  │                  后续扫码会提示"签到已结束"          │
```

---

## 三、核心原理2：DAO模式（数据访问对象）

### 3.1 为什么需要DAO模式？

**没有DAO的代码**（Servlet中直接写SQL）：
```java
// Servlet中混杂了HTTP处理和SQL操作，职责不清
protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
    String name = req.getParameter("name");
    Connection conn = DriverManager.getConnection(...);  // SQL混在Servlet里
    PreparedStatement pstmt = conn.prepareStatement("INSERT INTO clazz...");
    pstmt.setString(1, name);
    pstmt.executeUpdate();
    // ... 如果另一个Servlet也需要插入班级，就要复制这段代码
}
```

**使用DAO的代码**（职责分离）：
```java
// Servlet只负责HTTP
protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
    String name = req.getParameter("name");
    Clazz clazz = new Clazz(name, null);
    clazzDao.insert(clazz);  // 数据库操作委托给DAO
}

// DAO专门负责数据库操作，可被多个Servlet复用
public class ClazzDaoImpl implements ClazzDao {
    public int insert(Clazz clazz) {
        // 专注的数据库操作代码
    }
}
```

### 3.2 DAO接口的意义

```java
public interface ClazzDao {       // 接口：定义"做什么"
    int insert(Clazz clazz);
    int deleteById(Integer id);
    Clazz selectById(Integer id);
    // ...
}

public class ClazzDaoImpl implements ClazzDao {  // 实现类：定义"怎么做"
    public int insert(Clazz clazz) { /* JDBC代码 */ }
    // ...
}
```

好处：
1. **依赖倒置**：Service依赖接口而非实现，可随时更换实现
2. **可测试**：可以写一个MockClazzDao用于测试，不需要真实数据库
3. **职责清晰**：接口是契约，实现是履行契约

---

## 四、核心原理3：二维码生成技术（ZXing）

### 4.1 ZXing生成流程

```java
// 1. 文本内容（签到URL）
String content = "http://192.168.1.100:8080/QRSignIn/sign?token=abc123";

// 2. 编码参数
Map<EncodeHintType, Object> hints = new HashMap<>();
hints.put(CHARACTER_SET, "UTF-8");         // 字符编码
hints.put(ERROR_CORRECTION, ErrorCorrectionLevel.H);  // 纠错等级
hints.put(MARGIN, 1);                       // 边距

// 3. 核心编码：文本 → 比特矩阵
QRCodeWriter writer = new QRCodeWriter();
BitMatrix bitMatrix = writer.encode(content, QR_CODE, 300, 300, hints);
// bitMatrix是一个二维boolean数组：
//   true位置 = 黑色方块（代表二进制1）
//   false位置 = 白色方块（代表二进制0）

// 4. 比特矩阵 → 图像
BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);
// 遍历bitMatrix，true画黑像素，false画白像素
```

### 4.2 纠错等级

二维码之所以能被部分遮挡后仍能扫描，是因为内嵌了纠错码：

| 等级 | 容错率 | 适用场景 |
|------|--------|---------|
| L | 7% | 高密度编码 |
| M | 15% | 一般场景 |
| Q | 25% | 可能被遮挡 |
| **H** | **30%** | **本项目选用，抗遮挡能力强** |

本项目选用H级，因为教室投影可能不够清晰，学生远距离扫描需要高容错。

### 4.3 Base64编码原理

```
二维码图片(BufferedImage) 
    → PNG格式字节数组 [137, 80, 78, 71, ...]  (二进制)
    → Base64编码 "iVBORw0KGgo..."               (ASCII文本)
    → 嵌入HTML: <img src="data:image/png;base64,iVBORw0KGgo..." />
```

为什么需要Base64？因为HTTP传输JSON是文本格式，不能直接嵌入二进制图片。Base64将二进制转为ASCII字符串，可以方便地在JSON中传输、在HTML中直接显示。

---

## 五、核心原理4：数据库连接池（Druid）

### 5.1 传统方式 vs 连接池

```
传统方式（每次操作都创建连接）：
操作1: 创建连接(100ms) → 执行SQL(5ms) → 关闭连接(20ms)
操作2: 创建连接(100ms) → 执行SQL(5ms) → 关闭连接(20ms)
操作3: 创建连接(100ms) → 执行SQL(5ms) → 关闭连接(20ms)
总耗时: 375ms，其中300ms花在连接创建/关闭上

连接池方式（预先创建，反复使用）：
启动时: 创建5个连接放入池中
操作1: 从池中取连接(1ms) → 执行SQL(5ms) → 归还给池(1ms)
操作2: 从池中取连接(1ms) → 执行SQL(5ms) → 归还给池(1ms)
操作3: 从池中取连接(1ms) → 执行SQL(5ms) → 归还给池(1ms)
总耗时: 21ms，效率提升约18倍
```

### 5.2 Druid关键参数

| 参数 | 值 | 含义 |
|------|----|------|
| initialSize | 5 | 启动时预创建5个连接 |
| maxActive | 20 | 最多20个连接（防止数据库过载） |
| minIdle | 3 | 至少保持3个空闲连接 |
| maxWait | 6000ms | 获取连接最大等待6秒 |

---

## 六、核心原理5：PreparedStatement防SQL注入

### 6.1 SQL注入攻击

假设登录验证代码写成这样：
```java
// ❌ 危险！字符串拼接SQL
String sql = "SELECT * FROM student WHERE student_no = '" + studentNo + "'";
// 如果 studentNo = "' OR '1'='1"
// 实际执行的SQL: SELECT * FROM student WHERE student_no = '' OR '1'='1'
// '1'='1' 永远为真，返回所有学生数据！
```

### 6.2 PreparedStatement的防御方式

```java
// ✅ 安全！参数化查询
String sql = "SELECT * FROM student WHERE student_no = ?";
PreparedStatement pstmt = conn.prepareStatement(sql);
pstmt.setString(1, studentNo);  // 驱动自动转义特殊字符
// 即使 studentNo = "' OR '1'='1"
// 驱动会将其作为普通字符串处理，不会影响SQL语法
```

原理：PreparedStatement先将SQL结构发送给数据库预编译，参数位置用`?`占位。然后再单独发送参数值。数据库将参数值纯粹作为数据处理，不会将其解析为SQL语法，从而彻底杜绝注入。

---

## 七、核心原理6：面向对象设计思想

### 7.1 封装——实体类

```java
public class SignInSession {
    private Integer status;  // 私有字段，外部不能直接修改

    // 通过方法暴露行为，而非直接暴露数据
    public boolean isInProgress() {
        return status != null && status == STATUS_IN_PROGRESS;
    }

    public double getSignInRate() {
        // 业务逻辑封装在对象内部
        return totalCount == 0 ? 0 : (double) signedCount / totalCount * 100;
    }
}
```

好处：外部调用者不需要知道status=1代表什么，只需要调用`isInProgress()`。如果状态码变化，只改实体类，不影响调用者。

### 7.2 继承——接口与实现

```java
public interface ClazzDao {        // 接口定义行为契约
    int insert(Clazz clazz);
    int deleteById(Integer id);
}

public class ClazzDaoImpl implements ClazzDao {  // 实现类履行契约
    public int insert(Clazz clazz) { /* JDBC */ }
}
```

### 7.3 多态——Service中使用接口类型

```java
public class SignInService {
    // 面向接口编程，而非面向实现
    private ClazzDao clazzDao = new ClazzDaoImpl();
    // 将来可以换成：ClazzDao clazzDao = new ClazzDaoOracleImpl();
    // Service的代码不需要任何修改
}
```

### 7.4 单一职责原则

| 类 | 唯一职责 |
|----|---------|
| `ClazzServlet` | 处理班级相关的HTTP请求 |
| `SignInService` | 编排签到业务逻辑 |
| `ClazzDaoImpl` | 班级表的数据访问 |
| `QRCodeUtil` | 二维码生成 |
| `JDBCUtil` | 数据库连接管理 |

每个类只有一个变化的理由。如果二维码库从ZXing换成了别的，只需要改`QRCodeUtil`，其他类不受影响。

---

## 八、数据库设计（ER关系）

```
┌──────────┐       ┌──────────────┐       ┌─────────────────┐
│  clazz   │       │   student    │       │ sign_in_session  │
├──────────┤       ├──────────────┤       ├─────────────────┤
│ id (PK)  │←──┐   │ id (PK)      │       │ id (PK)         │
│ name     │   │   │ student_no   │       │ title           │
│ descrip. │   └──←│ clazz_id(FK) │   ┌──←│ clazz_id(FK)    │
│ create_t.│       │ name         │   │   │ token           │
└──────────┘       │ create_t.   │   │   │ status          │
                    └──────────────┘   │   │ start_time      │
                                       │   │ end_time        │
                    ┌──────────────┐   │   │ create_t.       │
                    │sign_in_record│   │   └─────────────────┘
                    ├──────────────┤   │           │
                    │ id (PK)      │   │           │
               ┌──→│ session_id   │───┘           │
               │   │ student_id(FK)│←──────────────┘(间接关联)
               │   │ sign_time    │
               │   │ ip_address   │
               │   └──────────────┘
               │
               └─── 同一学生同一会话只能签到一次（唯一约束）

关系说明：
  - 班级 1:N 学生（一个班有多名学生）
  - 班级 1:N 签到会话（一个班有多次签到）
  - 签到会话 1:N 签到记录（一次签到有多条记录）
  - 学生 1:N 签到记录（一个学生有多条记录）
```

---

## 九、技术栈总结

| 技术 | 用途 | 课程知识点 |
|------|------|-----------|
| Servlet | HTTP请求处理 | Java Web基础 |
| JSP + JSTL | 页面渲染 | Java Web基础 |
| JDBC + PreparedStatement | 数据库访问 | 数据库编程 |
| Druid连接池 | 连接管理优化 | 数据库进阶 |
| DAO模式 | 数据访问抽象 | 面向对象设计 |
| MVC架构 | 分层解耦 | 面向对象设计 |
| ZXing | 二维码生成 | 第三方库使用 |
| Gson | JSON序列化 | 第三方库使用 |
| UUID | Token生成 | 安全编程 |
| Base64 | 图片编码传输 | 编码技术 |
| Filter | 全局编码处理 | Servlet进阶 |
| MySQL | 数据持久化 | 数据库 |
| Bootstrap | 界面美化 | 前端基础 |
| jQuery + AJAX | 异步交互 | 前端交互 |

---

## 十、部署运行步骤

1. 安装MySQL，执行 `sql/init.sql` 初始化数据库
2. 修改 `src/main/resources/db.properties` 中的数据库账号密码
3. 使用Maven构建：`mvn clean package`
4. 将生成的 `QRSignIn.war` 部署到Tomcat的webapps目录
5. 启动Tomcat，访问 `http://localhost:8080/QRSignIn/`
6. 或在IDE中配置Tomcat Server直接运行
