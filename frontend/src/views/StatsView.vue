<template>
  <section class="page">
    <PageHeader
      title="统计"
      description="统计当前账号的识别次数、鸟种分布和每天的识别数量。"
    />
    <div class="stack">
      <PendingNote text="统计接口还没有开发。数字和图表位置已经留好，接入后直接替换。" />
      <div class="stat-row">
        <article class="panel">
          <span>识别次数</span>
          <strong>—</strong>
        </article>
        <article class="panel">
          <span>成功 / 失败</span>
          <strong>—</strong>
        </article>
        <article class="panel">
          <span>平均耗时</span>
          <strong>—</strong>
        </article>
      </div>
      <div class="panel">
        <h2>鸟种次数</h2>
        <div class="chart-placeholder">柱状图。一张图里多只同种鸟的计数规则，以后端接口说明为准。</div>
      </div>
      <div class="panel">
        <h2>识别趋势</h2>
        <div class="chart-placeholder">折线图，按日或按月。</div>
      </div>
    </div>
  </section>
</template>

<script setup>
import PageHeader from '../components/PageHeader.vue'
import PendingNote from '../components/PendingNote.vue'
</script>
