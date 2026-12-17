<template>
  <section class="page">
    <PageHeader title="全部记录" description="管理员查看所有用户的识别记录，并按用户、鸟种、时间和状态筛选。" />
    <div class="stack">
      <PendingNote text="管理端记录接口还没有开发。筛选栏先按预定条件摆好。" />
      <div class="panel">
        <form class="filters" @submit.prevent>
          <input type="search" placeholder="用户名" disabled />
          <input type="search" placeholder="鸟种" disabled />
          <select disabled>
            <option>全部状态</option>
          </select>
          <button class="btn" type="button" disabled>筛选</button>
        </form>
        <table>
          <thead>
            <tr>
              <th>用户</th>
              <th>文件</th>
              <th>状态</th>
              <th>鸟种</th>
              <th>时间</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td colspan="5" class="empty">等待全部记录接口。</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </section>
</template>

<script setup>
import PageHeader from '../../components/PageHeader.vue'
import PendingNote from '../../components/PendingNote.vue'
</script>
