# RabbitMQ 消息队列架构设计文档

## 1. 概述

本文档描述了 ERP 系统中 RabbitMQ 消息队列的架构设计，包括配置拆分、Outbox Pattern 实现、死信队列机制、消息可靠性保障等核心内容。

### 1.1 设计目标

- **服务解耦**：各微服务通过消息队列异步通信，降低耦合度
- **消息可靠**：确保消息不丢失，支持失败重试和死信处理
- **租户隔离**：消息携带租户ID，保证多租户数据隔离
- **配置清晰**：通用配置与业务配置分离，便于维护

---

## 2. 配置架构

### 2.1 配置拆分原则

采用**分层配置**策略，将 RabbitMQ 配置拆分为通用配置和各服务独立配置：

```
erp-common (通用配置)
├── 消息转换器 (Jackson2JsonMessageConverter)
├── RabbitTemplate (含租户拦截器 + ConfirmCallback + ReturnCallback)
├── 主题交换机 (erp.topic.exchange) - 统一使用
└── 死信交换机 (erp.dlx.exchange) + 死信队列声明

各业务服务 (独立配置)
├── erp-inventory: 库存队列 + 绑定关系（主题交换机 + 死信配置）
├── erp-purchase: 采购队列 + 绑定关系（主题交换机 + 死信配置）
├── erp-finance: 财务队列 + 绑定关系（主题交换机 + 死信配置）
└── erp-sale: 销售队列 + 绑定关系（主题交换机 + 死信配置）
```

### 2.2 通用配置 (erp-common)

**文件位置**: `erp-common/src/main/java/com/erp/common/mq/RabbitMQConfig.java`

**职责**:

- JSON 消息序列化/反序列化
- RabbitTemplate 配置（含生产者租户拦截器、ConfirmCallback、ReturnCallback）
- 主题交换机声明（统一使用，通过精确路由键实现类似直连交换机的功能）
- mandatory 标志启用 + ReturnCallback 未路由检测
- 死信交换机声明及各业务死信队列绑定

**关键代码**:

```java
@Bean
public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, 
                                     MessageConverter messageConverter) {
    RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
    rabbitTemplate.setMessageConverter(messageConverter);
    
    // 生产者租户拦截器：自动添加租户ID到消息头
    rabbitTemplate.setBeforePublishPostProcessors(new TenantMessagePostProcessor());
    
    // 启用 mandatory 标志：检测未路由消息
    rabbitTemplate.setMandatory(true);
    
    // ConfirmCallback：确认消息是否到达交换机
    rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
        if (correlationData != null && correlationData.getId() != null) {
            String messageId = correlationData.getId();
            CompletableFuture<Boolean> future = messageConfirmFutures.get(messageId);
            if (future != null) {
                if (ack) {
                    log.debug("消息已到达交换机: messageId={}", messageId);
                    future.complete(true);
                } else {
                    log.error("❌ 消息未到达交换机: messageId={}, cause={}", messageId, cause);
                    future.complete(false);
                }
            }
        }
    });
    
    // ReturnCallback：记录未路由消息
    rabbitTemplate.setReturnsCallback(returned -> {
        String messageId = returned.getMessage().getMessageProperties().getCorrelationId();
        log.error("⚠️ 消息未路由到任何队列！exchange={}, routingKey={}, messageId={}",
                returned.getExchange(), returned.getRoutingKey(), messageId);
        unroutedMessages.put(messageId, true);
        
        // 同时完成对应的 Future（标记为失败）
        CompletableFuture<Boolean> future = messageConfirmFutures.get(messageId);
        if (future != null && !future.isDone()) {
            future.complete(false);
        }
    });
    
    return rabbitTemplate;
}
```

### 2.3 各服务独立配置

#### 2.3.1 库存服务 (erp-inventory)

**文件位置**: `erp-inventory/src/main/java/com/erp/inventory/infrastructure/mq/InventoryMQConfig.java`

**队列**: `erp.inventory.queue`（配置死信队列）

**死信配置**:

- 死信交换机: `erp.dlx.exchange`
- 死信路由键: `erp.inventory.queue`
- 队列最大长度: 10000

**绑定关系**:

- 采购订单审核通过 → 库存队列 (routingKey: `purchase.PurchaseOrderAuditedEvent`)

**监听器**: `InventoryMQListener`

- 重试策略: 最多3次，超过后转入死信队列
- 手动ACK模式
- 事件类型路由: `PurchaseOrderAuditedEvent`、`PurchaseOrderCancelledEvent`

#### 2.3.2 采购服务 (erp-purchase)

**文件位置**: `erp-purchase/src/main/java/com/erp/purchase/infrastructure/mq/PurchaseMQConfig.java`

**队列**: `erp.purchase.queue`（配置死信队列）

**死信配置**:

- 死信交换机: `erp.dlx.exchange`
- 死信路由键: `erp.purchase.queue`
- 队列最大长度: 10000

**绑定关系**:

- 入库确认 → 采购队列 (routingKey: `inventory.inbound.confirmed`)
- 库存低水位预警 → 采购队列 (routingKey: `inventory.low.warning`)

**监听器**: `PurchaseMQListener`

- 重试策略: 最多3次，超过后转入死信队列
- 手动ACK模式
- 事件类型路由: `InboundConfirmedEvent`、`PaymentCompletedEvent`

#### 2.3.3 财务服务 (erp-finance)

**文件位置**: `erp-finance/src/main/java/com/erp/finance/infrastructure/mq/FinanceMQConfig.java`

**队列**: `erp.finance.queue`（配置死信队列）

**死信配置**:

- 死信交换机: `erp.dlx.exchange`
- 死信路由键: `erp.finance.queue`
- 队列最大长度: 10000

**绑定关系**:

- 入库确认 → 财务队列 (routingKey: `inventory.inbound.confirmed`)
- 出库确认 → 财务队列 (routingKey: `inventory.outbound.confirmed`)
- 采购订单审核通过 → 财务队列 (routingKey: `purchase.PurchaseOrderAuditedEvent`)

**监听器**: `FinanceEventListener`

- 重试策略: 最多3次，超过后转入死信队列
- 手动ACK模式
- 事件类型路由: `PurchaseOrderAuditedEvent`、`SALE_ORDER_APPROVED`、`InboundConfirmedEvent`、`OUTBOUND_ORDER_CONFIRMED`

#### 2.3.4 销售服务 (erp-sale)

**文件位置**: `erp-sale/src/main/java/com/erp/sale/infrastructure/mq/SaleMQConfig.java`

**队列**: `erp.sale.queue`（配置死信队列）

**死信配置**:

- 死信交换机: `erp.dlx.exchange`
- 死信路由键: `erp.sale.queue`
- 队列最大长度: 10000

**绑定关系**:

- 出库确认 → 销售队列 (routingKey: `inventory.outbound.confirmed`)

**监听器**: 待实现

---

## 6. Outbox Pattern 实现

### 3.1 为什么需要 Outbox Pattern？

**问题场景**:

1. 业务操作和发送 MQ 消息不在同一事务中
2. 如果业务成功但 MQ 发送失败，会导致数据不一致
3. 直接发送 MQ 无法保证消息可靠投递

**解决方案**:

- 将领域事件保存到本地消息表（与业务操作在同一事务）
- 定时任务异步扫描并发送到 RabbitMQ
- 保证最终一致性

### 3.2 架构流程

```
┌─────────────┐
│  业务操作    │
│  (事务内)    │
└──────┬──────┘
       │
       ├─→ 保存业务数据到数据库
       │
       └─→ 保存事件到 domain_event_outbox 表
            (status = 0 待发送)
       
┌─────────────┐
│  定时任务    │ (每5秒执行一次)
│ (独立线程)   │
└──────┬──────┘
       │
       ├─→ 查询 status = 0 的事件
       │
       ├─→ 乐观锁抢占 (CAS 更新 status = 1 处理中)
       │
       ├─→ 发送到 RabbitMQ
       │
       ├─→ 检查消息是否成功路由
       │    ├─ ✅ 已路由 → 更新 status = 2 已发送
       │    └─ ❌ 未路由 → 重置 status = 0 待发送 (下次重试)
       │
       └─→ 异常处理 → 重置 status = 0 待发送 (最多重试10次)
```

### 3.3 核心组件

#### 3.3.1 本地消息表结构

```sql
CREATE TABLE domain_event_outbox (
    id             BIGINT PRIMARY KEY,
    tenant_id      BIGINT NOT NULL,
    event_id       VARCHAR(64) NOT NULL UNIQUE,
    event_type     VARCHAR(100) NOT NULL,
    aggregate_id   BIGINT NOT NULL,
    aggregate_type VARCHAR(100),
    event_data     JSONB NOT NULL,
    routing_key    VARCHAR(100) NOT NULL,
    status         SMALLINT NOT NULL DEFAULT 0,  -- 0-待发送 1-处理中 2-已发送 3-失败
    retry_count    INT DEFAULT 0,
    error_message  TEXT,
    sent_at        TIMESTAMP,
    create_time    TIMESTAMP NOT NULL DEFAULT NOW(),
    update_time    TIMESTAMP
);

-- 索引
CREATE INDEX idx_outbox_status ON domain_event_outbox (status);
CREATE INDEX idx_outbox_create_time ON domain_event_outbox (create_time);
CREATE INDEX idx_outbox_tenant ON domain_event_outbox (tenant_id, status);
```

#### 3.3.2 事件发布器

**文件位置**: `erp-common/src/main/java/com/erp/common/mq/EventMessagePublisher.java`

**职责**: 将领域事件保存到本地消息表

```java
@Transactional
public void publish(BaseDomainEvent event, String routingKey) {
    Long tenantId = TenantContextHolder.getTenantId();
    outboxRepository.save(event, routingKey, tenantId);
    // 注意：这里只保存到数据库，不直接发送 MQ
}
```

#### 3.3.3 定时任务处理器

**文件位置**: `erp-common/src/main/java/com/erp/common/mq/EventOutboxProcessor.java`

**职责**: 定时扫描并发送待处理事件

**关键特性**:

1. **条件启用**: 使用 `@ConditionalOnProperty` 控制是否启动
2. **批量查询**: 每次最多查询 100 条待发送事件
3. **乐观锁抢占**: 避免多实例重复处理
4. **路由检测**: 发送后检查消息是否成功路由到队列
5. **失败重试**: 最多重试 10 次，超过标记为永久失败

```java
@Component
@ConditionalOnProperty(name = "erp.mq.outbox.enabled", 
                       havingValue = "true", 
                       matchIfMissing = false)
public class EventOutboxProcessor {
    
    @Scheduled(fixedDelay = 300000) // 每5分钟执行一次
    public void processPendingEvents() {
        List<EventOutboxPO> pendingEvents = outboxRepository.findPendingEvents();
        
        for (EventOutboxPO outbox : pendingEvents) {
            processSingleEvent(outbox);
        }
    }
    
    private void processSingleEvent(EventOutboxPO outbox) {
        // 1. 设置租户上下文
        TenantContextHolder.setTenantId(outbox.getTenantId());
        
        try {
            // 2. 乐观锁抢占
            boolean claimed = outboxRepository.claimEvent(outbox.getId());
            if (!claimed) return;
            
            // 3. 反序列化事件
            BaseDomainEvent event = deserialize(outbox);
            
            // 4. 生成消息ID
            String messageId = UUID.randomUUID().toString();
            
            // 5. 创建异步确认 Future
            CompletableFuture<Boolean> confirmFuture = 
                RabbitMQConfig.createMessageConfirmFuture(messageId);
            
            // 6. 发送到 RabbitMQ（使用主题交换机）
            rabbitTemplate.convertAndSend(
                RabbitMQConstants.EXCHANGE_TOPIC,
                outbox.getRoutingKey(),
                event,
                message -> {
                    message.getMessageProperties().setCorrelationId(messageId);
                    return message;
                }
            );
            
            // 7. 等待 ConfirmCallback 回调结果（最多等待3秒）
            Boolean confirmed = confirmFuture.get(3, TimeUnit.SECONDS);
            
            // 8. 检查确认结果
            if (!confirmed) {
                throw new RuntimeException("消息发送失败！请检查交换机、队列绑定、路由键");
            }
            
            // 9. 确认发送成功
            outboxRepository.confirmSent(outbox.getId());
            
            // 10. 清理消息记录
            RabbitMQConfig.clearMessageConfirmRecord(messageId);
            
        } catch (Exception e) {
            // 11. 失败重置，下次重试
            outboxRepository.resetForRetry(outbox.getId(), e.getMessage());
        } finally {
            TenantContextHolder.clear();
        }
    }
}
```

### 3.4 启用配置

只有需要使用 Outbox Pattern 的服务才启用定时任务：

**erp-purchase/application.yml**:

```yaml
erp:
  mq:
    outbox:
      enabled: true  # 启用 Outbox 定时任务
```

**其他服务**: 不配置或设置为 `false`

---

## 4. 死信队列机制

### 4.1 什么是死信队列？

死信队列(Dead Letter Queue, DLQ)是RabbitMQ中的一种特殊队列，用于接收无法被正常消费的消息。当消息满足以下条件之一时，会被转发到死信队列：

1. **消息被拒绝** (`basicReject`/`basicNack`) 且 `requeue=false`
2. **消息TTL过期** (Time-To-Live)
3. **队列达到最大长度**

### 4.2 架构设计

```
业务队列 (erp.xxx.queue)
    ↓ 消费失败 requeue=true (最多3次)
业务队列 (重试中...)
    ↓ 第4次失败 requeue=false
死信交换机 (erp.dlx.exchange)
    ↓ 路由
死信队列 (erp.xxx.dlq)
    ↓ 监听记录
告警日志
```

### 4.3 配置说明

#### 4.3.1 死信交换机和队列声明

**文件位置**: `erp-common/src/main/java/com/erp/common/mq/RabbitMQConfig.java`

```java
// 创建死信交换机
@Bean
public TopicExchange deadLetterExchange() {
    return new TopicExchange(RabbitMQConstants.EXCHANGE_DEAD_LETTER, true, false);
}

// 创建各业务死信队列
@Bean
public Queue inventoryDeadLetterQueue() {
    return new Queue(RabbitMQConstants.DLQ_INVENTORY_QUEUE, true);
}

// 绑定死信队列到死信交换机
@Bean
public Binding inventoryDeadLetterBinding(...) {
    return BindingBuilder.bind(deadLetterQueue)
            .to(deadLetterExchange)
            .with(RabbitMQConstants.INVENTORY_QUEUE + ".#");
}
```

#### 4.3.2 业务队列配置死信参数

每个业务队列在创建时都配置了死信交换机和路由键：

```java
@Bean
public Queue inventoryQueue() {
    Map<String, Object> args = new HashMap<>();
    // 设置死信交换机
    args.put("x-dead-letter-exchange", RabbitMQConstants.EXCHANGE_DEAD_LETTER);
    // 设置死信路由键
    args.put("x-dead-letter-routing-key", RabbitMQConstants.INVENTORY_QUEUE);
    // 设置队列最大长度
    args.put("x-max-length", 10000);
    return new Queue(RabbitMQConstants.INVENTORY_QUEUE, true, false, false, args);
}
```

### 4.4 重试策略

#### 4.4.1 重试机制

- **最大重试次数**: 3次
- **重试方式**: `basicNack(deliveryTag, false, true)` 重新入队
- **超过限制**: `basicNack(deliveryTag, false, false)` 转入死信队列

#### 4.4.2 重试次数获取

通过RabbitMQ的 `x-death` 消息头获取当前重试次数：

```java
private int getRetryCount(Message message) {
    Object xDeathHeader = message.getMessageProperties().getHeader("x-death");
    if (xDeathHeader instanceof List) {
        List<?> deathList = (List<?>) xDeathHeader;
        if (!deathList.isEmpty()) {
            Map<?, ?> deathInfo = (Map<?, ?>) deathList.get(0);
            Object count = deathInfo.get("count");
            if (count instanceof Number) {
                return ((Number) count).intValue();
            }
        }
    }
    return 0;
}
```

#### 4.4.3 消费者实现示例

所有业务监听器都已实现统一的重试逻辑：

```java
@RabbitListener(queues = RabbitMQConstants.XXX_QUEUE, ackMode = "MANUAL")
public void handleEvent(Message message, Channel channel, Map<String, Object> body) {
    long deliveryTag = message.getMessageProperties().getDeliveryTag();
    
    try {
        // 业务处理逻辑
        processBusinessLogic(body);
        
        // 成功ACK
        channel.basicAck(deliveryTag, false);
        
    } catch (Exception e) {
        Integer retryCount = getRetryCount(message);
        log.error("处理消息失败: retryCount={}", retryCount, e);
        
        try {
            if (retryCount >= 3) {
                // 超过最大重试次数,转入死信队列
                channel.basicNack(deliveryTag, false, false);
                log.error("消息已转入死信队列: deliveryTag={}", deliveryTag);
            } else {
                // 重新入队重试
                channel.basicNack(deliveryTag, false, true);
                log.warn("消息重新入队,重试次数: {}/3", retryCount);
            }
        } catch (IOException ioException) {
            log.error("NACK消息失败", ioException);
        }
    }
}
```

### 4.5 死信队列监听

**文件位置**: `erp-common/src/main/java/com/erp/common/mq/DeadLetterQueueListener.java`

统一监听所有业务的死信队列，记录详细日志并触发告警：

```java
@Component
public class DeadLetterQueueListener {

    @RabbitListener(queues = RabbitMQConstants.DLQ_INVENTORY_QUEUE)
    public void handleInventoryDeadLetter(Message message, Channel channel) {
        handleDeadLetter(message, channel, "inventory");
    }

    @RabbitListener(queues = RabbitMQConstants.DLQ_PURCHASE_QUEUE)
    public void handlePurchaseDeadLetter(Message message, Channel channel) {
        handleDeadLetter(message, channel, "purchase");
    }

    @RabbitListener(queues = RabbitMQConstants.DLQ_SALE_QUEUE)
    public void handleSaleDeadLetter(Message message, Channel channel) {
        handleDeadLetter(message, channel, "sale");
    }

    @RabbitListener(queues = RabbitMQConstants.DLQ_FINANCE_QUEUE)
    public void handleFinanceDeadLetter(Message message, Channel channel) {
        handleDeadLetter(message, channel, "finance");
    }

    private void handleDeadLetter(Message message, Channel channel, String queueType) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        String messageId = message.getMessageProperties().getMessageId();
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String exchange = message.getMessageProperties().getReceivedExchange();
        
        // 提取消息内容（用于日志）
        String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
        if (messageBody.length() > 500) {
            messageBody = messageBody.substring(0, 500) + "...";
        }

        log.error("❌ 收到死信消息！queueType={}, messageId={}, routingKey={}, exchange={}, body={}",
                queueType, messageId, routingKey, exchange, messageBody);
        
        // TODO: 集成告警系统（钉钉、企业微信等）
        // alertService.sendDeadLetterAlert(queueType, messageId, routingKey, messageBody);
        
        // ACK死信消息（避免重复消费）
        try {
            channel.basicAck(deliveryTag, false);
        } catch (IOException e) {
            log.error("ACK死信消息失败", e);
        }
    }
}
```

### 4.6 运维指南

#### 4.6.1 查看死信队列消息

**方法1: RabbitMQ Management UI**

1. 访问 `http://your-rabbitmq-server:15672`
2. 进入 **Queues** 标签页
3. 查找 `erp.xxx.dlq` 队列
4. 点击队列名称查看消息详情

**方法2: 命令行工具**

```bash
# 查看死信队列消息数量
rabbitmqctl list_queues name messages | grep dlq

# 输出示例:
# erp.inventory.dlq    5
# erp.purchase.dlq     2
# erp.finance.dlq      0
```

#### 4.6.2 处理死信消息

**场景1: 临时性错误** (网络抖动、依赖服务短暂不可用)

**处理方式**: 重新发布消息

```bash
# 1. 从死信队列获取消息内容
# 2. 修复问题后,手动重新发送到原业务队列
rabbitmqadmin publish exchange=erp.topic.exchange routing_key=erp.purchase.queue payload='{"eventType":"..."}'
```

**场景2: 代码Bug导致消费失败**

**处理方式**:

1. 修复代码并重新部署
2. 从死信队列重新消费消息
3. 验证业务数据一致性

**场景3: 脏数据导致无法处理**

**处理方式**:

1. 分析消息内容和错误日志
2. 清理或修正脏数据
3. 丢弃死信消息 (ACK确认)

#### 4.6.3 清空死信队列

```bash
# 清空指定死信队列
rabbitmqctl purge_queue erp.purchase.dlq

# 清空所有死信队列
rabbitmqctl list_queues name | grep dlq | xargs -I {} rabbitmqctl purge_queue {}
```

⚠️ **警告**: 清空前务必确认消息不再需要!

---

## 5. 消息可靠性保障

### 4.1 双重确认机制（ConfirmCallback + ReturnCallback）

**问题**: RabbitMQ 默认情况下，如果消息发送到交换机但没有匹配的队列，会**静默丢弃**消息。

**解决方案**: 采用双重确认机制

#### 4.1.1 ConfirmCallback - 确认消息到达交换机

```java
rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
    String messageId = correlationData.getId();
    CompletableFuture<Boolean> future = messageConfirmFutures.get(messageId);
    
    if (ack) {
        // 消息已成功到达交换机
        future.complete(true);
    } else {
        // 消息未到达交换机（网络异常、交换机不存在等）
        log.error("❌ 消息未到达交换机: messageId={}, cause={}", messageId, cause);
        future.complete(false);
    }
});
```

#### 4.1.2 ReturnCallback - 确认消息路由到队列

```java
rabbitTemplate.setMandatory(true); // 必须启用

rabbitTemplate.setReturnsCallback(returned -> {
    String messageId = returned.getMessage().getMessageProperties().getCorrelationId();
    log.error("⚠️ 消息未路由到任何队列！routingKey={}", returned.getRoutingKey());
    
    // 标记为未路由
    unroutedMessages.put(messageId, true);
    
    // 完成 Future（标记为失败）
    CompletableFuture<Boolean> future = messageConfirmFutures.get(messageId);
    if (future != null && !future.isDone()) {
        future.complete(false);
    }
});
```

#### 4.1.3 发送时使用 CompletableFuture 等待确认

```java
// 1. 生成消息ID
String messageId = UUID.randomUUID().toString();

// 2. 创建异步确认 Future
CompletableFuture<Boolean> confirmFuture = 
    RabbitMQConfig.createMessageConfirmFuture(messageId);

// 3. 发送消息
rabbitTemplate.convertAndSend(exchange, routingKey, event,
    message -> {
        message.getMessageProperties().setCorrelationId(messageId);
        return message;
    });

// 4. 等待确认结果（最多等待3秒）
Boolean confirmed = confirmFuture.get(3, TimeUnit.SECONDS);

if (!confirmed) {
    throw new RuntimeException("消息发送失败！请检查交换机、队列绑定、路由键");
}

// 5. 确认成功，更新 Outbox 状态
outboxRepository.confirmSent(outbox.getId());
```

**优势对比**:

| 方案                | 可靠性        | 性能      | 实现复杂度 |
|-------------------|------------|---------|-------|
| Thread.sleep()    | ❌ 低（时序不确定） | ❌ 阻塞线程  | 简单    |
| CompletableFuture | ✅ 高（异步回调）  | ✅ 非阻塞等待 | 中等    |

**确认流程**:

```
Producer → Exchange (ConfirmCallback) → Queue (ReturnCallback) → Consumer
              ↓                              ↓
          如果失败                      如果失败
              └──────────→ 都标记为 confirmed=false
                           ↓
                     抛异常触发重试
                           ↓
                  Outbox 重置为"待发送"
```

### 4.2 失败重试机制

**重试策略**:

- 最大重试次数: 10 次
- 重试间隔: 由定时任务频率决定（默认 5 分钟）
- 超过最大重试次数: 标记为永久失败（status = 3），需要人工介入

**状态流转**:

```
待发送(0) → 处理中(1) → 已发送(2)
     ↑           |
     |           ↓ (失败)
     └──── 待发送(0) [retry_count++]
                 
                 ↓ (retry_count >= 10)
              失败(3) [永久失败]
```

### 4.3 多实例环境下的并发控制

**问题**: 多个服务实例同时运行定时任务，可能导致重复发送。

**解决方案**: 乐观锁抢占机制

```java
// SQL: UPDATE domain_event_outbox 
//      SET status = 1, update_time = NOW()
//      WHERE id = #{id} AND status = 0
public boolean claimEvent(Long id) {
    int affectedRows = mapper.claimEvent(id, STATUS_PENDING, STATUS_PROCESSING);
    return affectedRows > 0; // 只有一个实例能抢占成功
}
```

---

## 7. 租户隔离机制

### 5.1 生产者端

**自动添加租户ID到消息头**:

```java
private static class TenantMessagePostProcessor implements MessagePostProcessor {
    @Override
    public Message postProcessMessage(Message message) {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId != null) {
            message.getMessageProperties()
                   .setHeader("X-Tenant-Id", String.valueOf(tenantId));
        }
        return message;
    }
}
```

### 5.2 消费者端

**AOP 切面自动提取租户ID**:

**文件位置**: `erp-common/src/main/java/com/erp/common/tenant/TenantMessageConsumerAspect.java`

```java
@Around("@annotation(org.springframework.amqp.rabbit.annotation.RabbitListener)")
public Object aroundRabbitListener(ProceedingJoinPoint joinPoint) throws Throwable {
    Long tenantId = extractTenantIdFromMessage(joinPoint.getArgs());
    
    try {
        TenantContextHolder.setTenantId(tenantId);
        return joinPoint.proceed();
    } finally {
        TenantContextHolder.clear(); // 确保清理上下文
    }
}
```

---

## 8. 消息监听器

### 6.1 监听器架构设计

#### 6.1.1 分层职责

**基础设施层 (Infrastructure Layer)**:

- **职责**: 接收 MQ 消息、提取租户上下文、事件类型路由
- **组件**: `InventoryMQListener`、`PurchaseMQListener` 等
- **特点**: 依赖 Spring AMQP 技术组件 (`@RabbitListener`)

**应用层 (Application Layer)**:

- **职责**: MQ 消息转换为业务 DTO、调用应用服务
- **组件**: `EventConverter` (事件转换器)
- **特点**: 纯数据转换，不包含业务逻辑

**应用服务层 (Application Service Layer)**:

- **职责**: 业务编排、事务管理、领域对象操作
- **组件**: `InboundOrderAppService` 等
- **特点**: 包含业务流程控制

#### 6.1.2 事件类型路由机制

**设计原则**:

- 一个队列可能包含多种事件类型
- 监听器根据消息体中的 `eventType` 字段进行路由
- 支持灵活扩展新的事件类型
- **采用策略模式 + Map 路由**,避免冗长的 if-else/switch-case 分支

**消息格式**:

```json
{
  "eventId": "uuid-xxx",
  "eventType": "PurchaseOrderAuditedEvent",
  "tenantId": 1,
  "timestamp": "2026-04-12T10:00:00",
  "sourceService": "erp-purchase",
  "purchaseOrderId": 1001,
  "totalAmount": 5000.00,
  "items": [...]
}
```

**路由示例 (策略模式)**:

```java
@Component
@RequiredArgsConstructor
public class InventoryMQListener {
    
    private final InboundOrderAppService inboundOrderAppService;
    
    // 1. 定义事件处理器映射表 (编译期绑定,运行时无反射开销)
    private final Map<String, Consumer<Map<String, Object>>> eventHandlers = Map.of(
        "PurchaseOrderAuditedEvent", this::handlePurchaseOrderAudited,
        "PurchaseOrderCancelledEvent", this::handlePurchaseOrderCancelled
    );
    
    // 2. 统一入口 - 简洁清晰
    @RabbitListener(queues = RabbitMQConstants.INVENTORY_QUEUE, ackMode = "MANUAL")
    public void handleInventoryEvent(Message message, Channel channel, Map<String, Object> messageBody) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        
        try {
            String eventType = (String) messageBody.get("eventType");
            if (eventType == null) {
                log.error("MQ消息缺少eventType字段");
                channel.basicAck(deliveryTag, false);
                return;
            }
            
            // 3. 路由到对应处理器 (O(1) HashMap查找)
            Consumer<Map<String, Object>> handler = eventHandlers.get(eventType);
            if (handler != null) {
                handler.accept(messageBody);  // 直接方法调用,非反射
            } else {
                log.warn("未知的事件类型: {}", eventType);
            }
            
            // 4. 成功ACK
            channel.basicAck(deliveryTag, false);
            
        } catch (Exception e) {
            log.error("处理MQ消息失败", e);
            channel.basicNack(deliveryTag, false, true);  // 失败重试
        }
    }
    
    // 5. 每个事件独立处理方法 (单一职责)
    private void handlePurchaseOrderAudited(Map<String, Object> message) {
        // 业务逻辑...
    }
    
    private void handlePurchaseOrderCancelled(Map<String, Object> message) {
        // 业务逻辑...
    }
}
```

**优势对比**:

| 维度          | if-else/switch | 策略模式 + Map                 |
|-------------|----------------|----------------------------|
| **可读性**     | ❌ 嵌套深,难理解      | ✅ 扁平化,一目了然                 |
| **可维护性**    | ❌ 新增事件要改条件分支   | ✅ 只需加一行Map配置               |
| **可测试性**    | ❌ 难以单独测试某个分支   | ✅ 每个handler可独立单元测试         |
| **符合SOLID** | ❌ 违反开闭原则       | ✅ 对扩展开放,对修改关闭              |
| **性能**      | 🚀 快 (跳转表)     | 🚀 快 (HashMap O(1) + 直接调用) |
| **代码行数**    | ~80行           | ~60行 (减少25%)               |

**实现原理**:

- **编译期绑定**: `this::handleMethod` 在编译期确定目标方法
- **Lambda对象**: 生成匿名内部类或 Lambda Metafactory
- **运行时调用**: `invokespecial/invokevirtual` 字节码指令 (非反射)
- **零成本抽象**: 性能几乎等同于普通方法调用

### 6.2 库存服务监听器

**文件位置**: `erp-inventory/src/main/java/com/erp/inventory/infrastructure/mq/InventoryMQListener.java`

**监听队列**: `erp.inventory.queue`

**处理事件**:

- 采购订单审核通过事件 → 创建入库单
- 采购订单取消事件 → 取消入库单 (待实现)

**核心流程**:

```java
// 1. 基础设施层：接收消息并路由 (策略模式)
@RabbitListener(queues = RabbitMQConstants.INVENTORY_QUEUE, ackMode = "MANUAL")
public void handleInventoryEvent(Message message, Channel channel, Map<String, Object> messageBody) {
    // 提取租户上下文
    // 根据 eventType 从 Map 路由到具体处理器
    // 手动ACK/NACK
}

// 2. 应用层：消息转换为 DTO
private void handlePurchaseOrderAudited(Map<String, Object> message) {
    // 使用 EventConverter 转换
    InboundOrderReqDTO reqDTO = EventConverter.convertPurchaseOrderAuditedToInboundOrderReq(message);
    
    // 生成入库单号
    reqDTO.setInboundNo(businessNoGenerator.generateInboundNo());
    
    // 调用应用服务
    inboundOrderAppService.createInboundOrder(reqDTO);
}

// 3. 应用服务层：业务编排
@Transactional
public void createInboundOrder(InboundOrderReqDTO reqDTO) {
    // 领域对象转换
    // 持久化
    // 发布领域事件（如需要）
}
```

**事件转换器**: `EventConverter`

- **文件位置**: `erp-inventory/src/main/java/com/erp/inventory/application/converter/EventConverter.java`
- **职责**: 将 MQ 消息 Map 转换为业务 DTO
- **优势**:
    - 职责分离：监听器只负责接收和路由
    - 易于测试：转换逻辑可独立单元测试
    - 易于维护：新增事件类型只需添加转换方法

### 6.3 采购服务监听器

**文件位置**: `erp-purchase/src/main/java/com/erp/purchase/infrastructure/mq/PurchaseMQListener.java`

**监听队列**: `erp.purchase.queue`

**处理事件**:

- 入库确认事件 (`InboundConfirmedEvent`) → 更新采购入库单状态为已完成
- 付款完成事件 (`PaymentCompletedEvent`) → 更新采购订单状态为已完成

**特点**:

- 采用策略模式,统一入口 `handlePurchaseEvent()`
- 两个独立 handler 方法处理不同事件
- 手动ACK确保消息可靠性

### 6.4 财务服务监听器

**文件位置**: `erp-finance/src/main/java/com/erp/finance/infrastructure/event/FinanceEventListener.java`

**监听队列**: `erp.finance.queue`

**处理事件**:

- 采购订单审核通过事件 (`PurchaseOrderAuditedEvent`) → 预创建应付账款
- 销售订单审核通过事件 (`SALE_ORDER_APPROVED`) → 创建应收账款
- 入库确认事件 (`InboundConfirmedEvent`) → 根据实际入库数量调整应付账款
- 出库确认事件 (`OUTBOUND_ORDER_CONFIRMED`) → 预留扩展点

**特点**:

- 采用策略模式,4个事件处理器通过 Map 路由
- 消除了原有的长 if-else 分支,代码更清晰
- 易于扩展新的事件类型

---

## 9. 部署与运维

### 9.1 定时任务调度频率

**当前配置**: 每 5 分钟执行一次 (`fixedDelay = 300000`)

**考虑因素**:

- 12 个服务实例 × 1 个启用服务 = 12 个定时任务
- 每次最多处理 100 条事件
- 理论处理能力: 12 × 100 / 5分钟 = 240 条/分钟

**调优建议**:

- 如果事件量大，可降低间隔时间（如 1 分钟）
- 如果事件量小，可增加间隔时间（如 10 分钟）
- 监控 `domain_event_outbox` 表中 `status = 0` 的记录数

### 9.2 监控指标

**关键指标**:

1. **待发送事件数**: `SELECT COUNT(*) FROM domain_event_outbox WHERE status = 0`
2. **处理中事件数**: `SELECT COUNT(*) FROM domain_event_outbox WHERE status = 1`
3. **失败事件数**: `SELECT COUNT(*) FROM domain_event_outbox WHERE status = 3`
4. **平均重试次数**: `SELECT AVG(retry_count) FROM domain_event_outbox WHERE status IN (0, 1)`
5. **死信队列积压数**: `rabbitmqctl list_queues name messages | grep dlq`

**告警阈值**:

- 待发送事件数 > 1000: 警告
- 失败事件数 > 10: 严重告警
- 平均重试次数 > 5: 警告（可能存在配置问题）
- 任一死信队列消息数 > 0: 警告（需人工介入处理）

### 9.3 故障排查

**场景1: 消息未路由**

**症状**:

- 日志中出现 "❌ 消息未到达交换机" 或 "⚠️ 消息未路由到任何队列"
- Outbox 表中事件状态反复在 0（待发送）和 1（处理中）之间切换
- retry_count 不断增加

**排查步骤**:

1. 检查交换机是否存在: `rabbitmqctl list_exchanges`
2. 检查队列是否存在: `rabbitmqctl list_queues`
3. 检查绑定关系: `rabbitmqctl list_bindings`
4. 检查 routingKey 是否正确（常见错误：拼写错误、多余字符）
5. 查看 Outbox 表的 error_message 字段获取详细错误信息

**示例错误**:

```sql
-- 查询失败的事件及原因
SELECT id, event_id, routing_key, retry_count, error_message 
FROM domain_event_outbox 
WHERE status IN (0, 3)
ORDER BY retry_count DESC
LIMIT 10;
```

**场景2: 事件一直处于待发送状态**

**症状**: `status = 0` 的记录长时间不减少

**排查步骤**:

1. 检查定时任务是否启用: 查看日志中是否有 "开始扫描待发送的领域事件"
2. 检查配置: `erp.mq.outbox.enabled` 是否为 `true`
3. 检查数据库连接是否正常
4. 检查是否有异常日志

**场景3: 事件重复发送**

**症状**: 消费者收到重复消息

**排查步骤**:

1. 检查事件表的 `event_id` 唯一约束是否生效
2. 检查消费者是否实现幂等性
3. 检查乐观锁是否正常工作

**场景4: 消息进入死信队列**

**症状**:

- 日志中出现 "消息重试次数已达上限(3)，已转入死信队列"
- 死信队列中有积压消息
- `DeadLetterQueueListener` 记录错误日志

**排查步骤**:

1. 查看死信队列监听器日志，获取消息详情
2. 检查消息内容和路由键是否正确
3. 分析原始业务异常日志，定位根本原因
4. 根据场景选择处理方式（重新发布/修复代码/丢弃消息）

**示例查询**:

```bash
# 查看所有死信队列的消息数量
rabbitmqctl list_queues name messages | grep dlq

# 查看特定死信队列详情（Management UI）
# http://your-rabbitmq-server:15672/#/queues/%2F/erp.purchase.dlq
```

---

## 10. 最佳实践

### 8.1 事件设计规范

1. **事件命名**: `{AggregateName}{Action}Event`，如 `PurchaseOrderAuditedEvent`
2. **事件内容**: 只包含必要字段，避免传输大量数据
3. **事件版本**: 如需变更事件结构，考虑版本兼容性

### 8.2 消费者设计规范

1. **幂等性**: 消费者必须实现幂等性处理
    - **优先使用业务唯一键**：如果业务实体有天然唯一标识（如 `purchase_order_id`、`sale_order_id`），在数据库层面添加唯一约束
    - **应用层预检查**：在插入前先查询是否已存在，避免无效数据库操作
    - **异常捕获**：捕获 `DuplicateKeyException` 处理并发场景下的重复消费
    - **状态变更天然幂等**：基于状态检查的更新操作（如 `if status != COMPLETED`）无需额外处理
    - **金额重算天然幂等**：基于源数据重新计算的操作（非累加）无需额外处理

   **示例代码**:
   ```java
   @Transactional
   public AccountsPayable generateAccountsPayableFromEvent(...) {
       // 1. 预检查：查询是否已存在
       AccountsPayable existing = repository.findByPurchaseOrderId(purchaseOrderId, tenantId);
       if (existing != null) {
           log.warn("应付账款已存在，跳过重复创建: purchaseOrderId={}", purchaseOrderId);
           return existing;
       }
       
       try {
           // 2. 执行创建逻辑
           AccountsPayable payable = calculationService.generate(...);
           return repository.save(payable);
       } catch (DuplicateKeyException e) {
           // 3. 并发冲突处理：重新查询并返回
           log.warn("唯一键冲突（并发场景），重新查询: purchaseOrderId={}", purchaseOrderId);
           return repository.findByPurchaseOrderId(purchaseOrderId, tenantId);
       }
   }
   ```

   **何时使用本地消费记录表**：
    - ❌ **没有业务唯一键**的场景（如统计类事件）
    - ❌ **需要追踪消费历史**（审计日志、故障排查、数据对账）
    - ❌ **复杂重试策略**（不同重试次数执行不同逻辑）
    - ❌ **跨多个聚合根的复杂操作**（Saga 模式等分布式事务）
    - ✅ **其他情况优先使用业务唯一键**（简单、高效、符合 DDD 原则）

2. **异常处理**: 捕获所有异常，避免消息丢失
    - 记录详细错误日志
    - 根据业务场景决定是否重新抛出异常触发重试
3. **事务管理**: 使用 `@Transactional` 保证数据一致性
    - 确保业务操作和事件处理在同一事务中
4. **事件路由**: 监听器应根据 `eventType` 进行路由，而非硬编码假设单一事件类型
5. **职责分离**:
    - 基础设施层：只负责接收消息和技术适配
    - 应用层：负责消息转换和业务编排
    - 使用 `EventConverter` 等工具类封装转换逻辑

### 8.3 配置管理规范

1. **通用配置**: 放在 `erp-common` 模块
2. **业务配置**: 放在各服务的配置类中
3. **开关配置**: 使用 `@ConditionalOnProperty` 控制功能启用

---

## 11. 常见问题 (FAQ)

### Q1: 为什么不直接在业务方法中发送 MQ 消息？

**A**: 业务操作和 MQ 发送不在同一事务中，如果业务成功但 MQ 发送失败，会导致数据不一致。Outbox Pattern
通过将事件保存到本地消息表（与业务操作在同一事务），然后异步发送，保证最终一致性。

### Q2: 为什么定时任务要放在 common 模块而不是各服务中？

**A**:

- **优点**: 代码复用，避免每个服务都写一遍
- **缺点**: 所有服务都会加载该类
- **解决**: 使用 `@ConditionalOnProperty` 按需启用，只有配置了 `erp.mq.outbox.enabled=true` 的服务才会启动定时任务

### Q3: 如何保证消息的顺序性？

**A**:

- RabbitMQ 不保证全局顺序性
- 如果需要顺序性，可以使用同一个 routingKey，并确保消费者单线程处理
- 或者在消费者端根据业务逻辑进行排序

### Q4: 如果定时任务挂了怎么办？

**A**:

- 事件会一直保存在 `domain_event_outbox` 表中（status = 0）
- 定时任务恢复后会继续处理
- 可以配置多个服务实例，提高可用性

### Q5: 如何处理永久失败的事件？

**A**:

- 超过最大重试次数（10次）的事件会标记为 `status = 3`
- 需要人工介入排查原因
- 可以通过管理后台重新触发发送，或者手动修复数据后删除记录

### Q6: 如何调整重试次数？

**A**: 修改监听器中的判断条件：

```java
// 当前配置: 最多重试3次
if (retryCount >= 3) {
    channel.basicNack(deliveryTag, false, false);
}

// 调整为5次
if (retryCount >= 5) {
    channel.basicNack(deliveryTag, false, false);
}
```

注意：所有监听器需要保持一致的重试策略。

### Q7: 死信队列消息会丢失吗？

**A**: **不会**。死信队列和普通队列一样具有持久化特性：

- 队列声明时设置了 `durable=true`
- 消息发送时默认持久化
- 即使RabbitMQ重启，消息也不会丢失

### Q8: 如何预防死信队列积压？

**A**:

1. **监控告警**: 设置死信队列消息数告警阈值
2. **定期巡检**: 每周检查死信队列积压情况
3. **根因分析**: 对高频失败事件进行根因分析并修复
4. **幂等性保障**: 确保消费者实现幂等性，避免无效重试
5. **降级策略**: 对于非核心业务，可考虑降级处理而非无限重试

---

## 12. 参考资料

- [RabbitMQ 官方文档](https://www.rabbitmq.com/documentation.html)
- [Outbox Pattern 模式详解](https://microservices.io/patterns/data/transactional-outbox.html)
- [Spring AMQP 文档](https://docs.spring.io/spring-amqp/reference/)
- [RabbitMQ 死信队列最佳实践](https://www.rabbitmq.com/dlx.html)

---

**文档版本**: v2.0  
**最后更新**: 2026-04-15  
**维护团队**: ERP 开发团队  
**更新说明**: 新增死信队列机制章节，完善消息可靠性保障体系
