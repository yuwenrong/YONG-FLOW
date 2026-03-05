# 最简接入示例

## 3步接入工作流编排工具

### 第1步：添加依赖

```xml
<dependency>
    <groupId>com.orchestrator</groupId>
    <artifactId>workflow-orchestrator</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 第2步：创建任务执行器

```java
@Component("myExecutor")
public class MyExecutor implements TaskExecutor {

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        System.out.println("执行任务: " + task.getName());
        return "success";
    }
}
```

### 第3步：执行工作流

```java
@Service
public class MyService {

    @Autowired
    private WorkflowExecutionEngine engine;

    public void run() {
        // 创建工作流
        SequentialWorkflow workflow = new SequentialWorkflow();
        workflow.setName("我的工作流");

        // 添加任务
        SingleTask task = new SingleTask();
        task.setName("任务1");
        task.setExecutorBeanName("myExecutor");
        workflow.getChildren().add(task);

        // 执行
        WorkflowResult result = engine.execute(workflow, new ExecutionContext());
        System.out.println("结果: " + result.isSuccess());
    }
}
```

## 完成！

就这么简单，你已经成功接入了工作流编排工具。

## 更多功能

### 添加重试

```java
RetryPolicy retry = new RetryPolicy();
retry.setMaxAttempts(3);
task.setRetryPolicy(retry);
```

### 添加降级

```java
FallbackPolicy fallback = new FallbackPolicy();
fallback.setStaticFallbackValue("默认值");
task.setFallbackPolicy(fallback);
```

### 并行执行

```java
ParallelWorkflow workflow = new ParallelWorkflow();
workflow.getChildren().add(task1);
workflow.getChildren().add(task2);
```

## 完整文档

- [快速接入指南](QUICKSTART.md) - 详细的接入文档
- [完整文档](README.md) - 完整的功能说明
- [Demo示例](quickstart-demo/) - 可运行的示例代码
