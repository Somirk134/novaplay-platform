<template>
  <div class="workspace">
    <div class="page-heading">
      <div><span class="title-cn">工作台</span><span class="title-en">Dashboard</span></div>
      <div class="heading-actions">
        <button class="btn">页面刷新</button>
        <button class="btn primary">自定义看板</button>
      </div>
    </div>
    <div class="metric-grid">
      <div class="metric-card">
        <div class="metric-icon blue"></div>
        <div>
          <div class="metric-label">今日订单数 <small>orderCount</small></div>
          <div class="metric-value">待接入</div>
          <div class="trend">工作台统计接口尚未在后端暴露</div>
        </div>
      </div>
      <div class="metric-card">
        <div class="metric-icon green"></div>
        <div>
          <div class="metric-label">今日支付金额 <small>payAmount</small></div>
          <div class="metric-value">待接入</div>
          <div class="trend">第二阶段再接真实聚合接口</div>
        </div>
      </div>
      <div class="metric-card">
        <div class="metric-icon orange"></div>
        <div>
          <div class="metric-label">待审核陪玩 <small>coachReview</small></div>
          <div class="metric-value">待接入</div>
          <div class="trend">下一阶段接陪玩审核</div>
        </div>
      </div>
    </div>
    <section class="card">
      <div class="card-title"><span>开发节奏</span></div>
      <div class="card-body">
        <div class="timeline-list">
          <div class="timeline-item">第一阶段：管理端工程底座 + 订单真实接口闭环。</div>
          <div class="timeline-item">第二阶段：陪玩审核 + 钱包提现审核。</div>
          <div class="timeline-item">第三阶段：游戏内容、评价举报、营销和运营配置。</div>
        </div>
      </div>
    </section>
  </div>
</template>
