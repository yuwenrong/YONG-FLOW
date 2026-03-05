# 工作流编排工具 - 快速接入指南

## 目录
- [5分钟快速上手](#5分钟快速上手)
- [核心概念](#核心概念)
- [接入步骤](#接入步骤)
- [业务场景示例](#业务场景示例)
- [最佳实践](#最佳实践)
- [常见问题](#常见问题)

---

## 5分钟快速上手

### 第一步：添加依赖

在你的Spring Boot项目的 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>com.orchestrator</groupId>
    <artifactId>workflow-orchestrator</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 第二步：创建任务执行器

```java
@Component("myTaskExecutor")
public class MyTaskExecutor implements TaskExecutor {

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        // 从上下文获取参数
        String orderId = context.get("orderId", String.class);

        // 执行你的业务逻辑
        System.out.println("处理订单: " + orderId);

        // 返回结果
        return Map.of("status", "SUCCESS", "orderId", orderId);
    }
}
```

### 第三步：定义并执行工作流

```java
@Autowired
private WorkflowExecutionEngine executionEngine;

public void processOrder() {
    // 创建顺序工作流
    SequentialWorkflow workflow = new SequentialWorkflow();
    workflow.setId("order_process");
    workflow.setName("订单处理");

    // 添加任务
    SingleTask task = new SingleTask();
    task.setId("task1");
    task.setName("处理订单");
    task.setExecutorBeanName("myTaskExecutor");

    workflow.getChildren().add(task);

    // 创建执行上下文
    ExecutionContext context = new ExecutionContext();
    context.put("orderId", "ORDER-001");

    // 执行工作流
    WorkflowResult result = executionEngine.execute(workflow, context);

    System.out.println("执行结果: " + result.isSuccess());
}
```

完成！你已经成功接入了工作流编排工具。

---

## 核心概念

### 1. 工作流定义 (WorkflowDefinition)

工作流是业务流程的抽象定义，支持三种类型：

- **SequentialWorkflow**: 顺序执行，子任务按顺序依次执行
- **ParallelWorkflow**: 并行执行，子任务同时并行执行
- **SingleTask**: 单个任务，执行具体的业务逻辑

### 2. 任务执行器 (TaskExecutor)

任务执行器是具体业务逻辑的载体，需要实现 `TaskExecutor` 接口：

```java
public interface TaskExecutor {
    Object execute(SingleTask task, ExecutionContext context);
}
```

### 3. 执行上下文 (ExecutionContext)

执行上下文用于在工作流执行过程中传递数据：

```java
ExecutionContext context = new ExecutionContext();

// 设置数据
context.put("orderId", "ORDER-001");

// 获取数据
String orderId = context.get("orderId", String.class);
```

### 4. 可靠性策略

#### 重试策略 (RetryPolicy)

```java
RetryPolicy retryPolicy = new RetryPolicy();
retryPolicy.setMaxAttempts(3);              // 最大重试次数
retryPolicy.setBackoffPeriod(1000);         // 重试间隔（毫秒）
retryPolicy.setExponentialBackoff(true);    // 启用指数退避
retryPolicy.setMultiplier(2.0);             // 退避倍数
task.setRetryPolicy(retryPolicy);
```

#### 降级策略 (FallbackPolicy)

```java
FallbackPolicy fallbackPolicy = new FallbackPolicy();
fallbackPolicy.setEnabled(true);
fallbackPolicy.setStaticFallbackValue(Map.of("status", "FALLBACK"));
task.setFallbackPolicy(fallbackPolicy);
```

---

## 接入步骤

### 步骤1：环境准备

确保你的项目满足以下条件：
- JDK 17+
- Spring Boot 3.x
- Maven 3.6+

### 步骤2：添加依赖

```xml
<dependencies>
    <!-- 工作流编排工具 -->
    <dependency>
        <groupId>com.orchestrator</groupId>
        <artifactId>workflow-orchestrator</artifactId>
        <version>1.0.0</version>
    </dependency>

    <!-- 其他依赖 -->
</dependencies>
```

### 步骤3：配置数据源

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/your_database
    username: your_username
    password: your_password

  jpa:
    hibernate:
      ddl-auto: update
```

### 步骤4：创建任务执行器

#### 示例1：简单任务执行器

```java
@Component("simpleTaskExecutor")
public class SimpleTaskExecutor implements TaskExecutor {

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        log.info("执行任务: {}", task.getName());

        // 业务逻辑
        String result = doSomething();

        return Map.of(
            "taskId", task.getId(),
            "result", result
        );
    }

    private String doSomething() {
        // 你的业务逻辑
        return "success";
    }
}
```

#### 示例2：带参数的任务执行器

```java
@Component("paramTaskExecutor")
public class ParamTaskExecutor implements TaskExecutor {

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        // 从上下文获取参数
        String userId = context.get("userId", String.class);
        Integer amount = context.get("amount", Integer.class);

        // 使用参数执行业务逻辑
        boolean success = processPayment(userId, amount);

        return Map.of(
            "success", success,
            "userId", userId,
            "amount", amount
        );
    }
}
```

### 步骤5：定义工作流

#### 示例1：顺序工作流

```java
SequentialWorkflow workflow = new SequentialWorkflow();
workflow.setId("seq_workflow");
workflow.setName("顺序流程");

// 添加任务
SingleTask task1 = createTask("validate", "验证", "validatorExecutor");
SingleTask task2 = createTask("process", "处理", "processorExecutor");
SingleTask task3 = createTask("save", "保存", "saverExecutor");

workflow.getChildren().add(task1);
workflow.getChildren().add(task2);
workflow.getChildren().add(task3);
```

#### 示例2：并行工作流

```java
ParallelWorkflow workflow = new ParallelWorkflow();
workflow.setId("parallel_workflow");
workflow.setName("并行流程");

// 添加并行任务
SingleTask emailTask = createTask("email", "发送邮件", "emailExecutor");
SingleTask smsTask = createTask("sms", "发送短信", "smsExecutor");
SingleTask pushTask = createTask("push", "发送推送", "pushExecutor");

workflow.getChildren().add(emailTask);
workflow.getChildren().add(smsTask);
workflow.getChildren().add(pushTask);
```

#### 示例3：混合工作流

```java
SequentialWorkflow mainWorkflow = new SequentialWorkflow();

// 添加顺序任务
SingleTask task1 = createTask("prepare", "准备", "prepareExecutor");
mainWorkflow.getChildren().add(task1);

// 添加并行任务组
ParallelWorkflow parallelGroup = new ParallelWorkflow();
parallelGroup.setId("notifications");
parallelGroup.setName("通知任务组");

SingleTask emailTask = createTask("email", "邮件", "emailExecutor");
SingleTask smsTask = createTask("sms", "短信", "smsExecutor");
parallelGroup.getChildren().add(emailTask);
parallelGroup.getChildren().add(smsTask);

mainWorkflow.getChildren().add(parallelGroup);

// 添加后续任务
SingleTask task2 = createTask("complete", "完成", "completeExecutor");
mainWorkflow.getChildren().add(task2);
```

### 步骤6：配置可靠性策略

#### 配置重试

```java
SingleTask task = createTask("retry_task", "重试任务", "executor");

RetryPolicy retryPolicy = new RetryPolicy();
retryPolicy.setMaxAttempts(5);              // 最多重试5次
retryPolicy.setBackoffPeriod(2000);         // 每次重试间隔2秒
retryPolicy.setExponentialBackoff(true);    // 指数退避
retryPolicy.setMultiplier(2.0);             // 每次间隔翻倍

task.setRetryPolicy(retryPolicy);
```

#### 配置降级

```java
SingleTask task = createTask("fallback_task", "降级任务", "executor");

// 方式1：静态降级值
FallbackPolicy fallbackPolicy = new FallbackPolicy();
fallbackPolicy.setEnabled(true);
fallbackPolicy.setStaticFallbackValue(Map.of(
    "status", "FALLBACK",
    "message", "使用默认方案"
));
task.setFallbackPolicy(fallbackPolicy);

// 方式2：自定义降级执行器
FallbackPolicy fallbackPolicy2 = new FallbackPolicy();
fallbackPolicy2.setEnabled(true);
fallbackPolicy2.setFallbackExecutorBeanName("myFallbackExecutor");
task.setFallbackPolicy(fallbackPolicy2);
```

### 步骤7：创建降级执行器

```java
@Component("myFallbackExecutor")
public class MyFallbackExecutor {

    public Object fallback(String taskId, Exception exception) {
        log.warn("降级方案已触发，任务ID: {}", taskId);

        return Map.of(
            "status", "FALLBACK",
            "taskId", taskId,
            "message", "使用降级方案"
        );
    }
}
```

### 步骤8：执行工作流

```java
@Autowired
private WorkflowExecutionEngine executionEngine;

public void executeWorkflow() {
    // 1. 创建工作流（如步骤5所示）
    SequentialWorkflow workflow = createWorkflow();

    // 2. 创建执行上下文
    ExecutionContext context = new ExecutionContext();
    context.put("orderId", "ORDER-001");
    context.put("userId", "USER-001");

    // 3. 执行工作流
    WorkflowResult result = executionEngine.execute(workflow, context);

    // 4. 处理结果
    if (result.isSuccess()) {
        log.info("工作流执行成功，耗时: {}ms", result.getExecutionTime());
        log.info("结果数据: {}", result.getData());
    } else {
        log.error("工作流执行失败: {}", result.getMessage());
    }
}
```

---

## 业务场景示例

### 场景1：电商订单处理

```java
public WorkflowDefinition createOrderProcessWorkflow() {
    SequentialWorkflow workflow = new SequentialWorkflow();
    workflow.setId("order_process");
    workflow.setName("订单处理流程");

    // 1. 验证订单
    SingleTask validateTask = createTask("validate", "验证订单", "orderValidator");

    // 2. 扣减库存（带重试）
    SingleTask inventoryTask = createTask("inventory", "扣减库存", "inventoryService");
    RetryPolicy inventoryRetry = new RetryPolicy();
    inventoryRetry.setMaxAttempts(3);
    inventoryRetry.setBackoffPeriod(500);
    inventoryTask.setRetryPolicy(inventoryRetry);

    // 3. 处理支付（带降级）
    SingleTask paymentTask = createTask("payment", "处理支付", "paymentService");
    FallbackPolicy paymentFallback = new FallbackPolicy();
    paymentFallback.setEnabled(true);
    paymentFallback.setFallbackExecutorBeanName("paymentFallback");
    paymentTask.setFallbackPolicy(paymentFallback);

    // 4. 发送通知
    SingleTask notificationTask = createTask("notify", "发送通知", "notificationService");

    // 5. 保存订单
    SingleTask saveTask = createTask("save", "保存订单", "orderService");

    workflow.getChildren().addAll(List.of(
        validateTask, inventoryTask, paymentTask, notificationTask, saveTask
    ));

    return workflow;
}
```

### 场景2：用户注册流程

```java
public WorkflowDefinition createUserRegistrationWorkflow() {
    SequentialWorkflow workflow = new SequentialWorkflow();
    workflow.setId("user_registration");
    workflow.setName("用户注册流程");

    // 1. 验证用户信息
    SingleTask validateTask = createTask("validate", "验证信息", "userValidator");

    // 2. 创建用户
    SingleTask createTask = createTask("create", "创建用户", "userService");

    // 3. 并行发送欢迎邮件和短信
    ParallelWorkflow parallelWorkflow = new ParallelWorkflow();
    parallelWorkflow.setId("notifications");
    parallelWorkflow.setName("并发通知");

    SingleTask emailTask = createTask("email", "发送邮件", "emailService");
    SingleTask smsTask = createTask("sms", "发送短信", "smsService");

    parallelWorkflow.getChildren().addAll(List.of(emailTask, smsTask));

    // 4. 初始化用户数据
    SingleTask initDataTask = createTask("init_data", "初始化数据", "dataService");

    workflow.getChildren().addAll(List.of(
        validateTask, createTask, parallelWorkflow, initDataTask
    ));

    return workflow;
}
```

### 场景3：数据同步流程

```java
public WorkflowDefinition createDataSyncWorkflow() {
    SequentialWorkflow workflow = new SequentialWorkflow();
    workflow.setId("data_sync");
    workflow.setName("数据同步流程");

    // 1. 从源系统拉取数据
    SingleTask fetchDataTask = createTask("fetch", "拉取数据", "dataFetcher");

    // 2. 数据转换
    SingleTask transformTask = createTask("transform", "数据转换", "dataTransformer");

    // 3. 并行写入多个目标系统
    ParallelWorkflow parallelWorkflow = new ParallelWorkflow();
    parallelWorkflow.setId("multi_write");
    parallelWorkflow.setName("多目标写入");

    SingleTask dbTask = createTask("db", "写入数据库", "dbWriter");
    SingleTask esTask = createTask("es", "写入ES", "esWriter");
    SingleTask cacheTask = createTask("cache", "写入缓存", "cacheWriter");

    parallelWorkflow.getChildren().addAll(List.of(dbTask, esTask, cacheTask));

    // 4. 记录同步日志
    SingleTask logTask = createTask("log", "记录日志", "logService");

    workflow.getChildren().addAll(List.of(
        fetchDataTask, transformTask, parallelWorkflow, logTask
    ));

    return workflow;
}
```

---

## 最佳实践

### 1. 任务执行器设计

#### ✅ 好的做法

```java
@Component("orderProcessor")
public class OrderProcessor implements TaskExecutor {

    @Autowired
    private OrderService orderService;

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        try {
            String orderId = context.get("orderId", String.class);

            // 使用注入的服务
            Order order = orderService.findById(orderId);
            orderService.process(order);

            return Map.of("success", true, "orderId", orderId);

        } catch (Exception e) {
            log.error("订单处理失败", e);
            throw e; // 让框架处理重试和降级
        }
    }
}
```

#### ❌ 不好的做法

```java
// 不要在任务执行器中直接创建工作流
@Component("badProcessor")
public class BadProcessor implements TaskExecutor {

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        // 不要这样做！
        SequentialWorkflow nestedWorkflow = new SequentialWorkflow();
        // ...
    }
}
```

### 2. 上下文数据管理

#### ✅ 好的做法

```java
// 使用明确的key
context.put("orderId", "ORDER-001");
context.put("userId", "USER-001");
context.put("amount", 100.0);

// 获取时指定类型
String orderId = context.get("orderId", String.class);
Double amount = context.get("amount", Double.class);
```

### 3. 异常处理

#### ✅ 好的做法

```java
@Override
public Object execute(SingleTask task, ExecutionContext context) {
    try {
        // 业务逻辑
        return doSomething();

    } catch (BusinessException e) {
        // 业务异常，让重试机制处理
        throw e;

    } catch (DataAccessException e) {
        // 数据访问异常，可能需要重试
        throw e;

    } catch (Exception e) {
        // 其他异常，记录日志后抛出
        log.error("任务执行异常", e);
        throw e;
    }
}
```

### 4. 重试策略配置

```java
// 对于临时性错误（如网络超时）
RetryPolicy retryPolicy = new RetryPolicy();
retryPolicy.setMaxAttempts(3);
retryPolicy.setBackoffPeriod(1000);
retryPolicy.setExponentialBackoff(true);

// 对于可能恢复的错误（如服务暂时不可用）
RetryPolicy aggressiveRetry = new RetryPolicy();
aggressiveRetry.setMaxAttempts(5);
aggressiveRetry.setBackoffPeriod(2000);
aggressiveRetry.setExponentialBackoff(true);
aggressiveRetry.setMultiplier(2.0);
```

### 5. 降级策略配置

```java
// 对于非关键任务，使用静态降级
FallbackPolicy staticFallback = new FallbackPolicy();
staticFallback.setEnabled(true);
staticFallback.setStaticFallbackValue(Map.of("status", "SKIPPED"));

// 对于关键任务，使用自定义降级
FallbackPolicy customFallback = new FallbackPolicy();
customFallback.setEnabled(true);
customFallback.setFallbackExecutorBeanName("criticalFallback");
```

---

## 常见问题

### Q1: 如何调试工作流执行？

**A:** 开启DEBUG日志级别：

```yaml
logging:
  level:
    com.orchestrator: DEBUG
    com.orchestrator.engine: DEBUG
```

### Q2: 如何实现条件分支？

**A:** 目前可以通过在任务执行器中判断来实现：

```java
@Override
public Object execute(SingleTask task, ExecutionContext context) {
    String status = context.get("status", String.class);

    if ("APPROVED".equals(status)) {
        // 执行批准逻辑
    } else {
        // 执行拒绝逻辑
    }
}
```

### Q3: 如何传递任务间的数据？

**A:** 使用ExecutionContext：

```java
// 任务1设置数据
context.put("result", result);

// 任务2获取数据
Object result = context.get("result");
```

### Q4: 如何监控工作流执行？

**A:** 使用WorkflowResult获取执行信息：

```java
WorkflowResult result = executionEngine.execute(workflow, context);

log.info("执行状态: {}", result.isSuccess());
log.info("执行时间: {}ms", result.getExecutionTime());
log.info("子任务结果: {}", result.getResults());
```

### Q5: 如何处理长时间运行的任务？

**A:** 建议使用异步执行：

```java
@Async
public Object execute(SingleTask task, ExecutionContext context) {
    // 长时间运行的任务
}
```

### Q6: 如何实现工作流的持久化？

**A:** 使用提供的WorkflowRepository：

```java
@Autowired
private WorkflowRepository workflowRepository;

// 保存工作流
WorkflowEntity entity = new WorkflowEntity();
entity.setName("我的工作流");
entity.setDefinition(objectMapper.writeValueAsString(workflow));
workflowRepository.save(entity);

// 加载工作流
WorkflowEntity entity = workflowRepository.findById(id).orElseThrow();
WorkflowDefinition workflow = objectMapper.readValue(
    entity.getDefinition(),
    WorkflowDefinition.class
);
```

---

## 完整示例代码

完整示例代码请参考 `quickstart-demo` 模块：

```bash
cd quickstart-demo
mvn spring-boot:run
```

运行后将自动执行4个Demo场景：
1. 简单的顺序执行
2. 带重试机制的执行
3. 带降级机制的执行
4. 完整的订单处理流程

---

## 技术支持

如有问题，请联系开发团队或查看完整文档 `README.md`。
