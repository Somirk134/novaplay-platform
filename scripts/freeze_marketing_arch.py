# -*- coding: utf-8 -*-
"""Phase 16.1: Freeze Marketing Domain Architecture into docs/002 and docs/003. Docs only."""
from pathlib import Path

ROOT = Path(r"E:\code\NovaPlay")
DOC002 = ROOT / "docs" / "002-系统设计.md"
DOC003 = ROOT / "docs" / "003-数据库设计说明书.md"

CHAPTER_24 = r'''
# 二十四、Marketing Domain 架构设计

> **Phase 16.1 架构修订**：Marketing Domain 为独立限界上下文，模块 `novaplay-module-marketing`。本章为 Marketing Domain 唯一权威设计（Marketing Domain Architecture **v1.0**），编码前须本文件与 [[003-数据库设计说明书]] 同步 Freeze。**禁止**跨域 Repository；**禁止** InMemory Repository 替代正式 MyBatis 持久化；Redis 前缀统一 **`mkt:*`**（废弃历史草案 `coupon:stock:` / `checkin:` 无前缀写法）。

## 24.1 架构定位与上下文映射

```mermaid
flowchart TB
    subgraph MktContext["Marketing Context（营销限界上下文）"]
        COUPON[Coupon + CouponTemplate + CouponIssue]
        MEM[Membership]
        GROWTH[GrowthLevel]
        TASK[Task + TaskRecord]
        CHECKIN[CheckIn]
        INVITE[InviteRecord]
        POINT[PointAccount V2]
        STAT[MarketingStatistics ReadModel]
        OUTBOX[mkt_outbox_event]
    end

    BFF[BFF / 用户端] -->|MarketingQueryApi / REST| MktContext
    ADMIN[管理后台] -->|REST Admin| MktContext
    ORDER[Order Context] -->|OrderApi 核销 + order.completed MQ| MktContext
    PAY[Payment Context] -->|payment.success MQ| MktContext
    USER[User Context] -->|user.registered MQ| MktContext
    WALLET[Wallet Context] -->|wallet.balance.changed MQ| MktContext
    OPS[Operation Context] -->|operation.campaign.changed MQ| MktContext
    MktContext -->|MarketingApi / QueryApi / StatisticsApi| OTHER[Order / Message / BFF]
    MktContext -->|领域事件| MQ[novaplay.marketing.exchange]
```

| 设计决策 | 说明 |
|----------|------|
| 职责边界 | **仅**负责优惠券/会员/成长/任务/签到/邀请/积分（V2）/营销统计；**不承担**订单履约、支付记账、钱包余额、运营 Campaign 编排、搜索推荐 |
| 物理模块 | `novaplay-module-marketing-api` + `novaplay-module-marketing-biz` |
| 数据所有权 | 仅维护 `mkt_*` 表；跨域实体仅存逻辑 ID，经 Published API 校验 |
| 跨域约束 | **禁止**注入 Order/Payment/Wallet/Operation/Search Repository；仅 API + MQ + Redis |
| PRD 对齐 | 覆盖 001 §4.5 营销与增长（优惠券/会员/成长/任务/签到/邀请/积分 V2.0） |
| 积分 V2 | `PointAccount` 表与 API **纳入架构 Freeze**；Phase 16.2 Coding **标注 V2 可选实现**，默认实现 Coupon/Membership/Task/CheckIn/Invite |

### 24.1.1 为何属于 Marketing Context

| 能力 | 归属原因 |
|------|----------|
| CouponTemplate / CouponIssue / 用户券 | PRD 4.5.1；核销协作订单域，规则与库存归营销 |
| Membership | PRD 4.5.2；会员等级权益与订阅周期 |
| GrowthLevel | PRD 4.5.3 成长体系；成长值规则与等级定义 |
| Task / TaskRecord | PRD 4.5.4 任务系统 |
| CheckIn | PRD 4.5.5 签到 |
| InviteRecord | PRD 4.5.6 邀请裂变 |
| PointAccount | PRD 4.5.7 积分（V2.0） |
| MarketingStatistics | 营销读模型；明细归档统计域 |

### 24.1.2 为何不属于 Operation / Order / Wallet

| 能力 | 不归属域 | 原因 |
|------|----------|------|
| Campaign 编排 | Operation | Campaign 生命周期与运营配置在 `ops_campaign`；发券经 `MarketingApi.issueCoupon` |
| 订单金额计算 | Order | 订单仅调用 `MarketingApi.lockCoupon/redeemCoupon` |
| 余额/积分抵扣记账 | Wallet / Payment | 钱包余额归属 Wallet；积分抵扣 V2 经 Payment 编排 + Marketing 扣减积分 |
| 搜索/推荐 | Search | 营销不参与 ES 索引 |

## 24.2 聚合设计

### 24.2.1 聚合总览

| 聚合 | 聚合根 | Entity | ValueObject | Repository | Factory | Specification | DomainService | 纳入 Phase 16.2 |
|------|--------|--------|-------------|------------|---------|---------------|---------------|-----------------|
| **Coupon** | CouponTemplate | CouponIssue、CouponUser | CouponType、DiscountRule、Threshold、ValidityWindow、CouponStatus | CouponTemplateRepository、CouponIssueRepository、CouponUserRepository | CouponFactory | CouponApplicableSpec、CouponStockSpec | CouponDomainService | MVP |
| **Membership** | Membership | — | MembershipLevel、PrivilegePack、PeriodType、MembershipStatus | MembershipRepository | MembershipFactory | MembershipActiveSpec | MembershipDomainService | MVP |
| **GrowthLevel** | GrowthLevel | — | GrowthRule、LevelThreshold、GrowthEventType | GrowthLevelRepository | GrowthLevelFactory | GrowthUpgradeSpec | GrowthLevelDomainService | MVP |
| **Task** | Task | TaskRecord | TaskType、TaskTarget、RewardSpec、TaskStatus | TaskRepository、TaskRecordRepository | TaskFactory | TaskCompletableSpec | TaskDomainService | MVP |
| **CheckIn** | CheckIn | — | CheckInReward、ContinuousDays、CheckInDate | CheckInRepository | CheckInFactory | CheckInOncePerDaySpec | CheckInDomainService | MVP |
| **InviteRecord** | InviteRecord | — | InviteChannel、InviteReward、InviteStatus | InviteRecordRepository | InviteFactory | InviteQuotaSpec | InviteDomainService | MVP |
| **PointAccount** | PointAccount | PointRecord | PointBalance、PointChangeType | PointAccountRepository、PointRecordRepository | PointAccountFactory | PointSufficientSpec | PointDomainService | **V2** |
| **MarketingStatistics** | —（读模型） | — | StatDimension、MetricKey | StatisticsRepository | — | — | StatisticsProjectionService | MVP |

> **CouponUser**：用户持券实例，持久化 `mkt_coupon_user`；**禁止**在 Repository 内修改券状态，仅聚合根/领域服务驱动状态迁移。

### 24.2.2 Coupon（CouponTemplate + CouponIssue + CouponUser）

**职责**：模板定义、批次发放、用户领取/持有/锁定/核销/过期。

**状态机（CouponUser）**：

```text
AVAILABLE → LOCKED → USED
AVAILABLE → EXPIRED
AVAILABLE → CANCELLED
LOCKED → AVAILABLE（解锁）
LOCKED → USED（核销确认）
```

**不变量**：
- `template_code` / `issue_code` 全局唯一
- 领取总量 ≤ `total_count`；库存扣减原子（DB + Redis `mkt:coupon:stock:{issueId}`）
- 核销仅 `LOCKED` 且 `lock_order_id` 匹配；核销幂等键 `redeem_idempotent_key`
- 适用规则：`game_ids` / `companion_ids` / `min_amount` 由 `CouponApplicableSpec` 校验（订单域传入上下文）

**事务边界**：Template+Issue 创建同事务；领取 Issue+User 同事务+Outbox；核销 User+RewardRecord 同事务。

### 24.2.3 Membership

**职责**：会员订阅、续费、到期、权益快照。

**状态机**：`PENDING → ACTIVE → EXPIRED`；`ACTIVE → CANCELLED`

**不变量**：同一 `user_id` 同时仅一条 `ACTIVE`；`level_code` 必须存在于字典 `membership.level`

### 24.2.4 GrowthLevel

**职责**：成长等级定义、升级阈值、事件触发成长值（消费 MQ 增量）。

**不变量**：`level_code` 唯一；`min_growth_value` 单调递增

### 24.2.5 Task + TaskRecord

**状态机（TaskRecord）**：`IN_PROGRESS → COMPLETED → REWARDED`；`IN_PROGRESS → EXPIRED`

**不变量**：`(user_id, task_id)` 唯一；进度不超过 `target_value`

### 24.2.6 CheckIn

**不变量**：`(user_id, checkin_date)` 唯一；连续天数基于昨日记录 +1

### 24.2.7 InviteRecord

**不变量**：邀请人每日/总次数受 `InviteQuotaSpec`；被邀请人仅绑定一次

### 24.2.8 PointAccount（V2）

**不变量**：`available_points` ≥ 0；流水不可变；扣减需 `PointSufficientSpec`

## 24.3 Redis 缓存设计

| Key 模式 | 类型 | TTL | 用途 | 失效 |
|----------|------|-----|------|------|
| `mkt:coupon:template:{templateId}` | Hash | 15min | 模板详情 Cache Aside | 模板变更 |
| `mkt:coupon:issue:{issueId}` | Hash | 15min | 批次详情 | 批次变更 |
| `mkt:coupon:stock:{issueId}` | String | 至活动结束 | **库存扣减**（DECR + DB 对齐） | 批次下线 |
| `mkt:coupon:user:{userId}` | String(JSON) | 10min | 用户可用券列表 | 领取/核销/过期 |
| `mkt:membership:{userId}` | Hash | 30min | 当前会员快照 | 订阅变更 |
| `mkt:membership:level:{levelCode}` | Hash | 1h | 等级权益配置 | 等级变更 |
| `mkt:growth:level:{levelCode}` | Hash | 1h | 成长等级 | 规则变更 |
| `mkt:growth:user:{userId}` | Hash | 15min | 用户成长值读模型 | 成长事件 |
| `mkt:task:{taskId}` | Hash | 15min | 任务定义 | 任务变更 |
| `mkt:task:record:{userId}` | String(JSON) | 10min | 用户任务列表 | 进度变更 |
| `mkt:checkin:{userId}:{date}` | String | 当日有效 | 当日签到标记 | 次日凌晨 |
| `mkt:checkin:streak:{userId}` | String | 7d | 连续签到天数 | 签到变更 |
| `mkt:invite:quota:{userId}` | Hash | 24h | 邀请配额计数 | 邀请成功 |
| `mkt:point:account:{userId}` | Hash | 15min | 积分余额（V2） | 积分变动 |
| `mkt:statistics:{dimension}:{key}` | Hash | 10min | 营销统计读模型 | 事件驱动失效 |
| `mkt:mq:idempotent:{eventId}` | String | 24h | MQ 消费幂等 SETNX | — |
| `mkt:lock:coupon:{userCouponId}` | Redisson Lock | 持有释放 | 核销/锁定分布式锁 | — |

**库存策略**：先 Redis DECR（≥0）→ DB 乐观锁扣减 `remaining_count`；失败回滚 Redis。**禁止**仅用 Redis 作为唯一库存源。

## 24.4 MQ 设计

| 项 | 值 |
|----|-----|
| 出站 Exchange | `novaplay.marketing.exchange`（Topic） |
| 入站 Queue | `novaplay.marketing.inbound.queue` |
| DLQ | `novaplay.marketing.dlq` |
| DLX | `novaplay.marketing.dlx` |

### 24.4.1 Producer（RoutingKey Freeze）

| 事件 | RoutingKey | payload 核心字段 | 消费方 |
|------|------------|------------------|--------|
| CouponTemplateChanged | `marketing.coupon.template.changed` | eventId, templateId, status, timestamp | BFF |
| CouponIssued | `marketing.coupon.issued` | eventId, issueId, templateId, timestamp | BFF、消息域 |
| CouponClaimed | `marketing.coupon.claimed` | eventId, userCouponId, userId, issueId, timestamp | 消息域 |
| CouponRedeemed | `marketing.coupon.redeemed` | eventId, userCouponId, userId, orderId, discountAmount, timestamp | 订单域、统计域 |
| MembershipChanged | `marketing.membership.changed` | eventId, userId, levelCode, status, timestamp | BFF、消息域 |
| GrowthLevelChanged | `marketing.growth.level.changed` | eventId, levelCode, timestamp | BFF |
| UserGrowthChanged | `marketing.growth.user.changed` | eventId, userId, growthValue, levelCode, timestamp | 用户域（可选）、消息域 |
| TaskCompleted | `marketing.task.completed` | eventId, userId, taskId, timestamp | 消息域 |
| TaskRewarded | `marketing.task.rewarded` | eventId, userId, taskId, rewardType, timestamp | 消息域 |
| CheckInCompleted | `marketing.checkin.completed` | eventId, userId, continuousDays, timestamp | 消息域 |
| InviteSucceeded | `marketing.invite.succeeded` | eventId, inviterId, inviteeId, timestamp | 消息域 |
| PointChanged | `marketing.point.changed` | eventId, userId, delta, balance, timestamp | 支付域（V2） |
| MarketingStatisticsChanged | `marketing.statistics.changed` | eventId, dimension, key, timestamp | 统计域 |

### 24.4.2 Consumer（入站）

| 业务事件 | RoutingKey | 营销域处理 | 幂等键 |
|----------|------------|------------|--------|
| OrderCompleted | `order.completed` | 任务进度、成长值、邀请首单奖励 | eventId |
| PaymentSucceeded | `payment.success` | 会员购买确认、积分抵扣回写（V2） | eventId |
| UserRegistered | `user.registered` | 新人礼包、邀请绑定、新手任务初始化 | eventId |
| WalletBalanceChanged | `wallet.balance.changed` | 充值类任务/成长（若规则启用） | eventId |
| CampaignChanged | `operation.campaign.changed` | 联动发券批次上线/下线（经 MarketingApi 编排） | eventId |

### 24.4.3 可靠性

| 策略项 | 方案 |
|--------|------|
| Outbox | 本地事务 + `mkt_outbox_event` → `MarketingOutboxRelay` |
| 幂等 | `eventId` + Redis `mkt:mq:idempotent:{eventId}` |
| Retry | 最多 3 次，退避 1s/5s/30s |
| DLQ | `novaplay.marketing.dlq`，保留 7 天 |

## 24.5 Published Language

### 24.5.1 MarketingApi（写）

| 方法 | 入参 | 出参 | 说明 |
|------|------|------|------|
| createCouponTemplate | CreateCouponTemplateRequest | Long templateId | 创建模板 |
| createCouponIssue | CreateCouponIssueRequest | Long issueId | 创建发放批次 |
| claimCoupon | ClaimCouponRequest | ClaimCouponResponse | 用户领券 |
| lockCoupon | LockCouponRequest | void | 下单锁定 |
| unlockCoupon | UnlockCouponRequest | void | 取消订单解锁 |
| redeemCoupon | RedeemCouponRequest | RedeemCouponResponse | 核销确认 |
| grantMembership | GrantMembershipRequest | Long membershipId | 开通/续费会员 |
| cancelMembership | CancelMembershipRequest | void | 取消自动续费 |
| recordCheckIn | CheckInRequest | CheckInResponse | 签到 |
| recordInvite | RecordInviteRequest | Long inviteId | 记录邀请 |
| acceptInvite | AcceptInviteRequest | void | 被邀请人接受 |
| progressTask | ProgressTaskRequest | TaskProgressDTO | 任务进度（内部/MQ） |
| completeTask | CompleteTaskRequest | void | 完成任务并发奖 |
| grantReward | GrantRewardRequest | Long rewardId | 统一奖励发放 |
| adjustGrowth | AdjustGrowthRequest | void | 调整成长值 |
| deductPoints | DeductPointsRequest | void | 扣减积分（V2） |
| creditPoints | CreditPointsRequest | void | 增加积分（V2） |

### 24.5.2 MarketingQueryApi（读）

| 方法 | 入参 | 出参 |
|------|------|------|
| listUserCoupons | ListUserCouponsQuery | List\<UserCouponDTO\> |
| getCouponTemplate | GetCouponTemplateQuery | CouponTemplateDTO |
| getCouponIssue | GetCouponIssueQuery | CouponIssueDTO |
| previewCouponDiscount | PreviewCouponDiscountQuery | DiscountPreviewDTO |
| getUserMembership | GetUserMembershipQuery | MembershipDTO |
| listMembershipLevels | — | List\<MembershipLevelDTO\> |
| listGrowthLevels | — | List\<GrowthLevelDTO\> |
| getUserGrowth | GetUserGrowthQuery | UserGrowthDTO |
| listTasks | ListTasksQuery | List\<TaskDTO\> |
| listUserTaskRecords | ListUserTaskRecordsQuery | List\<TaskRecordDTO\> |
| getCheckInStatus | GetCheckInStatusQuery | CheckInStatusDTO |
| listInviteRecords | ListInviteRecordsQuery | Page\<InviteRecordDTO\> |
| getPointAccount | GetPointAccountQuery | PointAccountDTO（V2） |
| listPointRecords | ListPointRecordsQuery | Page\<PointRecordDTO\>（V2） |

### 24.5.3 MarketingStatisticsApi

| 方法 | 入参 | 出参 |
|------|------|------|
| getCouponStatistics | GetCouponStatisticsQuery | CouponStatisticsDTO |
| getMembershipStatistics | GetMembershipStatisticsQuery | MembershipStatisticsDTO |
| getTaskStatistics | GetTaskStatisticsQuery | TaskStatisticsDTO |
| getMarketingOverview | GetMarketingOverviewQuery | MarketingOverviewDTO |

### 24.5.4 MarketingEventTopics

| 常量 | RoutingKey |
|------|------------|
| COUPON_TEMPLATE_CHANGED | `marketing.coupon.template.changed` |
| COUPON_ISSUED | `marketing.coupon.issued` |
| COUPON_CLAIMED | `marketing.coupon.claimed` |
| COUPON_REDEEMED | `marketing.coupon.redeemed` |
| MEMBERSHIP_CHANGED | `marketing.membership.changed` |
| GROWTH_LEVEL_CHANGED | `marketing.growth.level.changed` |
| USER_GROWTH_CHANGED | `marketing.growth.user.changed` |
| TASK_COMPLETED | `marketing.task.completed` |
| TASK_REWARDED | `marketing.task.rewarded` |
| CHECKIN_COMPLETED | `marketing.checkin.completed` |
| INVITE_SUCCEEDED | `marketing.invite.succeeded` |
| POINT_CHANGED | `marketing.point.changed` |
| STATISTICS_CHANGED | `marketing.statistics.changed` |

### 24.5.5 错误码（Freeze）

| 码 | 常量 | 说明 |
|----|------|------|
| 101001 | MKT_COUPON_NOT_FOUND | 优惠券不存在 |
| 101002 | MKT_COUPON_EXPIRED | 优惠券已过期 |
| 101003 | MKT_COUPON_NOT_APPLICABLE | 不满足使用条件 |
| 101004 | MKT_COUPON_STOCK_INSUFFICIENT | 库存不足 |
| 101005 | MKT_COUPON_ALREADY_CLAIMED | 已领取 |
| 101006 | MKT_COUPON_LOCK_FAILED | 锁定失败 |
| 101007 | MKT_COUPON_STATUS_INVALID | 状态不允许操作 |
| 101008 | MKT_MEMBERSHIP_NOT_FOUND | 会员记录不存在 |
| 101009 | MKT_MEMBERSHIP_ALREADY_ACTIVE | 已有有效会员 |
| 101010 | MKT_TASK_NOT_FOUND | 任务不存在 |
| 101011 | MKT_TASK_ALREADY_REWARDED | 奖励已发放 |
| 101012 | MKT_CHECKIN_ALREADY_DONE | 今日已签到 |
| 101013 | MKT_INVITE_QUOTA_EXCEEDED | 邀请次数超限 |
| 101014 | MKT_POINT_INSUFFICIENT | 积分不足（V2） |
| 101015 | MKT_DUPLICATE_IDEMPOTENT | 幂等重复 |

## 24.6 REST API（OpenAPI 3.0）

**Base Path**：`/api/v1`（用户端）、`/api/v1/admin`（管理端）

**分页**：`page` 从 1，`size` 默认 20，最大 50。  
**排序**：`sort=field,asc|desc`。  
**过滤**：Query 参数；统一响应 `{ code, message, data, traceId }`。

### 24.6.1 用户端

| Method | Path | 说明 |
|--------|------|------|
| GET | `/api/v1/coupon` | 我的优惠券列表 |
| GET | `/api/v1/coupon/{id}` | 券详情 |
| POST | `/api/v1/coupon/claim` | 领取优惠券 |
| POST | `/api/v1/coupon/preview` | 预估抵扣 |
| GET | `/api/v1/membership` | 当前会员 |
| GET | `/api/v1/membership/levels` | 等级列表 |
| POST | `/api/v1/membership/subscribe` | 订阅会员 |
| GET | `/api/v1/task` | 任务列表 |
| GET | `/api/v1/task/record` | 我的任务进度 |
| POST | `/api/v1/checkin` | 签到 |
| GET | `/api/v1/checkin/status` | 签到状态 |
| POST | `/api/v1/invite` | 发起邀请 |
| GET | `/api/v1/invite/record` | 邀请记录 |
| GET | `/api/v1/point` | 积分账户（V2） |
| GET | `/api/v1/point/record` | 积分流水（V2） |

### 24.6.2 管理端

| Method | Path | 说明 |
|--------|------|------|
| GET/POST/PUT | `/api/v1/admin/coupon/template` | 模板 CRUD |
| POST | `/api/v1/admin/coupon/issue` | 创建发放批次 |
| GET | `/api/v1/admin/coupon/issue` | 批次列表 |
| GET/POST/PUT | `/api/v1/admin/membership/level` | 会员等级配置 |
| GET | `/api/v1/admin/membership` | 用户会员查询 |
| GET/POST/PUT | `/api/v1/admin/task` | 任务配置 |
| GET | `/api/v1/admin/checkin/record` | 签到记录查询 |
| GET | `/api/v1/admin/invite/record` | 邀请记录查询 |
| GET | `/api/v1/admin/statistics/overview` | 营销概览 |
| GET | `/api/v1/admin/statistics/coupon` | 券统计 |

**OpenAPI 契约路径（Freeze 后维护）**：`docs/openapi/marketing-v1.yaml`

## 24.7 应用层与基础设施约束

| 层 | 约束 |
|----|------|
| Controller | 仅参数校验与 DTO↔Command/Query |
| ApplicationService | 编排、事务、缓存失效、Outbox |
| Domain | 充血模型；状态变更只在聚合根/领域服务 |
| Repository | MyBatis；**禁止** InMemory / Fake |
| Standalone | `StandaloneMarketingPersistenceConfiguration`：No-op Repository/Cache/MQ；**禁止** InMemory 冒充生产 |

## 24.8 Standalone 配置

| Bean | Profile | 行为 |
|------|---------|------|
| `StandaloneMarketingApiImpl` | `standalone` | 合成 claim / 空 query / no-op redeem |
| `StandaloneMarketingQueryApiImpl` | `standalone` | 空列表/默认值 |
| `StandaloneMarketingPersistenceConfiguration` | `standalone` | No-op `*Repository`、No-op `MarketingCacheGateway`、No-op `MarketingMqGateway` |

## 24.9 ADR

### ADR-MKT-001：Marketing 与 Operation Campaign 边界

| 项 | 决议 |
|----|------|
| 问题 | Campaign 发券与优惠券规则归属 |
| 决议 | **Campaign**（`ops_campaign`）负责活动编排与展示；**CouponTemplate/CouponIssue** 负责券规则与库存；Operation 消费 `operation.campaign.changed` 后调用 `MarketingApi.createCouponIssue` |
| 禁止 | Operation 直写 `mkt_*`；Marketing 直写 `ops_*` |

### ADR-MKT-002：Marketing 与 Wallet 边界

| 项 | 决议 |
|----|------|
| 问题 | 充值返利、余额支付与营销奖励边界 |
| 决议 | 钱包余额 **仅** Wallet 域维护；Marketing 消费 `wallet.balance.changed` 更新任务/成长，**不**改余额 |
| 积分 V2 | 积分在 `mkt_point_account`；支付抵扣经 `MarketingApi.deductPoints` + Payment 编排 |

### ADR-MKT-003：Marketing 与 Order 优惠券边界

| 项 | 决议 |
|----|------|
| 问题 | 下单核销流程 |
| 决议 | Order 调用 `lockCoupon` → 支付成功 → `redeemCoupon`；取消订单 `unlockCoupon`；Marketing **不**改订单状态 |
| 幂等 | `orderId` + `userCouponId` 作为核销幂等键 |

### ADR-MKT-004：Marketing 与 User 成长体系边界

| 项 | 决议 |
|----|------|
| 问题 | 用户成长值展示归属 |
| 决议 | 成长规则与等级在 Marketing；User 域 **仅**通过 `MarketingQueryApi.getUserGrowth` 只读展示；写操作经 MQ 事件 |

## 24.10 Design Gap Review

| GAP ID | Phase 16 缺失项 | v1.0 修订 | 状态 |
|--------|----------------|-----------|------|
| GAP-MKT-01 | 无 Marketing Domain 详细设计章 | §二十四 | ✅ Closed |
| GAP-MKT-02 | mkt_* 无字段级 Schema | 003 v1.0.7 §5.9 | ✅ Closed |
| GAP-MKT-03 | Published Language 缺失 | §24.5 | ✅ Closed |
| GAP-MKT-04 | REST API 未定义 | §24.6 + marketing-v1.yaml | ✅ Closed |
| GAP-MKT-05 | 领域事件未 Freeze | §24.4.1 | ✅ Closed |
| GAP-MKT-06 | MQ 入站/出站未对齐 | §24.4 + 003 §10.1 | ✅ Closed |
| GAP-MKT-07 | Redis Key 未统一 | §24.3 统一 `mkt:*` | ✅ Closed |
| GAP-MKT-08 | 聚合设计未闭合 | §24.2 | ✅ Closed |
| GAP-MKT-09 | 无 Design Review 章 | 003 第二十章 | ✅ Closed |
| GAP-MKT-10 | 无 Outbox 表 | `mkt_outbox_event` | ✅ Closed |
| GAP-MKT-11 | 无 Standalone 约束 | §24.8 | ✅ Closed |
| GAP-MKT-12 | 无 OpenAPI 文件 | `docs/openapi/marketing-v1.yaml` | ✅ Closed |

### 24.10.1 设计合规性

| 维度 | 说明 |
|------|------|
| PRD 对齐 | 覆盖 001 §4.5；积分 V2 标注可选编码范围 |
| DDD | 聚合边界清晰；跨域仅 API + MQ |
| 不影响 Freeze Domain | 不修改 Search/Governance/Social/Operation 等已 Freeze Schema |
| 可编码性 | 表/事件/API/Redis/REST 已闭合，满足 Phase 16.2 Coding 前置 |

## 24.11 Freeze 结论

```
Marketing Domain Architecture v1.0
Architecture Review PASS
Marketing Domain 已正式 Freeze
允许进入：Marketing Domain Coding（Phase 16.2）
```

---

*本章为 Phase 16.1 Architecture Review 产出，**禁止**在 Review Freeze 前编写 Marketing Domain Java/SQL/Mapper/Repository/Controller/Test 代码；**禁止**直接进入 Phase 16.2 Coding。*

'''

SECTION_59_003 = r'''## 5.9 营销域（Marketing Domain）

> **Phase 16.1 架构修订**：本章为 Marketing Domain MySQL 唯一权威设计，与 [[002-系统设计 v1.0.6]] §二十四 对齐。统一基础字段见 §1.4（各表不再重复列出）。Redis 前缀统一 **`mkt:*`**。**禁止** InMemory Repository。

### 5.9.0 与其它 Domain 关系

| 关联域 | 关系类型 | 逻辑关联 | 业务说明 |
|--------|----------|----------|----------|
| User | 逻辑引用 / MQ | user_id | 经 UserApi 校验；消费 `user.registered` |
| Order | API + MQ | order_id, lock_order_id | `lockCoupon/redeemCoupon`；消费 `order.completed` |
| Payment | MQ | payment_id | 消费 `payment.success` |
| Wallet | MQ | — | 消费 `wallet.balance.changed`；**不改**余额 |
| Operation | MQ + API | campaign_id | 消费 `operation.campaign.changed`；发券经 MarketingApi |
| Message | MQ | — | 出站营销通知事件 |

### 5.9.1 mkt_coupon_template（优惠券模板表）

| 属性 | 内容 |
|------|------|
| 表说明 | CouponTemplate 聚合根 |
| DDD 聚合归属 | Coupon |
| Redis | `mkt:coupon:template:{id}` |
| MQ | CouponTemplateChanged |

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| template_code | VARCHAR(64) | N | — | 模板编码，全局唯一 |
| template_name | VARCHAR(128) | N | — | 名称 |
| coupon_type | VARCHAR(32) | N | — | coupon.type：FULL_REDUCTION/DISCOUNT/FREE |
| discount_value | BIGINT | N | 0 | 减免额（分）或折扣万分比 |
| threshold_amount | BIGINT | N | 0 | 门槛金额（分） |
| max_discount_amount | BIGINT | Y | NULL | 折扣券封顶（分） |
| valid_type | VARCHAR(32) | N | FIXED_DAYS | FIXED_DAYS / FIXED_RANGE |
| valid_days | INT | Y | NULL | 领取后有效天数 |
| valid_start_at | DATETIME(3) | Y | NULL | 固定有效期起 |
| valid_end_at | DATETIME(3) | Y | NULL | 固定有效期止 |
| scope_type | VARCHAR(32) | N | ALL | ALL/GAME/COMPANION/SERVICE |
| scope_ids | JSON | Y | NULL | 适用范围 ID 列表 |
| status | VARCHAR(32) | N | DRAFT | DRAFT/ENABLED/DISABLED |
| description | VARCHAR(512) | Y | NULL | 说明 |
| ext_json | JSON | Y | NULL | 扩展 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_ctpl_code | UNIQUE | template_code, deleted | 编码唯一 |
| idx_mkt_ctpl_status | INDEX | status, deleted | 列表 |

### 5.9.2 mkt_coupon（优惠券发放批次表 / CouponIssue）

| 属性 | 内容 |
|------|------|
| 表说明 | CouponIssue 实体 |
| DDD 聚合归属 | Coupon |
| Redis | `mkt:coupon:issue:{id}`、`mkt:coupon:stock:{id}` |

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| issue_code | VARCHAR(64) | N | — | 批次编码 |
| template_id | BIGINT | N | — | 模板 ID |
| campaign_id | BIGINT | Y | NULL | 关联 Operation Campaign（逻辑） |
| total_count | INT | N | 0 | 发放总量 |
| claimed_count | INT | N | 0 | 已领取 |
| remaining_count | INT | N | 0 | 剩余库存 |
| per_user_limit | INT | N | 1 | 每人限领 |
| issue_start_at | DATETIME(3) | N | — | 领取开始 |
| issue_end_at | DATETIME(3) | N | — | 领取结束 |
| status | VARCHAR(32) | N | DRAFT | DRAFT/ONLINE/OFFLINE |
| channel | VARCHAR(32) | Y | NULL | 领取渠道 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_coupon_issue_code | UNIQUE | issue_code, deleted | |
| idx_mkt_coupon_tpl_status | INDEX | template_id, status, deleted | |
| idx_mkt_coupon_campaign | INDEX | campaign_id, deleted | |

### 5.9.3 mkt_coupon_user（用户优惠券表）

| 属性 | 内容 |
|------|------|
| 表说明 | 用户持券实例 |
| DDD 聚合归属 | Coupon |
| 冷热数据 | 热：AVAILABLE/LOCKED；冷：USED/EXPIRED 可归档 |

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| user_id | BIGINT | N | — | 用户 ID |
| template_id | BIGINT | N | — | 模板 ID |
| issue_id | BIGINT | N | — | 批次 ID |
| coupon_code | VARCHAR(64) | N | — | 券码 |
| status | VARCHAR(32) | N | AVAILABLE | AVAILABLE/LOCKED/USED/EXPIRED/CANCELLED |
| claimed_at | DATETIME(3) | N | — | 领取时间 |
| expire_at | DATETIME(3) | N | — | 过期时间 |
| locked_at | DATETIME(3) | Y | NULL | 锁定时间 |
| lock_order_id | BIGINT | Y | NULL | 锁定订单 |
| used_at | DATETIME(3) | Y | NULL | 使用时间 |
| used_order_id | BIGINT | Y | NULL | 使用订单 |
| discount_amount | BIGINT | Y | NULL | 实际抵扣（分） |
| redeem_idempotent_key | VARCHAR(128) | Y | NULL | 核销幂等键 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_cu_code | UNIQUE | coupon_code, deleted | |
| uk_mkt_cu_redeem_idem | UNIQUE | redeem_idempotent_key | 核销幂等 |
| idx_mkt_cu_user_status | INDEX | user_id, status, expire_at, deleted | 我的券 |
| idx_mkt_cu_issue | INDEX | issue_id, deleted | |

### 5.9.4 mkt_membership（用户会员表）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| user_id | BIGINT | N | — | 用户 ID |
| level_code | VARCHAR(32) | N | — | membership.level |
| status | VARCHAR(32) | N | PENDING | PENDING/ACTIVE/EXPIRED/CANCELLED |
| start_at | DATETIME(3) | N | — | 生效时间 |
| end_at | DATETIME(3) | N | — | 到期时间 |
| auto_renew | TINYINT(1) | N | 0 | 自动续费 |
| privileges_snapshot | JSON | Y | NULL | 权益快照 |
| source_order_no | VARCHAR(64) | Y | NULL | 购买单号 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| idx_mkt_mem_user_status | INDEX | user_id, status, end_at, deleted | |
| uk_mkt_mem_user_active | UNIQUE | user_id, status, deleted | status=ACTIVE 唯一（应用层约束） |

### 5.9.5 mkt_growth_level（成长等级表）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| level_code | VARCHAR(32) | N | — | 等级编码 |
| level_name | VARCHAR(64) | N | — | 名称 |
| min_growth_value | INT | N | 0 | 最低成长值 |
| max_growth_value | INT | Y | NULL | 上限（可空=无上限） |
| owner_type | VARCHAR(32) | N | USER | USER/COMPANION |
| privileges_json | JSON | Y | NULL | 权益 |
| sort_order | INT | N | 0 | 排序 |
| status | VARCHAR(32) | N | ENABLED | ENABLED/DISABLED |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_growth_level_code | UNIQUE | level_code, owner_type, deleted | |

### 5.9.6 mkt_task（任务定义表）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| task_code | VARCHAR(64) | N | — | 任务编码 |
| task_name | VARCHAR(128) | N | — | 名称 |
| task_type | VARCHAR(32) | N | — | task.type |
| target_value | INT | N | 1 | 目标值 |
| reward_type | VARCHAR(32) | N | — | COUPON/POINT/GROWTH/MEMBERSHIP |
| reward_value | VARCHAR(256) | N | — | 奖励参数 JSON |
| start_at | DATETIME(3) | Y | NULL | 开始 |
| end_at | DATETIME(3) | Y | NULL | 结束 |
| status | VARCHAR(32) | N | DRAFT | DRAFT/ONLINE/OFFLINE |
| daily_limit | INT | Y | NULL | 日完成上限 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_task_code | UNIQUE | task_code, deleted | |
| idx_mkt_task_type_status | INDEX | task_type, status, deleted | |

### 5.9.7 mkt_task_record（用户任务记录表）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| user_id | BIGINT | N | — | 用户 |
| task_id | BIGINT | N | — | 任务 |
| progress | INT | N | 0 | 当前进度 |
| status | VARCHAR(32) | N | IN_PROGRESS | IN_PROGRESS/COMPLETED/REWARDED/EXPIRED |
| completed_at | DATETIME(3) | Y | NULL | 完成时间 |
| rewarded_at | DATETIME(3) | Y | NULL | 领奖时间 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_tr_user_task | UNIQUE | user_id, task_id, deleted | |
| idx_mkt_tr_user_status | INDEX | user_id, status, deleted | |

### 5.9.8 mkt_checkin_record（签到记录表）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| user_id | BIGINT | N | — | 用户 |
| checkin_date | DATE | N | — | 签到日（用户时区归一） |
| continuous_days | INT | N | 1 | 连续天数 |
| reward_type | VARCHAR(32) | Y | NULL | 奖励类型 |
| reward_value | VARCHAR(256) | Y | NULL | 奖励参数 |
| rewarded | TINYINT(1) | N | 0 | 是否已发奖 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_checkin_user_date | UNIQUE | user_id, checkin_date, deleted | |

### 5.9.9 mkt_invite_record（邀请记录表）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| inviter_id | BIGINT | N | — | 邀请人 |
| invitee_id | BIGINT | Y | NULL | 被邀请人（注册后绑定） |
| invite_code | VARCHAR(64) | N | — | 邀请码 |
| channel | VARCHAR(32) | Y | NULL | 渠道 |
| status | VARCHAR(32) | N | PENDING | PENDING/SUCCESS/EXPIRED |
| invited_at | DATETIME(3) | N | — | 发起时间 |
| accepted_at | DATETIME(3) | Y | NULL | 接受时间 |
| reward_status | VARCHAR(32) | N | PENDING | 奖励状态 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_invite_code | UNIQUE | invite_code, deleted | |
| uk_mkt_invitee | UNIQUE | invitee_id, deleted | 被邀请人唯一 |
| idx_mkt_inviter | INDEX | inviter_id, status, deleted | |

### 5.9.10 mkt_point_account（积分账户表 · V2）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| user_id | BIGINT | N | — | 用户 |
| available_points | BIGINT | N | 0 | 可用积分 |
| frozen_points | BIGINT | N | 0 | 冻结积分 |
| total_earned | BIGINT | N | 0 | 累计获得 |
| total_spent | BIGINT | N | 0 | 累计消耗 |
| status | VARCHAR(32) | N | NORMAL | NORMAL/FROZEN |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_point_user | UNIQUE | user_id, deleted | |

### 5.9.11 mkt_point_record（积分流水表 · V2）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| account_id | BIGINT | N | — | 账户 ID |
| user_id | BIGINT | N | — | 用户 |
| change_type | VARCHAR(32) | N | — | EARN/SPEND/FREEZE/UNFREEZE/EXPIRE |
| points | BIGINT | N | — | 变动值（正/负） |
| balance_after | BIGINT | N | — | 变动后余额 |
| biz_type | VARCHAR(32) | Y | NULL | 业务类型 |
| biz_id | VARCHAR(64) | Y | NULL | 业务 ID |
| expire_at | DATETIME(3) | Y | NULL | 过期时间 |
| idempotent_key | VARCHAR(128) | Y | NULL | 幂等键 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_point_idem | UNIQUE | idempotent_key | |
| idx_mkt_point_user_time | INDEX | user_id, created_at DESC | |

### 5.9.12 mkt_reward_record（统一奖励发放记录表）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| user_id | BIGINT | N | — | 用户 |
| reward_type | VARCHAR(32) | N | — | COUPON/POINT/GROWTH/MEMBERSHIP/TASK |
| reward_source | VARCHAR(32) | N | — | TASK/CHECKIN/INVITE/ORDER/CAMPAIGN |
| source_id | VARCHAR(64) | Y | NULL | 来源 ID |
| reward_payload | JSON | Y | NULL | 奖励内容 |
| status | VARCHAR(32) | N | PENDING | PENDING/SUCCESS/FAILED |
| idempotent_key | VARCHAR(128) | N | — | 幂等键 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_reward_idem | UNIQUE | idempotent_key | |
| idx_mkt_reward_user | INDEX | user_id, reward_type, created_at DESC | |

### 5.9.13 mkt_statistics（营销统计读模型表）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| stat_dimension | VARCHAR(32) | N | — | COUPON/MEMBERSHIP/TASK/CHECKIN/INVITE |
| stat_key | VARCHAR(128) | N | — | 维度键 |
| metric_code | VARCHAR(64) | N | — | 指标编码 |
| metric_value | BIGINT | N | 0 | 指标值 |
| stat_date | DATE | Y | NULL | 统计日 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_stat_dim_key_metric_date | UNIQUE | stat_dimension, stat_key, metric_code, stat_date, deleted | |

### 5.9.14 mkt_outbox_event（营销域 Outbox 表）

| 字段名 | 类型 | 空 | 默认 | 说明 |
|--------|------|----|------|------|
| event_id | VARCHAR(64) | N | — | 事件 ID |
| aggregate_type | VARCHAR(64) | N | — | 聚合类型 |
| aggregate_id | VARCHAR(64) | N | — | 聚合 ID |
| event_type | VARCHAR(128) | N | — | 事件类型 |
| routing_key | VARCHAR(128) | N | — | RoutingKey |
| payload | JSON | N | — | 载荷 |
| status | VARCHAR(32) | N | PENDING | PENDING/SENT/FAILED/DEAD |
| retry_count | INT | N | 0 | 重试次数 |
| next_retry_at | DATETIME(3) | Y | NULL | 下次重试 |

| 索引名 | 类型 | 字段 | 说明 |
|--------|------|------|------|
| uk_mkt_outbox_event_id | UNIQUE | event_id | |
| idx_mkt_outbox_status_retry | INDEX | status, next_retry_at | |

---

'''

CHAPTER_20_003 = r'''
# 二十、Marketing Domain Design Review（Phase 16.1）

> 与 [[002-系统设计 v1.0.6]] §二十四、Marketing Domain Architecture v1.0 对齐。

## 20.1 新增/修订表

| 表名 | 类型 | 说明 |
|------|------|------|
| mkt_coupon_template | 字段级完整设计 | CouponTemplate 聚合根 |
| mkt_coupon | 字段级完整设计 | CouponIssue 批次 |
| mkt_coupon_user | 字段级完整设计 | 用户持券 |
| mkt_membership | 字段级完整设计 | 用户会员 |
| mkt_growth_level | 字段级完整设计 | 成长等级 |
| mkt_task | 字段级完整设计 | 任务定义 |
| mkt_task_record | 字段级完整设计 | 任务进度 |
| mkt_checkin_record | 字段级完整设计 | 签到 |
| mkt_invite_record | 字段级完整设计 | 邀请 |
| mkt_point_account | 字段级完整设计（V2） | 积分账户 |
| mkt_point_record | 字段级完整设计（V2） | 积分流水 |
| mkt_reward_record | 新增 | 统一奖励发放 |
| mkt_statistics | 新增 | 营销统计读模型 |
| mkt_outbox_event | 新增 | Transactional Outbox |

## 20.2 Design Gap 关闭确认

| GAP | 状态 |
|-----|------|
| GAP-MKT-01 详细设计章 | ✅ 002 §二十四 |
| GAP-MKT-02 字段级 Schema | ✅ §5.9 |
| GAP-MKT-03 Published Language | ✅ 002 §24.5 |
| GAP-MKT-04 REST API | ✅ §24.6 + marketing-v1.yaml |
| GAP-MKT-05 领域事件 | ✅ §24.4.1 |
| GAP-MKT-06 MQ 对齐 | ✅ §24.4 + §10.1 |
| GAP-MKT-07 Redis `mkt:*` | ✅ §9.1 + §24.3 |
| GAP-MKT-08 聚合设计 | ✅ §24.2 |
| GAP-MKT-09 Design Review 章 | ✅ 本章 |
| GAP-MKT-10 Outbox | ✅ mkt_outbox_event |
| GAP-MKT-11 Standalone | ✅ §24.8 |
| GAP-MKT-12 OpenAPI | ✅ marketing-v1.yaml |

## 20.3 明确禁止项

| 禁止项 | 说明 |
|--------|------|
| InMemory Repository | 正式持久化必须 MyBatis |
| 跨域 Repository | 仅 Published API + MQ |
| 修改外域 Freeze Schema | 本阶段仅 Marketing |
| 直写 ops_* / order_* | Campaign/订单边界见 ADR-MKT-001/003 |

## 20.4 Freeze 结论

```
003 Marketing Domain Schema Freeze PASS
允许进入：Marketing Domain Coding（Phase 16.2）
```

---
'''


def patch_002():
    text = DOC002.read_text(encoding="utf-8")
    text = text.replace(
        "| 版本 | v1.0.5 |",
        "| 版本 | v1.0.6 |",
    )
    text = text.replace(
        "| v1.0.5 | 2026-08-01 | 首席架构师 | Phase 14.1：Governance Report SubDomain 正式 Freeze（§二十三）；ReportApi/事件/REST/ADR；关闭 GAP-GOV-RPT-01～08；Architecture v1.0.2 |\n\n---",
        "| v1.0.5 | 2026-08-01 | 首席架构师 | Phase 14.1：Governance Report SubDomain 正式 Freeze（§二十三）；ReportApi/事件/REST/ADR；关闭 GAP-GOV-RPT-01～08；Architecture v1.0.2 |\n"
        "| v1.0.6 | 2026-08-01 | 首席架构师 | Phase 16.1：Marketing Domain 架构评审，补全聚合/Redis/MQ/Published Language/REST/Outbox/ADR，关闭 GAP-MKT-01～12；Architecture v1.0 |\n\n---",
    )
    if "- [二十三、Governance Context — Report 子域架构设计](#二十三governance-context--report-子域架构设计)" in text:
        text = text.replace(
            "- [二十三、Governance Context — Report 子域架构设计](#二十三governance-context--report-子域架构设计)\n\n---",
            "- [二十三、Governance Context — Report 子域架构设计](#二十三governance-context--report-子域架构设计)\n"
            "- [二十四、Marketing Domain 架构设计](#二十四marketing-domain-架构设计)\n\n---",
        )
    old_229 = """### 2.2.9 营销域（marketing）

| 维度 | 说明 |
|------|------|
| **职责** | 优惠券、会员、成长体系、任务系统、签到、邀请裂变、分享奖励、积分（V2.0）、新人礼包 |
| **核心聚合** | Coupon（优惠券）、Membership（会员）、GrowthLevel（成长等级）、Task（任务）、CheckIn（签到）、InviteRecord（邀请记录）、PointAccount（积分账户） |
| **边界** | 活动页面展示归属运营域；订单核销优惠券通过订单域协作；勋章展示可关联用户域/陪玩师 |
| **对外能力** | 优惠券领取/核销、会员权益、任务奖励 |
| **依赖** | 用户域、订单域、消息域 |
| **被依赖** | 订单域（优惠抵扣）、支付域（积分抵扣 V2.0） |
| **可拆微服务** | 是，拆分为 `novaplay-marketing-service` |"""
    new_229 = """### 2.2.9 营销域（marketing）

| 维度 | 说明 |
|------|------|
| **限界上下文** | **Marketing Context**（独立 Bounded Context，模块 `novaplay-module-marketing`） |
| **职责** | 优惠券（Template/Issue/User）、会员、成长等级、任务、签到、邀请裂变、积分（V2.0）、营销统计；统一奖励发放 |
| **核心聚合** | **Coupon**（CouponTemplate + CouponIssue + CouponUser）、**Membership**、**GrowthLevel**、**Task**（+ TaskRecord）、**CheckIn**、**InviteRecord**、**PointAccount**（V2）、**MarketingStatistics**（读模型） |
| **边界** | **不负责** Order/Payment/Wallet/Operation Campaign/Search；活动展示归属 Operation；核销经 OrderApi + MarketingApi |
| **对外能力** | MarketingApi / MarketingQueryApi / MarketingStatisticsApi；领域事件（`marketing.*`） |
| **依赖** | 用户域、订单域、支付域、钱包域、运营域、消息域；跨域仅 Published Language + MQ + Redis |
| **被依赖** | 订单域（优惠抵扣）、支付域（积分抵扣 V2.0）、BFF |
| **跨域约束** | **禁止**注入 Order/Payment/Wallet/Operation/Search Repository；**禁止** InMemory Repository |
| **可拆微服务** | 是，拆分为 `novaplay-marketing-service` |
| **权威设计** | [[002 §二十四]]；库表 [[003 §5.9]] |"""
    text = text.replace(old_229, new_229)
    text = text.replace(
        "| 营销域 | `coupon:stock:` | 优惠券库存 | String | 活动结束 |\n| 营销域 | `checkin:` | 签到状态 | String | 当日有效 |",
        "| 营销域 | `mkt:coupon:stock:{issueId}` | 优惠券批次库存 | String | 至批次结束 |\n"
        "| 营销域 | `mkt:coupon:user:{userId}` | 用户可用券列表 | String(JSON) | 10 分钟 |\n"
        "| 营销域 | `mkt:membership:{userId}` | 会员快照 | Hash | 30 分钟 |\n"
        "| 营销域 | `mkt:task:record:{userId}` | 用户任务进度 | String(JSON) | 10 分钟 |\n"
        "| 营销域 | `mkt:checkin:{userId}:{date}` | 当日签到标记 | String | 当日有效 |\n"
        "| 营销域 | `mkt:mq:idempotent:{eventId}` | MQ 消费幂等 | String | 24 小时 |",
    )
    anchor = "*本文档严格基于 [[001-需求分析（PRD） v1.0.0]] 编写；Phase 14.1 将动态广场相关能力以架构决议纳入 Social Domain v1.0，并将 Governance Report SubDomain（Architecture v1.0.2）正式 Freeze；未静默改写 PRD。所有后续数据库设计、接口设计、代码开发均以本文档及上游 PRD 为技术设计依据。*"
    if anchor in text and "# 二十四、Marketing Domain" not in text:
        text = text.replace(anchor, CHAPTER_24 + "\n" + anchor)
        text = text.replace(
            anchor,
            "*本文档严格基于 [[001-需求分析（PRD） v1.0.0]] 编写；Phase 16.1 将 Marketing Domain（Architecture v1.0）正式 Freeze；未静默改写 PRD。所有后续数据库设计、接口设计、代码开发均以本文档及上游 PRD 为技术设计依据。*",
        )
    DOC002.write_text(text, encoding="utf-8")
    print("Patched 002")


def patch_003():
    text = DOC003.read_text(encoding="utf-8")
    text = text.replace("| 版本 | v1.0.6 |", "| 版本 | v1.0.7 |")
    text = text.replace(
        "| 依赖文档 | [[001-需求分析（PRD） v1.0.0]]、[[002-系统设计 v1.0.5]] |",
        "| 依赖文档 | [[001-需求分析（PRD） v1.0.0]]、[[002-系统设计 v1.0.6]] |",
    )
    text = text.replace(
        "| v1.0.6 | 2026-08-01 | 首席数据库架构师 | Phase 14.1：Governance Report 字段级 Freeze：gov_report/evidence 完整设计；新增 reason/result/closed_at；gov_outbox_event；字典 gov.target_type/report.status/report.result；关闭 GAP-GOV-RPT-01～08 |\n\n---",
        "| v1.0.6 | 2026-08-01 | 首席数据库架构师 | Phase 14.1：Governance Report 字段级 Freeze：gov_report/evidence 完整设计；新增 reason/result/closed_at；gov_outbox_event；字典 gov.target_type/report.status/report.result；关闭 GAP-GOV-RPT-01～08 |\n"
        "| v1.0.7 | 2026-08-01 | 首席数据库架构师 | Phase 16.1：Marketing Domain 完整表设计，补全 mkt_* 字段/索引/字典/Redis/MQ/Outbox，关闭 GAP-MKT-01～12 |\n\n---",
    )
    if "- [十九、Governance Report Design Review（Phase 14.1）](#十九governance-report-design-reviewphase-141)" in text:
        text = text.replace(
            "- [十九、Governance Report Design Review（Phase 14.1）](#十九governance-report-design-reviewphase-141)\n\n---",
            "- [十九、Governance Report Design Review（Phase 14.1）](#十九governance-report-design-reviewphase-141)\n"
            "- [二十、Marketing Domain Design Review（Phase 16.1）](#二十marketing-domain-design-reviewphase-161)\n\n---",
        )
    old_329 = """### 3.2.9 营销域（mkt_）

| 表名 | 存在意义 | 独立库 |
|------|----------|--------|
| mkt_coupon_template | 优惠券模板 | 是 |
| mkt_coupon_user | 用户优惠券 | 是 |
| mkt_membership_level | 会员等级定义 | 是 |
| mkt_user_membership | 用户会员 | 是 |
| mkt_membership_order | 会员购买订单 | 是 |
| mkt_growth_rule | 成长值规则 | 是 |
| mkt_task | 任务定义 | 是 |
| mkt_task_user | 用户任务进度 | 是 |
| mkt_checkin_config | 签到配置 | 是 |
| mkt_checkin_record | 签到记录 | 是 |
| mkt_invite_rule | 邀请奖励规则 | 是 |
| mkt_share_record | 分享记录 | 是 |
| mkt_point_account | 积分账户（V2.0） | 是 |
| mkt_point_transaction | 积分流水（V2.0） | 是 |
| mkt_newcomer_gift | 新人礼包 | 是 |
| mkt_medal_config | 勋章配置 | 是 |"""
    new_329 = """### 3.2.9 营销域（mkt_）

| 表名 | 存在意义 | 独立库 |
|------|----------|--------|
| mkt_coupon_template | 优惠券模板 | 是 |
| mkt_coupon | 优惠券发放批次（CouponIssue） | 是 |
| mkt_coupon_user | 用户优惠券 | 是 |
| mkt_membership | 用户会员 | 是 |
| mkt_growth_level | 成长等级 | 是 |
| mkt_task | 任务定义 | 是 |
| mkt_task_record | 用户任务进度 | 是 |
| mkt_checkin_record | 签到记录 | 是 |
| mkt_invite_record | 邀请记录 | 是 |
| mkt_point_account | 积分账户（V2.0） | 是 |
| mkt_point_record | 积分流水（V2.0） | 是 |
| mkt_reward_record | 统一奖励发放 | 是 |
| mkt_statistics | 营销统计读模型 | 是 |
| mkt_outbox_event | Transactional Outbox | 是 |"""
    text = text.replace(old_329, new_329)
    text = text.replace("| 营销域 | mkt_ | 16 | 是 | P2 |", "| 营销域 | mkt_ | 14 | 是 | P2 |")
    dict_add = """
| coupon.status | AVAILABLE | 可用 |
| coupon.status | LOCKED | 已锁定 |
| coupon.status | USED | 已使用 |
| coupon.status | EXPIRED | 已过期 |
| coupon.status | CANCELLED | 已作废 |
| coupon.issue.status | DRAFT | 草稿 |
| coupon.issue.status | ONLINE | 领取中 |
| coupon.issue.status | OFFLINE | 已下线 |
| membership.status | PENDING | 待生效 |
| membership.status | ACTIVE | 生效中 |
| membership.status | EXPIRED | 已过期 |
| membership.status | CANCELLED | 已取消 |
| task.record.status | IN_PROGRESS | 进行中 |
| task.record.status | COMPLETED | 已完成 |
| task.record.status | REWARDED | 已领奖 |
| task.record.status | EXPIRED | 已过期 |
| invite.status | PENDING | 待接受 |
| invite.status | SUCCESS | 已成功 |
| invite.status | EXPIRED | 已过期 |
| point.change_type | EARN | 获得 |
| point.change_type | SPEND | 消耗 |
| point.change_type | FREEZE | 冻结 |
| point.change_type | UNFREEZE | 解冻 |
| point.change_type | EXPIRE | 过期 |
| mkt.outbox_status | PENDING | 待发送 |
| mkt.outbox_status | SENT | 已发送 |
| mkt.outbox_status | FAILED | 失败 |
| mkt.outbox_status | DEAD | 死信 |"""
    text = text.replace(
        "| task.type | COMPANION | 陪玩师任务 |\n\n## 4.13 后台角色字典",
        "| task.type | COMPANION | 陪玩师任务 |" + dict_add + "\n\n## 4.13 后台角色字典",
    )
    start = "## 5.9 营销域（核心表）"
    end = "## 5.10 社交域（Social Domain）"
    si = text.find(start)
    ei = text.find(end)
    if si >= 0 and ei > si:
        text = text[:si] + SECTION_59_003 + "\n" + text[ei:]
    anchor = "003 Governance Report Schema Freeze PASS\n允许进入：Governance Report Coding\n```\n\n---"
    if anchor in text and "# 二十、Marketing Domain Design Review" not in text:
        text = text.replace(anchor, anchor.replace("---", CHAPTER_20_003))
    text = text.replace(
        "| 营销域 | mkt_coupon_template, mkt_coupon_user, mkt_membership_level, mkt_user_membership, mkt_membership_order, mkt_growth_rule, mkt_task, mkt_task_user, mkt_checkin_config, mkt_checkin_record, mkt_invite_rule, mkt_share_record, mkt_newcomer_gift, mkt_medal_config |",
        "| 营销域 | mkt_coupon_template, mkt_coupon, mkt_coupon_user, mkt_membership, mkt_growth_level, mkt_task, mkt_task_record, mkt_checkin_record, mkt_invite_record, mkt_point_account, mkt_point_record, mkt_reward_record, mkt_statistics, mkt_outbox_event |",
    )
    text = text.replace(
        "| 营销域 | mkt_point_account, mkt_point_transaction |",
        "| 营销域 | （已合并至 §5.9 统一设计） |",
    )
    DOC003.write_text(text, encoding="utf-8")
    print("Patched 003")


if __name__ == "__main__":
    patch_002()
    patch_003()
    print("Done.")
