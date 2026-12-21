// API 功能测试 v2：每个用例独立，单个失败不中断整体
const BASE = 'http://localhost:8080'
const PHOTOS = 'D:/test_data/公园拍摄素材集/1215-128G/photos'
const TD = 'D:/test_data/code/web-platform/test/qa-tools/testdata'

import fs from 'node:fs'
import path from 'node:path'

const results = []
let passCount = 0
let failCount = 0

function record(name, status, detail) {
  results.push({ name, status, detail })
  if (status === 'PASS') passCount++
  else failCount++
}

async function CASE(name, fn) {
  try {
    const detail = await fn()
    record(name, 'PASS', detail ?? '')
  } catch (e) {
    record(name, 'FAIL', String(e).slice(0, 400))
  }
}

async function api(method, p, { token, body, headers } = {}) {
  const res = await fetch(BASE + p, {
    method,
    headers: { ...(token ? { Authorization: `Bearer ${token}` } : {}), ...(headers || {}) },
    body,
  })
  const text = await res.text()
  let json = null
  try { json = JSON.parse(text) } catch { /* 非 JSON */ }
  return { status: res.status, json, text, headers: res.headers }
}

function ok(cond, msg) { if (!cond) throw new Error(msg) }

async function uploadImage(token, filePath, contentType, filename) {
  const buf = fs.readFileSync(filePath)
  const form = new FormData()
  form.append('file', new Blob([buf], { type: contentType }), filename)
  return api('POST', '/api/recognitions', { token, body: form })
}

function pickPhotos(n) {
  return fs.readdirSync(PHOTOS).filter((f) => /\.(jpe?g|png)$/i.test(f)).sort().slice(0, n).map((f) => path.join(PHOTOS, f))
}

const state = { adminToken: '', adminUser: null, userToken: '', userId: null, qaUser: '', createdRecords: [], speciesId: null, testSpeciesId: null }

async function run() {
  await CASE('健康检查 /api/health', async () => {
    const r = await api('GET', '/api/health')
    ok(r.status === 200 && r.json?.success === true && r.json?.data?.status === 'UP', `实际 ${r.status}`)
    return `data=${JSON.stringify(r.json?.data)}`
  })

  // ---------- 认证 ----------
  await CASE('admin 登录', async () => {
    const r = await api('POST', '/api/auth/login', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'admin', password: 'admin12345' }) })
    ok(r.status === 200 && r.json?.success && r.json?.data?.token, `实际 ${r.status} ${r.json?.message}`)
    state.adminToken = r.json.data.token
    state.adminUser = r.json.data.user
    return `role=${state.adminUser.role}`
  })
  await CASE('错误密码登录', async () => {
    const r = await api('POST', '/api/auth/login', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'admin', password: 'wrong-password-123' }) })
    ok(r.status === 400 && /用户名或密码错误/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('不存在用户登录（防枚举）', async () => {
    const r = await api('POST', '/api/auth/login', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'no_such_user_xyz', password: 'whatever123' }) })
    ok(r.status === 400 && /用户名或密码错误/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return r.json?.message
  })
  await CASE('空用户名登录', async () => {
    const r = await api('POST', '/api/auth/login', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: '', password: 'x' }) })
    ok(r.status === 400 && /用户名不能为空/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return r.json?.message
  })
  await CASE('登录失败限流（5次后 429）', async () => {
    let last = null
    for (let i = 0; i < 6; i++) {
      last = await api('POST', '/api/auth/login', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'limiter_probe_user', password: 'bad' }) })
    }
    ok(last.status === 429 && /登录失败次数过多/.test(last.json?.message || ''), `第6次实际 ${last.status} ${last.json?.message}`)
    return `${last.status} ${last.json?.message}`
  })

  state.qaUser = `qatester_${Date.now() % 1000000}`
  await CASE('注册新用户', async () => {
    const r = await api('POST', '/api/auth/register', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: state.qaUser, password: 'test12345', nickname: 'QA测试员' }) })
    ok(r.status === 200 && r.json?.data?.token, `实际 ${r.status} ${JSON.stringify(r.json)}`)
    state.userToken = r.json.data.token
    state.userId = r.json.data.user.id
    return `${state.qaUser} role=${r.json.data.user.role}`
  })
  await CASE('重复用户名注册', async () => {
    const r = await api('POST', '/api/auth/register', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: state.qaUser, password: 'test12345' }) })
    ok(r.status === 400 && /用户名已存在/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return r.json?.message
  })
  await CASE('非法字符用户名注册', async () => {
    const r = await api('POST', '/api/auth/register', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'bad name!', password: 'test12345' }) })
    ok(r.status === 400 && /字母、数字和下划线/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return r.json?.message
  })
  await CASE('密码过短注册', async () => {
    const r = await api('POST', '/api/auth/register', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'shortpwuser', password: '123' }) })
    ok(r.status === 400 && /8 至 64/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return r.json?.message
  })
  await CASE('超长昵称注册', async () => {
    const r = await api('POST', '/api/auth/register', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'longnickuser', password: 'test12345', nickname: 'x'.repeat(51) }) })
    ok(r.status === 400 && /昵称/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return r.json?.message
  })
  await CASE('当前用户 /auth/me', async () => {
    const r = await api('GET', '/api/auth/me', { token: state.adminToken })
    ok(r.status === 200 && r.json?.data?.username === 'admin', `实际 ${r.status}`)
    return r.json?.data?.username
  })
  await CASE('无 token /auth/me → 401', async () => {
    const r = await api('GET', '/api/auth/me')
    ok(r.status === 401, `实际 ${r.status}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('伪造 token → 401', async () => {
    const r = await api('GET', '/api/auth/me', { token: 'not-a-valid-token' })
    ok(r.status === 401, `实际 ${r.status}`)
    return `${r.status}`
  })
  await CASE('篡改签名 token → 401', async () => {
    const r = await api('GET', '/api/auth/me', { token: state.adminToken.slice(0, -4) + 'AAAA' })
    ok(r.status === 401, `实际 ${r.status}`)
    return `${r.status}`
  })

  // ---------- 识别上传 ----------
  const photos = pickPhotos(3)
  let pi = 0
  for (const photo of photos) {
    pi++
    await CASE(`上传识别 ${path.basename(photo)}`, async () => {
      const t0 = Date.now()
      const r = await uploadImage(state.adminToken, photo, 'image/jpeg', path.basename(photo))
      const ms = Date.now() - t0
      ok(r.status === 200 && r.json?.success, `实际 ${r.status} ${r.json?.message}`)
      const d = r.json.data
      ok(d.status === 'SUCCESS', `状态 ${d.status} ${d.errorMessage || ''}`)
      if (d.detections.length > 0) {
        const det = d.detections[0]
        ok(Number.isFinite(Number(det.confidence)) && Number(det.confidence) >= 0 && Number(det.confidence) <= 1, '置信度越界')
        ok(Number(det.x1) >= 0 && Number(det.y1) >= 0 && Number(det.x2) > Number(det.x1) && Number(det.y2) > Number(det.y1), `框坐标异常 ${JSON.stringify(det)}`)
      }
      state.createdRecords.push({ id: d.id, name: path.basename(photo), detections: d.detections, species: d.detections.map((x) => x.speciesName) })
      return `id=${d.id} 目标=${d.detections.length} 鸟种=${[...new Set(d.species)]} 接口耗时=${ms}ms 推理=${d.inferenceTimeMs}ms`
    })
  }
  await CASE('上传无鸟图片', async () => {
    const r = await uploadImage(state.adminToken, path.join(TD, 'nobird.jpg'), 'image/jpeg', 'nobird.jpg')
    ok(r.status === 200 && r.json?.data?.status === 'SUCCESS', `实际 ${r.status} ${r.json?.message}`)
    state.createdRecords.push({ id: r.json.data.id, name: 'nobird.jpg', detections: [] })
    return `id=${r.json.data.id} detections=${r.json.data.detections.length}`
  })
  await CASE('PNG 上传识别', async () => {
    const r = await uploadImage(state.adminToken, path.join(TD, 'test.png'), 'image/png', 'test.png')
    ok(r.status === 200 && r.json?.data?.status === 'SUCCESS', `实际 ${r.status} ${JSON.stringify(r.json)}`)
    state.createdRecords.push({ id: r.json.data.id, name: 'test.png', detections: r.json.data.detections })
    return `id=${r.json.data.id}`
  })
  await CASE('超过 10MB 上传 → 413', async () => {
    const r = await uploadImage(state.adminToken, path.join(TD, 'big.jpg'), 'image/jpeg', 'big.jpg')
    ok(r.status === 413, `实际 ${r.status}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('文本伪造 JPG → 400', async () => {
    const r = await uploadImage(state.adminToken, path.join(TD, 'fake.jpg'), 'image/jpeg', 'fake.jpg')
    ok(r.status === 400 && /有效图片|JPG/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('GIF 改后缀 .jpg → 400', async () => {
    const r = await uploadImage(state.adminToken, path.join(TD, 'gif_disguised.jpg'), 'image/jpeg', 'gif_disguised.jpg')
    ok(r.status === 400, `实际 ${r.status} ${r.json?.message}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('WebP 改后缀 .png → 400', async () => {
    const r = await uploadImage(state.adminToken, path.join(TD, 'webp_disguised.png'), 'image/png', 'webp_disguised.png')
    ok(r.status === 400, `实际 ${r.status} ${r.json?.message}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('0 字节文件 → 400', async () => {
    const r = await uploadImage(state.adminToken, path.join(TD, 'empty.jpg'), 'image/jpeg', 'empty.jpg')
    ok(r.status === 400, `实际 ${r.status}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('缺少 file 字段（应为 4xx，实际待观察）', async () => {
    const r = await api('POST', '/api/recognitions', { token: state.adminToken })
    ok(r.status >= 400 && r.status < 500, `客户端错误返回了 ${r.status}（应为 400 级）`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('未登录上传 → 401', async () => {
    const r = await api('POST', '/api/recognitions', { token: 'bad' })
    ok(r.status === 401, `实际 ${r.status}`)
    return `${r.status}`
  })

  // ---------- 记录查询 ----------
  await CASE('记录列表', async () => {
    const r = await api('GET', '/api/recognitions?page=0&size=10', { token: state.adminToken })
    ok(r.status === 200 && Array.isArray(r.json?.data?.content), `实际 ${r.status}`)
    return `total=${r.json.data.totalElements} pages=${r.json.data.totalPages}`
  })
  await CASE('记录列表 page=-1 → 400', async () => {
    const r = await api('GET', '/api/recognitions?page=-1', { token: state.adminToken })
    ok(r.status === 400, `实际 ${r.status}`)
    return r.json?.message
  })
  await CASE('记录列表 size=0 → 400', async () => {
    const r = await api('GET', '/api/recognitions?size=0', { token: state.adminToken })
    ok(r.status === 400, `实际 ${r.status}`)
    return r.json?.message
  })
  await CASE('记录列表 size=51 → 400', async () => {
    const r = await api('GET', '/api/recognitions?size=51', { token: state.adminToken })
    ok(r.status === 400, `实际 ${r.status}`)
    return r.json?.message
  })
  await CASE('记录详情', async () => {
    const first = state.createdRecords[0]
    const r = await api('GET', `/api/recognitions/${first.id}`, { token: state.adminToken })
    ok(r.status === 200 && r.json?.data?.id === first.id, `实际 ${r.status}`)
    return `detections=${r.json.data.detections.length}`
  })
  await CASE('记录原图下载', async () => {
    const first = state.createdRecords[0]
    const r = await api('GET', `/api/recognitions/${first.id}/image`, { token: state.adminToken })
    ok(r.status === 200 && /^image\/(jpeg|png)/.test(r.headers.get('content-type') || ''), `实际 ${r.status} ${r.headers.get('content-type')}`)
    return `${r.headers.get('content-type')} disposition=${r.headers.get('content-disposition') || '-'}`
  })
  await CASE('不存在记录详情 → 400', async () => {
    const r = await api('GET', '/api/recognitions/999999999', { token: state.adminToken })
    ok(r.status === 400 && /不存在/.test(r.json?.message || ''), `实际 ${r.status}`)
    return r.json?.message
  })
  await CASE('非数字 id → 400', async () => {
    const r = await api('GET', '/api/recognitions/abc', { token: state.adminToken })
    ok(r.status === 400, `实际 ${r.status}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('普通用户访问他人记录（越权）', async () => {
    const r = await api('GET', `/api/recognitions/${state.createdRecords[0].id}`, { token: state.userToken })
    ok(r.status === 400 && /不存在/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('普通用户取他人图片（越权）', async () => {
    const r = await api('GET', `/api/recognitions/${state.createdRecords[0].id}/image`, { token: state.userToken })
    ok(r.status === 400, `实际 ${r.status}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('普通用户删除他人记录（越权）', async () => {
    const r = await api('DELETE', `/api/recognitions/${state.createdRecords[0].id}`, { token: state.userToken })
    ok(r.status === 400, `实际 ${r.status}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('用户删除自己的记录（闭环）', async () => {
    const r1 = await uploadImage(state.userToken, path.join(TD, 'nobird.jpg'), 'image/jpeg', 'nobird-user.jpg')
    ok(r1.status === 200, '普通用户上传失败')
    const r2 = await api('DELETE', `/api/recognitions/${r1.json.data.id}`, { token: state.userToken })
    ok(r2.status === 200, `删除失败 ${r2.status} ${r2.json?.message}`)
    const r3 = await api('GET', `/api/recognitions/${r1.json.data.id}`, { token: state.userToken })
    ok(r3.status === 400, '删除后详情应不存在')
    return 'upload→delete→gone'
  })
  await CASE('记录状态筛选', async () => {
    const r = await api('GET', '/api/recognitions?status=SUCCESS', { token: state.adminToken })
    ok(r.status === 200, 'SUCCESS 筛选失败')
    const r2 = await api('GET', '/api/recognitions?status=BOGUS', { token: state.adminToken })
    ok(r2.status === 400 && /识别状态不正确/.test(r2.json?.message || ''), `非法状态实际 ${r2.status}`)
    return 'SUCCESS 200 / BOGUS 400'
  })

  // ---------- 图鉴 ----------
  await CASE('图鉴列表（公开）', async () => {
    const r = await api('GET', '/api/species?page=0&size=20')
    ok(r.status === 200 && Array.isArray(r.json?.data?.content), `实际 ${r.status}`)
    state.speciesId = r.json.data.content?.[0]?.id || null
    return `total=${r.json.data.totalElements} firstId=${state.speciesId}`
  })
  await CASE('图鉴搜索“白鹭”', async () => {
    const r = await api('GET', '/api/species?keyword=' + encodeURIComponent('白鹭'))
    ok(r.status === 200 && (r.json?.data?.content || []).length > 0, `实际 ${r.status}`)
    return `命中=${r.json.data.totalElements}`
  })
  await CASE('图鉴超长关键词 → 400', async () => {
    const r = await api('GET', '/api/species?keyword=' + 'x'.repeat(101))
    ok(r.status === 400 && /关键词过长/.test(r.json?.message || ''), `实际 ${r.status}`)
    return r.json?.message
  })
  await CASE('图鉴详情', async () => {
    if (!state.speciesId) throw new Error('无图鉴数据可测')
    const r = await api('GET', `/api/species/${state.speciesId}`)
    ok(r.status === 200 && r.json?.data?.id === state.speciesId, `实际 ${r.status}`)
    return `${r.json.data.chineseName} classId=${r.json.data.classId}`
  })
  await CASE('图鉴示例图片（可能无图）', async () => {
    const r = await api('GET', `/api/species/${state.speciesId}/image`)
    return `${r.status} ${r.json?.message || r.headers.get('content-type') || ''}`
  })

  // ---------- 统计 ----------
  await CASE('个人统计', async () => {
    const r = await api('GET', '/api/statistics', { token: state.adminToken })
    ok(r.status === 200 && typeof r.json?.data?.totalCount === 'number', `实际 ${r.status} ${JSON.stringify(r.json)}`)
    return JSON.stringify({ total: r.json.data.totalCount, success: r.json.data.successCount, failed: r.json.data.failedCount })
  })
  await CASE('统计 month 粒度', async () => {
    const r = await api('GET', '/api/statistics?granularity=month', { token: state.adminToken })
    ok(r.status === 200 && r.json?.data?.trendGranularity === 'month', `实际 ${r.status}`)
    return `granularity=${r.json.data.trendGranularity}`
  })
  await CASE('统计非法粒度 → 400', async () => {
    const r = await api('GET', '/api/statistics?granularity=year', { token: state.adminToken })
    ok(r.status === 400 && /day 或 month/.test(r.json?.message || ''), `实际 ${r.status}`)
    return r.json?.message
  })

  // ---------- 后台管理 ----------
  await CASE('后台用户列表', async () => {
    const r = await api('GET', '/api/admin/users?page=0&size=20', { token: state.adminToken })
    ok(r.status === 200 && Array.isArray(r.json?.data?.content), `实际 ${r.status}`)
    return `total=${r.json.data.totalElements}`
  })
  await CASE('后台用户筛选', async () => {
    const r = await api('GET', `/api/admin/users?username=${state.qaUser}`, { token: state.adminToken })
    ok(r.status === 200 && r.json?.data?.content?.some((u) => u.username === state.qaUser), `实际 ${r.status}`)
    return `命中 ${state.qaUser}`
  })
  await CASE('禁用/启用用户闭环', async () => {
    const r1 = await api('PUT', `/api/admin/users/${state.userId}/status`, { token: state.adminToken, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ enabled: false }) })
    ok(r1.status === 200, `禁用失败 ${r1.status} ${r1.json?.message}`)
    const r2 = await api('POST', '/api/auth/login', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: state.qaUser, password: 'test12345' }) })
    ok(r2.status === 400 && /用户名或密码错误/.test(r2.json?.message || ''), '禁用后登录应失败')
    const r3 = await api('PUT', `/api/admin/users/${state.userId}/status`, { token: state.adminToken, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ enabled: true }) })
    ok(r3.status === 200, '重新启用失败')
    const r4 = await api('POST', '/api/auth/login', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: state.qaUser, password: 'test12345' }) })
    ok(r4.status === 200, '启用后登录应成功')
    state.userToken = r4.json.data.token
    return '禁用→登录失败→启用→登录成功'
  })
  await CASE('管理员不能禁用自己', async () => {
    const r = await api('PUT', `/api/admin/users/${state.adminUser.id}/status`, { token: state.adminToken, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ enabled: false }) })
    ok(r.status === 400 && /不能禁用当前登录账号/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return r.json?.message
  })
  await CASE('后台全部记录', async () => {
    const r = await api('GET', '/api/admin/recognitions?page=0&size=10', { token: state.adminToken })
    ok(r.status === 200 && Array.isArray(r.json?.data?.content), `实际 ${r.status}`)
    return `total=${r.json.data.totalElements}`
  })
  await CASE('后台记录按鸟种筛选', async () => {
    const rec = state.createdRecords.find((x) => x.species && x.species.length > 0)
    if (!rec) throw new Error('没有含鸟种的记录可筛')
    const r = await api('GET', `/api/admin/recognitions?speciesName=${encodeURIComponent(rec.species[0])}`, { token: state.adminToken })
    ok(r.status === 200, `实际 ${r.status}`)
    return `species=${rec.species[0]} total=${r.json.data.totalElements}`
  })
  await CASE('后台记录按用户名筛选', async () => {
    const r = await api('GET', `/api/admin/recognitions?username=${state.qaUser}`, { token: state.adminToken })
    ok(r.status === 200, `实际 ${r.status}`)
    return `total=${r.json.data.totalElements}`
  })
  await CASE('后台记录非法状态 → 400', async () => {
    const r = await api('GET', '/api/admin/recognitions?status=BOGUS', { token: state.adminToken })
    ok(r.status === 400 && /识别状态不正确/.test(r.json?.message || ''), `实际 ${r.status}`)
    return r.json?.message
  })
  await CASE('后台记录时间倒置 → 400', async () => {
    const r = await api('GET', '/api/admin/recognitions?startTime=2026-12-22T00:00:00&endTime=2026-12-21T00:00:00', { token: state.adminToken })
    ok(r.status === 400 && /开始时间不能晚于结束时间/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return r.json?.message
  })
  await CASE('后台记录详情', async () => {
    const last = state.createdRecords[state.createdRecords.length - 1]
    const r = await api('GET', `/api/admin/recognitions/${last.id}`, { token: state.adminToken })
    ok(r.status === 200 && r.json?.data?.username, `实际 ${r.status}`)
    return `user=${r.json.data.username}`
  })
  await CASE('后台图鉴列表', async () => {
    const r = await api('GET', '/api/admin/species?page=0&size=20', { token: state.adminToken })
    ok(r.status === 200 && Array.isArray(r.json?.data?.content), `实际 ${r.status}`)
    return `total=${r.json.data.totalElements}`
  })
  await CASE('模型/图鉴一致性检查', async () => {
    const r = await api('GET', '/api/admin/species/consistency', { token: state.adminToken })
    ok(r.status === 200 && r.json?.data, `实际 ${r.status}`)
    const d = r.json.data
    return `consistent=${d.consistent} matched=${d.matched?.length} missing=${d.missingInDatabase?.length} mismatch=${d.nameMismatches?.length} extra=${d.extraInDatabase?.length}`
  })
  await CASE('导入模型类别', async () => {
    const r = await api('POST', '/api/admin/species/import', { token: state.adminToken })
    ok(r.status === 200 && r.json?.success, `实际 ${r.status} ${r.json?.message}`)
    return JSON.stringify(r.json.data)
  })
  await CASE('创建重复类别编号 → 400', async () => {
    const r = await api('POST', '/api/admin/species', { token: state.adminToken, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ classId: 0, chineseName: '重复编号测试' }) })
    ok(r.status === 400 && /类别编号已存在/.test(r.json?.message || ''), `实际 ${r.status} ${r.json?.message}`)
    return r.json?.message
  })
  await CASE('创建鸟种', async () => {
    const r = await api('POST', '/api/admin/species', { token: state.adminToken, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ classId: 9999, chineseName: 'QA测试鸟种', englishName: 'QA Test Bird', scientificName: 'Qa testus', description: 'QA 临时数据', distribution: '无' }) })
    ok(r.status === 200 && r.json?.data?.id, `实际 ${r.status} ${r.json?.message}`)
    state.testSpeciesId = r.json.data.id
    return `id=${state.testSpeciesId}`
  })
  await CASE('上传鸟种示例图片+公开读取', async () => {
    const b = fs.readFileSync(path.join(TD, 'tiny.png'))
    const f = new FormData()
    f.append('file', new Blob([b], { type: 'image/png' }), 'tiny.png')
    const r = await api('POST', `/api/admin/species/${state.testSpeciesId}/image`, { token: state.adminToken, body: f })
    ok(r.status === 200, `实际 ${r.status} ${r.json?.message}`)
    const r2 = await api('GET', `/api/species/${state.testSpeciesId}/image`)
    ok(r2.status === 200 && /^image\//.test(r2.headers.get('content-type') || ''), `公开读取实际 ${r2.status}`)
    return r2.headers.get('content-type')
  })
  await CASE('更新/禁用鸟种闭环', async () => {
    const r = await api('PUT', `/api/admin/species/${state.testSpeciesId}`, { token: state.adminToken, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ classId: 9999, chineseName: 'QA测试鸟种(改)', englishName: 'QA Test Bird v2' }) })
    ok(r.status === 200, `更新失败 ${r.status}`)
    const r2 = await api('PUT', `/api/admin/species/${state.testSpeciesId}/status`, { token: state.adminToken, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ enabled: false }) })
    ok(r2.status === 200, '禁用失败')
    const r3 = await api('GET', `/api/species/${state.testSpeciesId}`)
    ok(r3.status === 400 && /鸟种不存在/.test(r3.json?.message || ''), '禁用后公开详情应不可见')
    return 'update→disable→public 不可见'
  })
  await CASE('后台全局统计', async () => {
    const r = await api('GET', '/api/admin/statistics', { token: state.adminToken })
    ok(r.status === 200 && typeof r.json?.data?.totalCount === 'number', `实际 ${r.status}`)
    return `total=${r.json.data.totalCount}`
  })
  await CASE('后台操作日志', async () => {
    const r = await api('GET', '/api/admin/operation-logs?page=0&size=20', { token: state.adminToken })
    ok(r.status === 200 && Array.isArray(r.json?.data?.content), `实际 ${r.status} ${r.json?.message || ''}`)
    return `total=${r.json.data.totalElements}`
  })
  await CASE('后台删除记录闭环', async () => {
    const target = state.createdRecords.find((x) => x.name === 'nobird.jpg')
    if (!target) throw new Error('找不到 nobird.jpg 记录')
    const r = await api('DELETE', `/api/admin/recognitions/${target.id}`, { token: state.adminToken })
    ok(r.status === 200, `删除失败 ${r.status} ${r.json?.message}`)
    const r2 = await api('GET', `/api/recognitions/${target.id}`, { token: state.adminToken })
    ok(r2.status === 400, '删除后详情应不可见')
    return 'delete→详情 400'
  })

  // ---------- 权限 ----------
  await CASE('普通用户访问后台 → 403', async () => {
    const r = await api('GET', '/api/admin/users', { token: state.userToken })
    ok(r.status === 403, `实际 ${r.status}`)
    return `${r.status} ${r.json?.message}`
  })
  await CASE('普通用户访问全局统计 → 403', async () => {
    const r = await api('GET', '/api/admin/statistics', { token: state.userToken })
    ok(r.status === 403, `实际 ${r.status}`)
    return `${r.status}`
  })
  await CASE('普通用户操作后台 → 403', async () => {
    const r = await api('PUT', `/api/admin/users/${state.userId}/status`, { token: state.userToken, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ enabled: false }) })
    ok(r.status === 403, `实际 ${r.status}`)
    return `${r.status}`
  })

  // ---------- CORS ----------
  await CASE('CORS 预检（合法来源）', async () => {
    const r = await api('OPTIONS', '/api/recognitions', { headers: { Origin: 'http://localhost:5173', 'Access-Control-Request-Method': 'POST', 'Access-Control-Request-Headers': 'content-type,authorization' } })
    const acao = r.headers.get('access-control-allow-origin') || ''
    ok(r.status === 200 && acao.includes('localhost:5173'), `实际 ${r.status} ACAO=${acao}`)
    return `ACAO=${acao}`
  })
  await CASE('CORS 预检（恶意来源）', async () => {
    const r = await api('OPTIONS', '/api/recognitions', { headers: { Origin: 'http://evil.example.com', 'Access-Control-Request-Method': 'POST' } })
    const acao = r.headers.get('access-control-allow-origin') || ''
    ok(!acao.includes('evil'), `恶意来源出现了 ACAO=${acao}`)
    return `status=${r.status} ACAO=${acao || '(无)'}`
  })

  // ---------- 其他边界 ----------
  await CASE('错误 HTTP 方法 → 405', async () => {
    const r = await api('PUT', '/api/auth/login', { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ username: 'a', password: 'b' }) })
    ok(r.status === 405, `实际 ${r.status}`)
    return `${r.status}`
  })
  await CASE('不存在接口 → 404', async () => {
    const r = await api('GET', '/api/nonexistent-endpoint')
    ok(r.status === 404, `实际 ${r.status}`)
    return `${r.status} body=${r.text.slice(0, 120)}`
  })
  await CASE('语言头兼容', async () => {
    const r = await api('GET', '/api/recognitions?page=0&size=10', { token: state.adminToken, headers: { 'Accept-Language': 'en-US' } })
    ok(r.status === 200, `实际 ${r.status}`)
    return '200'
  })

  // ---------- 汇总 ----------
  console.log('\n===== API 测试汇总 =====')
  console.log(`通过 ${passCount} / 失败 ${failCount} / 共 ${results.length}`)
  for (const r of results) console.log(`${r.status === 'PASS' ? '✔' : '✘'} ${r.name} :: ${String(r.detail).slice(0, 220)}`)
  const failList = results.filter((r) => r.status === 'FAIL')
  if (failList.length) {
    console.log('\n===== 失败用例 =====')
    for (const r of failList) console.log(`✘ ${r.name}\n   ${r.detail}`)
  }
  fs.writeFileSync('D:/test_data/code/web-platform/test/qa-tools/api-test-results.json', JSON.stringify({ passCount, failCount, results, qaUser: state.qaUser, userId: state.userId, createdRecords: state.createdRecords }, null, 2), 'utf8')
}

run().catch((e) => { console.error('RUN FAILED:', e); process.exit(1) })
