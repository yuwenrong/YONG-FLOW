# 工作流编排工具 - 文档索引

## 🚀 快速开始

### 新手入门
- **[MINIMAL_EXAMPLE.md](MINIMAL_EXAMPLE.md)** - 3步快速接入，最简示例
- **[QUICKSTART.md](QUICKSTART.md)** - 完整的快速接入指南（推荐）
- **[quickstart-demo/](quickstart-demo/)** - 可运行的Demo代码

### 运行Demo
```bash
# Windows
quickstart-demo\run-demo.bat

# Linux/Mac
./quickstart-demo/run-demo.sh

# 或手动运行
cd quickstart-demo
mvn spring-boot:run
```

## 📚 详细文档

### 核心文档
- **[README.md](README.md)** - 完整的项目文档
- **[API_REFERENCE.md](API_REFERENCE.md)** - API快速参考手册

### 功能说明
- **顺序执行** - 按顺序依次执行任务
- **并行执行** - 同时并行执行多个任务
- **重试机制** - 失败自动重试，支持指数退避
- **降级机制** - 服务不可用时使用降级方案
- **异常处理** - 灵活的异常捕获和处理

## 💡 使用场景

### 业务场景示例
1. **电商订单处理**
   - 验证订单 → 扣减库存 → 处理支付 → 发送通知 → 保存订单

2. **用户注册流程**
   - 验证信息 → 创建用户 → 并发发送邮件和短信 → 初始化数据

3. **数据同步流程**
   - 拉取数据 → 数据转换 → 并行写入多个目标系统 → 记录日志

详细代码示例请查看 [QUICKSTART.md](QUICKSTART.md#业务场景示例)

## 🔧 技术架构

### 后端技术栈
- Spring Boot 3.2.0
- Spring Retry (重试)
- Resilience4j (熔断降级)
- Spring Data JPA
- H2/MySQL

### 前端技术栈
- Vue 3 + Element Plus
- 拖拽式流程设计
- 无需构建工具

## 📁 项目结构

```
workflow-orchestrator/
├── README.md                    # 完整文档
├── QUICKSTART.md                # 快速接入指南
├── MINIMAL_EXAMPLE.md           # 最简示例
├── API_REFERENCE.md             # API参考
├── INDEX.md                     # 本文档
│
├── src/main/java/com/orchestrator/
│   ├── core/                    # 核心模型
│   ├── engine/                  # 执行引擎
│   ├── policy/                  # 策略定义
│   ├── controller/              # REST API
│   ├── entity/                  # 实体类
│   ├── repository/              # 数据访问
│   ├── config/                  # 配置类
│   └── example/                 # 示例代码
│
├── frontend/                    # 前端文件
│   ├── index.html
│   └── app.js
│
├── quickstart-demo/             # 快速接入Demo
│   ├── src/main/java/com/orchestrator/demo/
│   │   ├── OrderProcessingDemo.java    # 主Demo
│   │   ├── DemoTaskExecutor.java       # 基础执行器
│   │   ├── OrderTaskExecutor.java      # 订单执行器
│   │   ├── InventoryTaskExecutor.java  # 库存执行器
│   │   ├── PaymentTaskExecutor.java    # 支付执行器
│   │   └── PaymentFallbackExecutor.java# 降级执行器
│   ├── run-demo.bat
│   └── run-demo.sh
│
└── pom.xml                      # Maven配置
```

## 🎯 接入步骤概览

### 1. 添加依赖
```xml
<dependency>
    <groupId>com.orchestrator</groupId>
    <artifactId>workflow-orchestrator</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 创建任务执行器
```java
@Component("myExecutor")
public class MyExecutor implements TaskExecutor {
    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        // 你的业务逻辑
        return "success";
    }
}
```

### 3. 定义并执行工作流
```java
@Autowired
private WorkflowExecutionEngine engine;

public void run() {
    SequentialWorkflow workflow = new SequentialWorkflow();
    workflow.setName("我的工作流");

    SingleTask task = new SingleTask();
    task.setName("任务1");
    task.setExecutorBeanName("myExecutor");
    workflow.getChildren().add(task);

    WorkflowResult result = engine.execute(workflow);
}
```

## 📖 学习路径

### 入门路径
1. 阅读 [MINIMAL_EXAMPLE.md](MINIMAL_EXAMPLE.md) - 5分钟了解基本用法
2. 运行 [quickstart-demo](quickstart-demo/) - 查看实际效果
3. 阅读 [QUICKSTART.md](QUICKSTART.md) - 深入学习各种功能

### 进阶路径
1. 阅读 [API_REFERENCE.md](API_REFERENCE.md) - 掌握所有API
2. 阅读 [README.md](README.md) - 了解完整功能
3. 查看源码 - 理解实现原理

## 🆘 常见问题

### Q: 如何快速开始？
A: 运行 `quickstart-demo/run-demo.bat` 查看Demo效果

### Q: 最简接入需要几步？
A: 只需3步，详见 [MINIMAL_EXAMPLE.md](MINIMAL_EXAMPLE.md)

### Q: 如何实现重试？
A: 配置 RetryPolicy，详见 [QUICKSTART.md](QUICKSTART.md)

### Q: 如何实现降级？
A: 配置 FallbackPolicy，详见 [QUICKSTART.md](QUICKSTART.md)

### Q: 如何并行执行？
A: 使用 ParallelWorkflow，详见 [API_REFERENCE.md](API_REFERENCE.md)

详细FAQ请查看 [QUICKSTART.md](QUICKSTART.md#常见问题)

## 🔗 相关资源

- **快速接入Demo**: [quickstart-demo/](quickstart-demo/)
- **可视化界面**: [frontend/index.html](frontend/index.html)
- **REST API**: [API_REFERENCE.md#rest-api](API_REFERENCE.md#rest-api)
- **配置示例**: [README.md#配置说明](README.md#配置说明)

## 📞 技术支持

如有问题或建议，欢迎反馈。

---

**提示**: 建议从 [QUICKSTART.md](QUICKSTART.md) 开始学习，这是最完整的入门文档。
