# API 快速参考

## 核心API

### WorkflowExecutionEngine

```java
@Autowired
private WorkflowExecutionEngine engine;

// 执行工作流
WorkflowResult result = engine.execute(workflow);

// 带上下文执行
ExecutionContext context = new ExecutionContext();
context.put("key", "value");
WorkflowResult result = engine.execute(workflow, context);
```

### SequentialWorkflow（顺序工作流）

```java
SequentialWorkflow workflow = new SequentialWorkflow();
workflow.setId("workflow_id");
workflow.setName("工作流名称");
workflow.setDescription("工作流描述");

// 添加子任务
workflow.getChildren().add(task1);
workflow.getChildren().add(task2);
```

### ParallelWorkflow（并行工作流）

```java
ParallelWorkflow workflow = new ParallelWorkflow();
workflow.setId("parallel_id");
workflow.setName("并行工作流");

// 添加并行任务
workflow.getChildren().add(task1);
workflow.getChildren().add(task2);
workflow.getChildren().add(task3);
```

### SingleTask（单个任务）

```java
SingleTask task = new SingleTask();
task.setId("task_id");
task.setName("任务名称");
task.setDescription("任务描述");
task.setExecutorBeanName("executorBeanName");

// 配置重试
RetryPolicy retry = new RetryPolicy();
task.setRetryPolicy(retry);

// 配置降级
FallbackPolicy fallback = new FallbackPolicy();
task.setFallbackPolicy(fallback);
```

### ExecutionContext（执行上下文）

```java
ExecutionContext context = new ExecutionContext();

// 设置数据
context.put("orderId", "ORDER-001");
context.put("userId", "USER-001");
context.put("amount", 100.0);

// 获取数据
String orderId = context.get("orderId", String.class);
Double amount = context.get("amount", Double.class);

// 获取任意对象
Object value = context.get("key");
```

### RetryPolicy（重试策略）

```java
RetryPolicy retry = new RetryPolicy();

// 基本配置
retry.setMaxAttempts(3);              // 最大重试次数
retry.setBackoffPeriod(1000);         // 重试间隔（毫秒）

// 指数退避
retry.setExponentialBackoff(true);    // 启用指数退避
retry.setMultiplier(2.0);             // 退避倍数

// 异常类型配置
retry.setRetryableExceptions(new Class[]{TimeoutException.class});
retry.setNotRetryableExceptions(new Class[]{BusinessException.class});
```

### FallbackPolicy（降级策略）

```java
FallbackPolicy fallback = new FallbackPolicy();

// 启用降级
fallback.setEnabled(true);

// 静态降级值
fallback.setStaticFallbackValue(Map.of("status", "FALLBACK"));

// 自定义降级执行器
fallback.setFallbackExecutorBeanName("fallbackExecutor");
fallback.setFallbackMethodName("fallbackMethod");

// 熔断器配置
fallback.setUseCircuitBreaker(true);
fallback.setFailureRateThreshold(50.0f);
fallback.setWaitDurationInOpenState(60000);
fallback.setPermittedNumberOfCallsInHalfOpenState(3);
```

### TaskExecutor（任务执行器接口）

```java
@Component("myExecutor")
public class MyExecutor implements TaskExecutor {

    @Override
    public Object execute(SingleTask task, ExecutionContext context) {
        // 从上下文获取参数
        String orderId = context.get("orderId", String.class);

        // 执行业务逻辑
        Object result = doBusinessLogic(orderId);

        // 返回结果
        return result;
    }
}
```

### WorkflowResult（执行结果）

```java
WorkflowResult result = engine.execute(workflow, context);

// 检查是否成功
if (result.isSuccess()) {
    System.out.println("执行成功");
} else {
    System.out.println("执行失败: " + result.getMessage());
}

// 获取执行时间
long executionTime = result.getExecutionTime();

// 获取结果数据
Object data = result.getData();

// 获取子任务结果
List<WorkflowResult> subResults = result.getResults();

// 获取扩展属性
Object attr = result.getAttributes().get("key");
```

## REST API

### 工作流管理

#### 创建工作流
```http
POST /api/workflows
Content-Type: application/json

{
  "name": "工作流名称",
  "description": "工作流描述",
  "definition": "{...JSON定义...}",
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
  "name": "更新后的名称",
  "definition": "{...更新的JSON定义...}"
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
    "orderId": "ORDER-001",
    "userId": "USER-001"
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

## 常用代码片段

### 创建顺序工作流

```java
SequentialWorkflow workflow = new SequentialWorkflow();
workflow.setId("order_process");
workflow.setName("订单处理");

SingleTask task1 = createTask("validate", "验证", "validator");
SingleTask task2 = createTask("process", "处理", "processor");
SingleTask task3 = createTask("save", "保存", "saver");

workflow.getChildren().addAll(List.of(task1, task2, task3));
```

### 创建并行工作流

```java
ParallelWorkflow workflow = new ParallelWorkflow();
workflow.setId("notifications");
workflow.setName("并发通知");

SingleTask email = createTask("email", "邮件", "emailService");
SingleTask sms = createTask("sms", "短信", "smsService");
SingleTask push = createTask("push", "推送", "pushService");

workflow.getChildren().addAll(List.of(email, sms, push));
```

### 创建带重试的任务

```java
SingleTask task = createTask("retry_task", "重试任务", "executor");

RetryPolicy retry = new RetryPolicy();
retry.setMaxAttempts(3);
retry.setBackoffPeriod(1000);
retry.setExponentialBackoff(true);

task.setRetryPolicy(retry);
```

### 创建带降级的任务

```java
SingleTask task = createTask("fallback_task", "降级任务", "executor");

FallbackPolicy fallback = new FallbackPolicy();
fallback.setEnabled(true);
fallback.setStaticFallbackValue(Map.of("status", "FALLBACK"));

task.setFallbackPolicy(fallback);
```

### 执行工作流并处理结果

```java
// 创建工作流
SequentialWorkflow workflow = createWorkflow();

// 创建上下文
ExecutionContext context = new ExecutionContext();
context.put("orderId", "ORDER-001");

// 执行
WorkflowResult result = engine.execute(workflow, context);

// 处理结果
if (result.isSuccess()) {
    log.info("执行成功，耗时: {}ms", result.getExecutionTime());

    // 处理子任务结果
    for (WorkflowResult subResult : result.getResults()) {
        log.info("子任务: {}, 成功: {}",
            subResult.getWorkflowId(),
            subResult.isSuccess());
    }
} else {
    log.error("执行失败: {}", result.getMessage());
}
```

### 持久化工作流

```java
@Autowired
private ObjectMapper objectMapper;

@Autowired
private WorkflowRepository workflowRepository;

// 保存
WorkflowEntity entity = new WorkflowEntity();
entity.setName("我的工作流");
entity.setDefinition(objectMapper.writeValueAsString(workflow));
workflowRepository.save(entity);

// 加载
WorkflowEntity entity = workflowRepository.findById(id).orElseThrow();
WorkflowDefinition workflow = objectMapper.readValue(
    entity.getDefinition(),
    WorkflowDefinition.class
);
```

## 配置示例

### application.yml

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/workflow_db
    username: root
    password: password

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

logging:
  level:
    com.orchestrator: DEBUG
    com.orchestrator.engine: DEBUG
```

## 异常处理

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
        // 其他异常
        log.error("任务执行异常", e);
        throw e;
    }
}
```
