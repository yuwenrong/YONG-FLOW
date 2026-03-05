# 快速接入Demo

这是一个展示如何快速接入工作流编排工具的示例项目。

## 运行Demo

```bash
# 编译并运行
mvn spring-boot:run
```

运行后会自动执行以下Demo场景：

1. **简单的顺序执行** - 演示基本的顺序工作流
2. **带重试机制的执行** - 演示任务失败后的自动重试
3. **带降级机制的执行** - 演示服务不可用时的降级方案
4. **完整的订单处理流程** - 演示真实的业务场景

## 快速接入步骤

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
@Component("myTaskExecutor")
public class MyTaskExecutor implements TaskExecutor {

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        // 执行你的业务逻辑
        return Map.of("result", "success");
    }
}
```

### 3. 定义并执行工作流

```java
@Autowired
private WorkflowExecutionEngine executionEngine;

public void runWorkflow() {
    SequentialWorkflow workflow = new SequentialWorkflow();
    workflow.setName("我的工作流");

    SingleTask task = new SingleTask();
    task.setName("任务1");
    task.setExecutorBeanName("myTaskExecutor");

    workflow.getChildren().add(task);

    ExecutionContext context = new ExecutionContext();
    context.put("data", "some data");

    WorkflowResult result = executionEngine.execute(workflow, context);
    System.out.println("执行结果: " + result.isSuccess());
}
```

## 示例代码说明

### OrderProcessingDemo.java
主Demo类，展示了4个不同的使用场景。

### 任务执行器
- `DemoTaskExecutor` - 基础任务执行器
- `OrderTaskExecutor` - 订单任务执行器
- `InventoryTaskExecutor` - 库存任务执行器（演示重试）
- `PaymentTaskExecutor` - 支付任务执行器（演示降级）
- `PaymentFallbackExecutor` - 支付降级执行器

## 详细文档

完整的接入指南请查看：[QUICKSTART.md](../QUICKSTART.md)

## 项目结构

```
quickstart-demo/
├── src/main/java/com/orchestrator/demo/
│   ├── QuickStartApplication.java       # 启动类
│   ├── OrderProcessingDemo.java         # 主Demo
│   ├── DemoTaskExecutor.java            # 基础任务执行器
│   ├── OrderTaskExecutor.java           # 订单任务执行器
│   ├── InventoryTaskExecutor.java       # 库存任务执行器
│   ├── PaymentTaskExecutor.java         # 支付任务执行器
│   └── PaymentFallbackExecutor.java     # 支付降级执行器
└── src/main/resources/
    └── application.yml                  # 配置文件
```

## 下一步

1. 运行Demo查看效果
2. 阅读 [QUICKSTART.md](../QUICKSTART.md) 了解详细接入指南
3. 根据你的业务场景创建自己的任务执行器
4. 定义你的业务工作流
5. 执行并监控工作流

## 常见问题

**Q: 如何修改重试次数？**
A: 在任务上配置 RetryPolicy：
```java
RetryPolicy retryPolicy = new RetryPolicy();
retryPolicy.setMaxAttempts(5);
task.setRetryPolicy(retryPolicy);
```

**Q: 如何实现降级？**
A: 配置 FallbackPolicy：
```java
FallbackPolicy fallbackPolicy = new FallbackPolicy();
fallbackPolicy.setStaticFallbackValue(Map.of("status", "FALLBACK"));
task.setFallbackPolicy(fallbackPolicy);
```

**Q: 如何并行执行任务？**
A: 使用 ParallelWorkflow：
```java
ParallelWorkflow workflow = new ParallelWorkflow();
workflow.getChildren().add(task1);
workflow.getChildren().add(task2);
```
