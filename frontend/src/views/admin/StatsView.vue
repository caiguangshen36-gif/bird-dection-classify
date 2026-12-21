<template>
  <section class="page">
    <PageHeader title="全局统计" description="统计所有用户的识别情况。" />
    <StatisticsPanel :load="loadStats" />
  </section>
</template>

<script setup>
import PageHeader from '../../components/PageHeader.vue'
import StatisticsPanel from '../../components/StatisticsPanel.vue'
import { getGlobalStats } from '../../api/stats'

function loadStats(granularity) {
  return getGlobalStats(granularity)
}
</script>
