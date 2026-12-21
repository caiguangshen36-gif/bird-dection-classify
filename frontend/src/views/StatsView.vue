<template>
  <section class="page">
    <PageHeader title="统计" description="统计当前账号的识别次数、鸟种分布和识别趋势。" />
    <StatisticsPanel :load="loadStats" />
  </section>
</template>

<script setup>
import PageHeader from '../components/PageHeader.vue'
import StatisticsPanel from '../components/StatisticsPanel.vue'
import { getMyStats } from '../api/stats'

function loadStats(granularity) {
  return getMyStats(granularity)
}
</script>
