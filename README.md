# 聊天室2.0

基于 Jakarta Servlet 的实时多人在线聊天系统，支持广播、私聊、用户状态管理和心跳检测。

---

## 🌟 功能特性

- **实时消息**：自动刷新，2秒轮询
- **智能私聊**：支持选择特定用户私密对话，仅发送方和接收方可见
- **用户管理**：
  - 自动分配唯一显示ID（如 `张三#00000001`）
  - 实时在线用户列表（5秒刷新）
  - 心跳机制（5秒间隔，30秒超时）
  - 用户加入/离开系统广播
- **安全控制**：登录态验证，未登录自动跳转
- **消息持久化**：内存存储最近100条消息
- **响应式设计**：美观的UI，支持现代浏览器

---

## 🛠️ 技术栈

- **后端**：Jakarta Servlet 5.0、JSTL、Gson
- **前端**：HTML5、CSS3、ES6、Fetch API
- **容器**：Apache Tomcat 10+
- **构建工具**：Maven 3.6+
- **JDK**：11+

---

## 📦 项目结构

```
src/main/java/com/example/chatroom/
├── model/
│   ├── User.java              # 用户实体
│   └── Message.java           # 消息实体
├── service/
│   ├── UserService.java       # 用户服务接口
│   ├── MessageService.java    # 消息服务接口
│   └── impl/
│       ├── UserServiceImpl.java      # 用户服务实现
│       └── MessageServiceImpl.java   # 消息服务实现
├── controller/
│   ├── LoginServlet.java      # 登录
│   ├── LogoutServlet.java     # 退出
│   ├── ChatPageServlet.java   # 聊天页面
│   ├── ChatServlet.java       # 消息API
│   ├── UserListServlet.java   # 用户列表API
│   └── HeartbeatServlet.java  # 心跳API
├── filter/
│   ├── AuthenticationFilter.java     # 登录验证
│   └── EncodingFilter.java           # 编码处理
├── listener/
│   ├── AppContextListener.java       # 应用启动/停止
│   └── UserSessionListener.java      # Session监听
└── util/
    └── UserTimeoutChecker.java       # 超时检测线程

src/main/webapp/
├── WEB-INF/
│   ├── jsp/
│   │   ├── login.jsp          # 登录页面
│   │   └── chat.jsp           # 聊天页面
│   └── web.xml                # 部署描述符（可选）
└── index.jsp                  # 入口页（重定向到/login）
```

---

## 🚀 快速开始

### 环境要求

- JDK 11 或更高版本
- Apache Maven 3.6+
- Apache Tomcat 10+

### 部署步骤

1. **克隆项目**
```bash
git clone <项目地址>
cd chatroom
```

2. **配置 Tomcat**
   - 在 IDEA/Eclipse 中添加 Tomcat 10+ 服务器
   - 设置项目上下文路径为 `/chat`

3. **构建并部署**
```bash
mvn clean package
# 将 target/chatroom-1.0.war 部署到 Tomcat webapps 目录
```

4. **启动服务**
启动 Tomcat 服务器，控制台应显示：
```
聊天室2.0应用启动成功！
用户超时检查线程已启动，每10秒检查一次
```

5. **访问应用**
打开浏览器访问：
```
http://localhost:8080/chat/login
```

---

## 📐 架构设计

### 分层架构

```
┌─────────────────────────────────────────┐
│            客户端层 (Browser)            │
│  HTML/CSS/JS → Fetch API 轮询           │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│            控制层 (Controller)           │
│  Servlet处理HTTP请求/响应               │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│            服务层 (Service)              │
│  业务逻辑：用户管理、消息处理            │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│            数据层 (Model)                │
│  User/Message 实体类                   │
└─────────────────────────────────────────┘
```

### 核心机制

#### 心跳与超时检测
```
前端(5秒) → 发送心跳 → HeartbeatServlet → 更新最后心跳时间
   ↑
   └─────────────────────────────────────┐
                                          │
后端(10秒) → 定时检查 → UserTimeoutChecker → 检测30秒超时 → 移除用户
```

#### 消息过滤流程
```
前端请求
   ↓
ChatServlet → 当前sessionId
   ↓
MessageServiceImpl.getMessagesForUser(sessionId)
   ↓
  遍历全局消息池 → 按权限筛选 → 返回可见列表
   ↓
前端渲染
```

---

## ⚙️ 核心配置

### Maven依赖 (pom.xml)
```xml
<dependencies>
    <!-- Jakarta Servlet -->
    <dependency>
        <groupId>jakarta.servlet</groupId>
        <artifactId>jakarta.servlet-api</artifactId>
        <version>5.0.0</version>
        <scope>provided</scope>
    </dependency>
    
    <!-- JSTL -->
    <dependency>
        <groupId>jakarta.servlet.jsp.jstl</groupId>
        <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
        <version>2.0.0</version>
    </dependency>
    
    <!-- Gson -->
    <dependency>
        <groupId>com.google.code.gson</groupId>
        <artifactId>gson</artifactId>
        <version>2.10.1</version>
    </dependency>
</dependencies>
```

### Web配置 (WEB-INF/web.xml)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee https://jakarta.ee/xml/ns/jakartaee/web-app_5_0.xsd"
         version="5.0">
    
    <!-- Session超时30分钟（兜底） -->
    <session-config>
        <session-timeout>30</session-timeout>
    </session-config>
    
    <!-- 欢迎页面 -->
    <welcome-file-list>
        <welcome-file>login</welcome-file>
    </welcome-file-list>
</web-app>
```

---

## 🔧 开发调试

### 查看日志
启动后在控制台观察：
```
用户加入: 张三#00000001
用户超时移除: 李四#00000002
```

### 修改配置
- **心跳间隔**：修改 `chat.jsp` 中的 `setInterval(sendHeartbeat, 5000)`
- **超时时间**：修改 `UserTimeoutChecker.TIMEOUT`
- **检查频率**：修改 `UserTimeoutChecker.CHECK_INTERVAL`
- **消息上限**：修改 `MessageServiceImpl.MAX_MESSAGES`

### 多浏览器测试
建议使用 Chrome 正常模式 + 隐身模式模拟多用户

---

## 🐛 常见问题

**Q: 下拉列表不显示用户？**  
A: 检查 HeartbeatServlet 是否正确返回 200，查看浏览器 Console 是否有报错

**Q: 消息位置不正确？**  
A: 确保 `chat.jsp` 中 `mySessionId` 正确获取，检查后端是否返回正确 senderId

**Q: 中文乱码？**  
A: 确认 `EncodingFilter` 已注册，JSP 页面 `contentType="text/html; charset=UTF-8"`

**Q: 用户不自动减少？**  
A: 检查 `UserTimeoutChecker` 线程是否启动，查看日志是否有超时检查输出

---

## 📊 性能表现

- **并发**：基于 `ConcurrentHashMap` 和 `CopyOnWriteArrayList`，支持 1000+ 在线用户
- **内存**：每条消息约 200 字节，100 条上限 ≈ 20KB
- **网络**：每个用户每 5 秒心跳 + 2 秒消息轮询，带宽占用极低

---

## 🛡️ 安全说明

- **无数据库**：所有数据内存存储，重启即清空，适合演示环境
- **简单认证**：仅用户名验证，无密码机制
- **会话安全**：依赖 HttpSession，建议生产环境启用 HTTPS 和 Secure Cookie

---

## 📄 许可证

MIT License - 可自由修改和商用

---

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

---

**Made with ❤️ by 聊天室2.0 团队**
