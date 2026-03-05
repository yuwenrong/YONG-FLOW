# 工作流编排工具 (Workflow Orchestrator)

一个功能强大的服务编排工具，支持可视化流程设计、顺序/并行执行、重试机制、异常处理和降级策略。

## 功能特性

### 1. 流程编排
- **顺序执行**: 按顺序依次执行子任务
- **并行执行**: 同时并行执行多个子任务
- **可视化设计**: 拖拽式流程设计界面
- **节点管理**: 支持添加、删除、移动节点

### 2. 可靠性保障
- **重试机制**: 支持固定间隔和指数退避重试策略
- **异常处理**: 灵活的异常捕获和处理机制
- **降级策略**: 静态降级值和自定义降级执行器
- **熔断保护**: 集成Resilience4j熔断器

### 3. 可视化管理
- **流程设计器**: 直观的拖拽式设计界面
- **实时预览**: 流程执行状态实时监控
- **历史记录**: 完整的执行历史追踪
- **版本管理**: 支持工作流版本控制

## 技术架构

### 后端技术栈
- **Spring Boot 3.2.0**: 应用框架
- **Spring Retry**: 重试机制
- **Resilience4j**: 熔断降级
- **Spring Data JPA**: 数据持久化
- **H2 Database**: 开发环境数据库
- **MySQL**: 生产环境数据库

### 前端技术栈
- **Vue 3**: 前端框架
- **Element Plus**: UI组件库
- **原生JavaScript**: 无需构建工具

## 快速开始

### 1. 环境要求
- JDK 17+
- Maven 3.6+
- Node.js 16+ (可选，用于前端开发)

### 2. 启动后端服务

```bash
cd workflow-orchestrator

# 编译项目
mvn clean install

# 启动应用
mvn spring-boot:run
```

服务将在 `http://localhost:8080` 启动

### 3. 访问前端界面

直接在浏览器中打开 `frontend/index.html` 文件

或使用本地服务器：

```bash
cd frontend
python -m http.server 3000
```

然后访问 `http://localhost:3000`

### 4. 访问H2控制台

开发环境使用H2数据库，可以通过以下方式访问：

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:workflowdb`
- 用户名: `sa`
- 密码: (留空)

## 使用指南

### 创建工作流

1. 点击"新建工作流"按钮
2. 填写工作流名称、描述、版本等信息
3. 选择工作流状态（活跃/停用）
4. 点击确定创建

### 设计流程

1. 选择一个已创建的工作流
2. 点击"添加节点"按钮
3. 选择节点类型（顺序流程、并行流程、单个任务等）
4. 拖拽节点调整位置
5. 点击"保存工作流"保存设计

### 执行工作流

1. 选择要执行的工作流
2. 点击"执行工作流"按钮
3. 查看执行结果和状态

### 查看执行历史

1. 选择工作流
2. 通过API获取执行历史记录
3. 查看详细的执行结果和错误信息

## API文档

### 工作流管理

#### 创建工作流
```http
POST /api/workflows
Content-Type: application/json

{
  "name": "订单处理流程",
  "description": "处理用户订单的完整流程",
  "version": "1.0",
  "status": "ACTIVE"
}
```

#### 获取所有工作流
```http
GET /api/workflows
```

#### 获取工作流详情
```http
GET /api/workflows/{id}
```

#### 更新工作流
```http
PUT /api/workflows/{id}
Content-Type: application/json

{
  "name": "订单处理流程",
  "description": "更新后的描述",
  "status": "ACTIVE",
  "definition": "{...}"
}
```

#### 删除工作流
```http
DELETE /api/workflows/{id}
```

### 工作流执行

#### 执行工作流
```http
POST /api/workflows/{id}/execute
Content-Type: application/json

{
  "triggeredBy": "user",
  "contextData": {
    "orderId": "12345",
    "userId": "user001"
  }
}
```

#### 获取执行历史
```http
GET /api/workflows/{id}/history
```

#### 获取执行详情
```http
GET /api/workflows/executions/{executionId}
```

## 示例代码

### 1. 定义任务执行器

```java
@Component("orderTaskExecutor")
public class OrderTaskExecutor implements TaskExecutor {

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        // 从上下文获取参数
        String orderId = context.get("orderId", String.class);

        // 执行业务逻辑
        System.out.println("Processing order: " + orderId);

        // 返回结果
        return Map.of(
            "orderId", orderId,
            "status", "PROCESSED",
            "timestamp", System.currentTimeMillis()
        );
    }
}
```

### 2. 定义降级执行器

```java
@Component("orderFallbackExecutor")
public class OrderFallbackExecutor {

    public Object fallback(String taskId, Exception exception) {
        System.out.println("Fallback triggered for task: " + taskId);
        return Map.of(
            "status", "FALLBACK",
            "message", "使用降级方案",
            "error", exception.getMessage()
        );
    }
}
```

### 3. 创建顺序工作流

```java
SequentialWorkflow workflow = new SequentialWorkflow();
workflow.setId("order_workflow");
workflow.setName("订单处理流程");

// 添加任务节点
SingleTask task1 = new SingleTask();
task1.setId("validate_order");
task1.setName("验证订单");
task1.setExecutorBeanName("orderTaskExecutor");

SingleTask task2 = new SingleTask();
task2.setId("process_payment");
task2.setName("处理支付");
task2.setExecutorBeanName("paymentTaskExecutor");

// 配置重试策略
RetryPolicy retryPolicy = new RetryPolicy();
retryPolicy.setMaxAttempts(3);
retryPolicy.setBackoffPeriod(2000);
task2.setRetryPolicy(retryPolicy);

// 配置降级策略
FallbackPolicy fallbackPolicy = new FallbackPolicy();
fallbackPolicy.setFallbackExecutorBeanName("orderFallbackExecutor");
fallbackPolicy.setStaticFallbackValue(Map.of("status", "SKIPPED"));
task2.setFallbackPolicy(fallbackPolicy);

workflow.getChildren().add(task1);
workflow.getChildren().add(task2);
```

### 4. 创建并行工作流

```java
ParallelWorkflow workflow = new ParallelWorkflow();
workflow.setId("notification_workflow");
workflow.setName("通知发送流程");

// 添加并行任务
SingleTask emailTask = new SingleTask();
emailTask.setId("send_email");
emailTask.setName("发送邮件");
emailTask.setExecutorBeanName("emailTaskExecutor");

SingleTask smsTask = new SingleTask();
smsTask.setId("send_sms");
smsTask.setName("发送短信");
smsTask.setExecutorBeanName("smsTaskExecutor");

SingleTask pushTask = new SingleTask();
pushTask.setId("send_push");
pushTask.setName("发送推送");
pushTask.setExecutorBeanName("pushTaskExecutor");

workflow.getChildren().add(emailTask);
workflow.getChildren().add(smsTask);
workflow.getChildren().add(pushTask);
```

## 配置说明

### application.yml

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/workflow_db
    username: root
    password: password

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

# 重试配置
resilience4j:
  retry:
    configs:
      default:
        maxAttempts: 3
        waitDuration: 1000

# 熔断配置
  circuitbreaker:
    configs:
      default:
        failureRateThreshold: 50
        waitDurationInOpenState: 60000
        permittedNumberOfCallsInHalfOpenState: 3
```

## 项目结构

```
workflow-orchestrator/
├── src/main/java/com/orchestrator/
│   ├── core/              # 核心模型
│   │   ├── WorkflowDefinition.java
│   │   ├── SequentialWorkflow.java
│   │   ├── ParallelWorkflow.java
│   │   ├── SingleTask.java
│   │   └── ...
│   ├── engine/            # 执行引擎
│   │   ├── WorkflowExecutionEngine.java
│   │   ├── RetryEngine.java
│   │   ├── FallbackEngine.java
│   │   └── ExceptionHandlerEngine.java
│   ├── policy/            # 策略定义
│   │   ├── RetryPolicy.java
│   │   ├── FallbackPolicy.java
│   │   └── ExceptionHandler.java
│   ├── controller/        # 控制器
│   ├── entity/            # 实体类
│   ├── repository/        # 数据访问
│   └── config/            # 配置类
├── src/main/resources/
│   └── application.yml
├── frontend/              # 前端文件
│   ├── index.html
│   └── app.js
└── pom.xml
```

## 扩展开发

### 自定义任务类型

1. 继承 `WorkflowDefinition` 类
2. 实现 `execute` 方法
3. 注册为Spring Bean

### 自定义重试策略

1. 实现 `RetryCallback` 接口
2. 配置 `RetryTemplate`
3. 注入到 `RetryEngine`

### 自定义降级逻辑

1. 实现降级执行器
2. 配置 `FallbackPolicy`
3. 在 `FallbackEngine` 中注册

## 常见问题

### Q: 如何切换到MySQL数据库？

A: 修改 `application.yml` 中的数据源配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/workflow_db?useSSL=false&serverTimezone=UTC
    username: your_username
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### Q: 如何调整重试次数？

A: 在任务节点中配置 `RetryPolicy`：

```java
RetryPolicy policy = new RetryPolicy();
policy.setMaxAttempts(5);  // 设置重试次数
task.setRetryPolicy(policy);
```

### Q: 如何实现条件分支？

A: 使用 `ConditionWorkflow` 节点，配置条件表达式：

```java
ConditionWorkflow condition = new ConditionWorkflow();
condition.setConditionExpression("context.get('status') == 'APPROVED'");
condition.setTrueBranch(approvedWorkflow);
condition.setFalseBranch(rejectedWorkflow);
```

## 性能优化

1. **并行执行**: 使用 `ParallelWorkflow` 提高执行效率
2. **异步处理**: 结合 `@Async` 注解实现异步任务
3. **缓存**: 使用 `@Cacheable` 缓存任务结果
4. **连接池**: 配置数据库连接池参数

## 监控和日志

### 日志配置

```yaml
logging:
  level:
    com.orchestrator: DEBUG
    org.springframework.retry: DEBUG
    io.github.resilience4j: INFO
```

### 监控指标

- 工作流执行次数
- 执行成功率
- 平均执行时间
- 重试次数统计
- 熔断器状态

## 许可证

MIT License

## 联系方式

如有问题或建议，请联系开发团队。

---

**注意**: 本项目为示例项目，生产环境使用前请进行充分测试和性能优化。
