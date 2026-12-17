<template>
  <section class="page">
    <PageHeader
      title="图鉴"
      description="按中文名、英文名或学名查找鸟种。模型类别和这里的资料使用同一个类别编号。"
    />
    <div class="stack">
      <PendingNote text="鸟种接口还没有开发，搜索和列表先留在这里，不显示假数据。" />
      <div class="panel">
        <form class="filters" @submit.prevent>
          <input type="search" placeholder="鸟种名称" disabled />
          <button class="btn" type="button" disabled>搜索</button>
        </form>
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>中文名</th>
                <th>英文名</th>
                <th>学名</th>
                <th>类别编号</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td colspan="4" class="empty">等待鸟种列表接口。</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import PageHeader from '../components/PageHeader.vue'
import PendingNote from '../components/PendingNote.vue'
</script>
