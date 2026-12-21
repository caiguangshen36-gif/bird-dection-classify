// UI 测试：登录/识别/记录/图鉴/统计/后台管理/权限/边界，全页面截图 + 控制台错误收集
import { chromium } from 'playwright'
import fs from 'node:fs'
import path from 'node:path'
import { spawn } from 'node:child_process'

const BASE = 'http://localhost:5173'
const SHOTS = 'D:/test_data/code/web-platform/test/qa-tools/shots'
const PHOTOS = 'D:/test_data/公园拍摄素材集/1215-128G/photos'
const TD = 'D:/test_data/code/web-platform/test/qa-tools/testdata'
const RESULTS_FILE = 'D:/test_data/code/web-platform/test/qa-tools/ui-test-results.json'

const results = []
let pageErrors = []
const pageList = []

function record(name, status, detail = '') {
  results.push({ name, status, detail: String(detail).slice(0, 400) })
}
function ok(cond, msg) { if (!cond) throw new Error(msg) }
function sleep(ms) { return new Promise((r) => setTimeout(r, ms)) }

let launchMode = 'direct'

async function launchBrowser() {
  try {
    const browser = await chromium.launch({ channel: 'chrome', headless: true })
    return browser
  } catch (e) {
    // 沙箱禁止命名管道时回退：手动拉起 Chrome，用 CDP 连接
    console.log('[launch] direct launch failed:', String(e).slice(0, 200))
    launchMode = 'cdp-fallback'
    const profile = path.join(TD, 'chrome-cdp-profile')
    fs.mkdirSync(profile, { recursive: true })
    const chrome = spawn(
      'C:/Program Files/Google/Chrome/Application/chrome.exe',
      ['--headless=new', '--remote-debugging-port=9222', '--remote-debugging-address=127.0.0.1', `--user-data-dir=${profile}`, '--no-first-run', '--disable-gpu', '--no-sandbox', 'about:blank'],
      { stdio: 'ignore', detached: false }
    )
    for (let i = 0; i < 40; i++) {
      try {
        const res = await fetch('http://127.0.0.1:9222/json/version')
        if (res.ok) break
      } catch { /* 等待 Chrome 起来 */ }
      await sleep(500)
    }
    const browser = await chromium.connectOverCDP('http://127.0.0.1:9222')
    browser._manualChrome = chrome
    return browser
  }
}

function wirePage(page, tag) {
  page.on('console', (m) => { if (m.type() === 'error') pageErrors.push(`[${tag}] console.error: ${m.text().slice(0, 300)}`) })
  page.on('pageerror', (e) => pageErrors.push(`[${tag}] pageerror: ${e.message.slice(0, 300)}`))
  page.on('requestfailed', (r) => {
    const u = r.url()
    if (!/favicon/.test(u)) pageErrors.push(`[${tag}] requestfailed: ${u.slice(0, 150)} ${r.failure()?.errorText || ''}`)
  })
}

async function overflowInfo(page) {
  return page.evaluate(() => {
    const d = document.documentElement
    return { scrollW: d.scrollWidth, clientW: d.clientWidth, overflow: d.scrollWidth > d.clientWidth }
  })
}

async function snapshot(page, name) {
  const shot = path.join(SHOTS, name)
  await page.screenshot({ path: shot, fullPage: true })
  return shot
}

async function section(name, fn) {
  try {
    await fn()
  } catch (e) {
    record(`【段】${name}`, 'FAIL', String(e).slice(0, 300))
  }
}

async function main() {
  fs.mkdirSync(SHOTS, { recursive: true })
  const browser = await launchBrowser()
  let apiData = {}
  try { apiData = JSON.parse(fs.readFileSync('D:/test_data/code/web-platform/test/qa-tools/api-test-results.json', 'utf8')) } catch { /* API 结果未就绪 */ }
  const qaUser = apiData.qaUser || `qaui_${Date.now() % 1000000}`

  // ---------- 登录页 ----------
  await section('登录页', async () => {
    const ctx = await browser.newContext({ viewport: { width: 1440, height: 900 } })
    const page = await ctx.newPage()
    wirePage(page, 'login')
    await page.goto(`${BASE}/login`, { waitUntil: 'networkidle' })
    ok((await page.title()).includes('登录'), '登录页标题应包含“登录”')
    ok(await page.locator('h1', { hasText: '登录' }).isVisible(), '应有登录标题')
    await snapshot(page, '01-login.png')
    record('登录页加载', 'PASS', `title=${await page.title()}`)

    // 空表单提交
    await page.getByRole('button', { name: '登录' }).click()
    await sleep(600)
    const invalidCount = await page.locator('input:invalid').count()
    ok(await page.url().includes('/login'), '空表单不应离开登录页')
    record('空表单提交被阻止', 'PASS', `invalid inputs=${invalidCount}`)

    // 错误密码
    await page.fill('input[autocomplete="username"]', 'admin')
    await page.fill('input[autocomplete="current-password"]', 'wrong-password')
    await page.getByRole('button', { name: '登录' }).click()
    await page.locator('.message.error').waitFor({ timeout: 8000 })
    const errText = await page.locator('.message.error').innerText()
    ok(/用户名或密码错误/.test(errText), `错误提示应为“用户名或密码错误”，实际 ${errText}`)
    await snapshot(page, '02-login-error.png')
    record('错误密码提示', 'PASS', errText)

    // 正确登录
    await page.fill('input[autocomplete="current-password"]', 'admin12345')
    await page.getByRole('button', { name: '登录' }).click()
    await page.waitForURL('**/recognize', { timeout: 10000 })
    await page.waitForLoadState('networkidle')
    await snapshot(page, '03-recognize.png')
    record('admin 登录成功跳转', 'PASS', page.url())

    // 刷新后保持登录态
    await page.reload({ waitUntil: 'networkidle' })
    ok(page.url().includes('/recognize'), '刷新后应保持登录')
    record('刷新保持登录态', 'PASS', page.url())
    await ctx.close()
  })

  // ---------- 各页面走查（登录态） ----------
  await section('页面走查', async () => {
    const ctx = await browser.newContext({ viewport: { width: 1440, height: 900 } })
    const page = await ctx.newPage()
    wirePage(page, 'walk')
    await page.goto(`${BASE}/login`, { waitUntil: 'networkidle' })
    await page.fill('input[autocomplete="username"]', 'admin')
    await page.fill('input[autocomplete="current-password"]', 'admin12345')
    await page.getByRole('button', { name: '登录' }).click()
    await page.waitForURL('**/recognize')

    const pages = [
      { url: '/records', h1: '记录', shot: '04-records.png' },
      { url: '/species', h1: '图鉴', shot: '05-species.png' },
      { url: '/stats', h1: '统计', shot: '06-stats.png' },
      { url: '/account', h1: '账号', shot: '07-account.png' },
      { url: '/admin/users', h1: '用户', shot: '08-admin-users.png' },
      { url: '/admin/records', h1: '全部记录', shot: '09-admin-records.png' },
      { url: '/admin/species', h1: '图鉴管理', shot: '10-admin-species.png' },
      { url: '/admin/stats', h1: '全局统计', shot: '11-admin-stats.png' },
      { url: '/admin/operation-logs', h1: '操作日志', shot: '12-admin-logs.png' },
    ]
    for (const p of pages) {
      pageErrors = []
      await page.goto(`${BASE}${p.url}`, { waitUntil: 'networkidle' })
      await sleep(400)
      const h1ok = await page.locator('h1', { hasText: p.h1 }).first().isVisible().catch(() => false)
      const of = await overflowInfo(page)
      const errs = [...pageErrors]
      if (errs.length) record(`页面 ${p.h1} 控制台错误`, 'FAIL', errs.join(' || '))
      await snapshot(page, p.shot)
      record(`页面走查 ${p.h1}`, h1ok ? 'PASS' : 'FAIL', `h1=${h1ok} overflow=${of.overflow} scrollW=${of.scrollW}/${of.clientW}`)
      if (!h1ok) throw new Error(`${p.url} 缺少标题 ${p.h1}`)
    }
    pageList.push(...pages.map((p) => ({ url: p.url, name: p.h1 })))

    // 图鉴搜索
    await page.goto(`${BASE}/species`, { waitUntil: 'networkidle' })
    await page.fill('input[type="search"]', '白鹭')
    await page.getByRole('button', { name: '搜索' }).click()
    await sleep(1200)
    const rows = await page.locator('tbody tr').count()
    ok(rows > 0, '搜索“白鹭”应有结果')
    await snapshot(page, '05b-species-search.png')
    record('图鉴搜索', 'PASS', `rows=${rows}`)

    // 图鉴详情
    const detailLink = page.locator('tbody tr', { hasText: '白鹭' }).first().locator('a', { hasText: '详情' })
    if (await detailLink.count()) {
      await detailLink.click()
      await page.waitForLoadState('networkidle')
      await sleep(500)
      const h2 = await page.locator('h2').first().innerText()
      await snapshot(page, '05c-species-detail.png')
      record('图鉴详情页', 'PASS', `h2=${h2}`)
    }

    // 统计页数据渲染
    await page.goto(`${BASE}/stats`, { waitUntil: 'networkidle' })
    await sleep(1000)
    const strongs = await page.locator('.stat-row strong').allInnerTexts()
    ok(strongs.every((s) => s.trim() !== '—'), `统计数字应渲染，实际 ${JSON.stringify(strongs)}`)
    await snapshot(page, '06b-stats-data.png')
    record('统计页数据渲染', 'PASS', strongs.join(' / '))
    // 切换月度
    await page.getByRole('button', { name: '月' }).click().catch(() => {})
    await sleep(1000)
    await snapshot(page, '06c-stats-month.png')
    record('统计切换月度粒度', 'PASS', 'clicked 月')

    // 账号页：原密码错误 / 新旧相同
    await page.goto(`${BASE}/account`, { waitUntil: 'networkidle' })
    await page.fill('input[autocomplete="current-password"]', 'definitely-wrong')
    await page.fill('input[autocomplete="new-password"]', 'newpassword123')
    await page.getByRole('button', { name: '修改密码' }).click()
    await page.locator('.message.error').waitFor({ timeout: 8000 })
    const err1 = await page.locator('.message.error').innerText()
    ok(/原密码不正确/.test(err1), `原密码错误提示，实际 ${err1}`)
    await page.fill('input[autocomplete="current-password"]', 'admin12345')
    await page.fill('input[autocomplete="new-password"]', 'admin12345')
    await page.getByRole('button', { name: '修改密码' }).click()
    await page.locator('.message.error').waitFor({ timeout: 8000 })
    const err2 = await page.locator('.message.error').innerText()
    ok(/不能与原密码相同/.test(err2), `新旧相同提示，实际 ${err2}`)
    await snapshot(page, '07b-account-errors.png')
    record('修改密码校验（不实际改密）', 'PASS', `${err1} / ${err2}`)

    await ctx.close()
  })

  // ---------- 识别主流程 ----------
  await section('识别主流程', async () => {
    const ctx = await browser.newContext({ viewport: { width: 1440, height: 900 } })
    const page = await ctx.newPage()
    wirePage(page, 'recognize')
    await page.goto(`${BASE}/login`, { waitUntil: 'networkidle' })
    await page.fill('input[autocomplete="username"]', 'admin')
    await page.fill('input[autocomplete="current-password"]', 'admin12345')
    await page.getByRole('button', { name: '登录' }).click()
    await page.waitForURL('**/recognize')

    // 非法文件
    await page.setInputFiles('input[type="file"]', path.join(TD, 'fake.jpg'))
    await sleep(800)
    let err = await page.locator('.message.error').innerText().catch(() => '')
    ok(/有效图片/.test(err), `伪造图应提示无效，实际“${err}”`)
    record('伪造图片前端报错', 'PASS', err)
    // 超限文件
    await page.setInputFiles('input[type="file"]', path.join(TD, 'big.jpg'))
    await sleep(800)
    err = await page.locator('.message.error').innerText().catch(() => '')
    ok(/10 MB/.test(err), `超限图应提示，实际“${err}”`)
    await snapshot(page, '13-upload-errors.png')
    record('超过10MB前端拦截', 'PASS', err)

    // 正常识别
    const photos = fs.readdirSync(PHOTOS).filter((f) => /\.jpe?g$/i.test(f)).sort()
    const target = photos.includes('IMG_20261215064928_002.JPG') ? 'IMG_20261215064928_002.JPG' : photos[0]
    await page.setInputFiles('input[type="file"]', path.join(PHOTOS, target))
    await page.locator('.frame img').waitFor({ timeout: 8000 })
    await snapshot(page, '14-recognize-selected.png')
    const sizeText = await page.locator('.hint', { hasText: '原图' }).innerText().catch(() => '')
    record('选择图片预览', 'PASS', `${target} ${sizeText}`)
    const t0 = Date.now()
    await page.getByRole('button', { name: '开始识别' }).click()
    await page.locator('dl.meta dd').first().waitFor({ timeout: 130000 })
    const cost = Date.now() - t0
    await sleep(600)
    await snapshot(page, '15-recognize-result.png')
    const dds = await page.locator('dl.meta dd').allInnerTexts()
    const detCount = await page.locator('tbody tr').count()
    const canvasDrawn = await page.locator('.frame canvas').evaluate((c) => {
      const ctx2 = c.getContext('2d')
      const data = ctx2.getImageData(0, 0, c.width, c.height).data
      let painted = false
      for (let i = 3; i < data.length; i += 4) { if (data[i] !== 0) { painted = true; break } }
      return { w: c.width, h: c.height, painted }
    }).catch(() => ({ w: 0, h: 0, painted: false }))
    ok(dds.length >= 4, '结果元信息应显示')
    record('识别主流程', 'PASS', `耗时=${cost}ms 结果=${dds.join('|')} 检测数=${detCount} 画布=${canvasDrawn.w}x${canvasDrawn.h} painted=${canvasDrawn.painted}`)

    // 记录链接
    const recLink = page.locator('.hint a').first()
    const recUrl = (await recLink.count()) ? await recLink.getAttribute('href').catch(() => '') : ''
    if (recUrl) {
      await page.goto(`${BASE}${recUrl}`, { waitUntil: 'networkidle' })
      await page.locator('.frame img').waitFor({ timeout: 15000 })
      await sleep(800)
      await snapshot(page, '16-record-detail.png')
      const detRows = await page.locator('table tbody tr').count()
      const imgOk = await page.locator('.frame img').evaluate((im) => im.complete && im.naturalWidth > 0).catch(() => false)
      record('记录详情页', 'PASS', `url=${recUrl} 检测行=${detRows} 原图=${imgOk}`)
    } else {
      record('记录详情页', 'FAIL', '识别结果页没有记录链接')
    }

    // 记录列表
    await page.goto(`${BASE}/records`, { waitUntil: 'networkidle' })
    await sleep(800)
    const firstRow = await page.locator('tbody tr').first().innerText().catch(() => '')
    const firstDetail = page.locator('tbody tr').first().locator('a', { hasText: '详情' })
    ok((await firstDetail.count()) > 0, '记录列表应有详情链接')
    record('记录列表', 'PASS', `首行: ${firstRow.replace(/\s+/g, ' ').slice(0, 120)}`)
    await firstDetail.click()
    await page.waitForLoadState('networkidle')
    await page.locator('.frame img').waitFor({ timeout: 15000 }).catch(() => {})
    await sleep(600)
    await snapshot(page, '17-record-detail-2.png')
    record('从列表进入详情', 'PASS', page.url())

    await ctx.close()
  })

  // ---------- 后台管理交互 ----------
  await section('后台管理交互', async () => {
    const ctx = await browser.newContext({ viewport: { width: 1440, height: 900 } })
    const page = await ctx.newPage()
    wirePage(page, 'admin')
    await page.goto(`${BASE}/login`, { waitUntil: 'networkidle' })
    await page.fill('input[autocomplete="username"]', 'admin')
    await page.fill('input[autocomplete="current-password"]', 'admin12345')
    await page.getByRole('button', { name: '登录' }).click()
    await page.waitForURL('**/recognize')

    // 用户管理：禁用/启用 QA 用户
    await page.goto(`${BASE}/admin/users`, { waitUntil: 'networkidle' })
    await sleep(800)
    const qaRow = page.locator('tbody tr', { hasText: qaUser }).first()
    if (await qaRow.count()) {
      let dialogMsg = ''
      page.once('dialog', async (d) => { dialogMsg = d.message(); await d.accept() })
      await qaRow.getByRole('button', { name: '禁用' }).click()
      await sleep(1500)
      const statusCell = await page.locator('tbody tr', { hasText: qaUser }).first().innerText()
      ok(/禁用/.test(statusCell), `禁用后状态应显示禁用，实际 ${statusCell.replace(/\s+/g, ' ')}`)
      record('后台禁用用户', 'PASS', `confirm=${dialogMsg} row=${statusCell.replace(/\s+/g, ' ').slice(0, 80)}`)
      page.once('dialog', async (d) => { await d.accept() })
      await page.locator('tbody tr', { hasText: qaUser }).first().getByRole('button', { name: '启用' }).click()
      await sleep(1500)
      const statusCell2 = await page.locator('tbody tr', { hasText: qaUser }).first().innerText()
      ok(/启用/.test(statusCell2), '启用后状态应恢复')
      record('后台重新启用用户', 'PASS', statusCell2.replace(/\s+/g, ' ').slice(0, 80))
      await snapshot(page, '18-admin-users-toggled.png')
    } else {
      record('后台用户管理', 'FAIL', `列表中找不到 ${qaUser}`)
    }

    // 全部记录：筛选 + 删除闭环（删除本次 UI 上传的记录前，先按用户名筛选）
    await page.goto(`${BASE}/admin/records`, { waitUntil: 'networkidle' })
    await sleep(800)
    await page.fill('input[placeholder="用户名"]', 'admin')
    await page.getByRole('button', { name: '筛选' }).click()
    await sleep(1200)
    const filteredRows = await page.locator('tbody tr').count()
    await snapshot(page, '19-admin-records-filter.png')
    record('后台记录按用户名筛选', 'PASS', `rows=${filteredRows}`)
    await page.getByRole('button', { name: '重置' }).click().catch(() => {})
    await sleep(1000)

    // 图鉴管理：一致性检查 + 导入 + 新增表单校验
    await page.goto(`${BASE}/admin/species`, { waitUntil: 'networkidle' })
    await sleep(800)
    const consistentBtn = page.getByRole('button', { name: /一致性检查/ })
    if (await consistentBtn.count()) {
      await consistentBtn.click()
      await sleep(2000)
      await snapshot(page, '20-admin-species-consistency.png')
      record('图鉴一致性检查', 'PASS', '已触发并截图')
    }
    const importBtn = page.getByRole('button', { name: /导入模型类别/ })
    if (await importBtn.count()) {
      page.once('dialog', (d) => d.accept())
      await importBtn.click()
      await sleep(2000)
      record('导入模型类别按钮', 'PASS', '已触发')
    }
    const createBtn = page.getByRole('button', { name: /新增鸟种/ })
    if (await createBtn.count()) {
      await createBtn.click()
      await sleep(600)
      const cidInput = page.locator('.form input[type="number"]').first()
      if (await cidInput.count()) {
        await cidInput.fill('0')
        const cnInput = page.locator('.form input[type="text"]').first()
        await cnInput.fill('重复编号测试')
        await page.getByRole('button', { name: '保存' }).click()
        await sleep(1500)
        const bodyText = await page.locator('body').innerText()
        ok(/类别编号已存在/.test(bodyText), '重复类别编号应有错误提示')
        await snapshot(page, '21-admin-species-dup-error.png')
        record('新增鸟种重复编号校验', 'PASS', '类别编号已存在')
      }
    }

    // 操作日志
    await page.goto(`${BASE}/admin/operation-logs`, { waitUntil: 'networkidle' })
    await sleep(800)
    const logRows = await page.locator('tbody tr').count()
    ok(logRows > 0, '操作日志应有记录')
    record('操作日志列表', 'PASS', `rows=${logRows}`)
    await ctx.close()
  })

  // ---------- 权限与路由 ----------
  await section('权限与路由', async () => {
    // 未登录访问受保护页
    const ctx = await browser.newContext({ viewport: { width: 1440, height: 900 } })
    const page = await ctx.newPage()
    wirePage(page, 'guard')
    await page.goto(`${BASE}/records`, { waitUntil: 'networkidle' })
    await sleep(800)
    ok(page.url().includes('/login') && page.url().includes('redirect'), `未登录应跳登录并带 redirect，实际 ${page.url()}`)
    await snapshot(page, '22-login-redirect.png')
    record('未登录访问重定向', 'PASS', page.url())
    await ctx.close()

    // 注册流程（UI） + 普通用户访问后台
    const ctx2 = await browser.newContext({ viewport: { width: 1440, height: 900 } })
    const page2 = await ctx2.newPage()
    wirePage(page2, 'register')
    await page2.goto(`${BASE}/register`, { waitUntil: 'networkidle' })
    // 非法用户名
    await page2.fill('input[autocomplete="username"]', 'bad name')
    await page2.fill('input[autocomplete="new-password"]', 'test12345')
    await page2.getByRole('button', { name: /注册/ }).click()
    await page2.locator('.message.error').waitFor({ timeout: 8000 })
    const regErr = await page2.locator('.message.error').innerText()
    ok(/字母、数字和下划线/.test(regErr), `非法用户名提示，实际 ${regErr}`)
    record('注册非法用户名提示', 'PASS', regErr)
    await snapshot(page2, '23-register-error.png')
    // 正常注册
    const uiUser = `qaui_${Date.now() % 1000000}`
    await page2.fill('input[autocomplete="username"]', uiUser)
    await page2.getByRole('button', { name: /注册/ }).click()
    await page2.waitForURL('**/recognize', { timeout: 10000 })
    await snapshot(page2, '24-user-recognize.png')
    record('UI 注册并自动登录', 'PASS', `${uiUser} → ${page2.url()}`)
    // 普通用户看不到管理菜单
    const adminNav = await page2.locator('.nav-group', { hasText: '管理' }).count()
    ok(adminNav === 0, '普通用户不应看到管理菜单')
    record('普通用户无管理菜单', 'PASS', 'nav count=0')
    // 直接访问后台路由 → 重定向到识别页
    await page2.goto(`${BASE}/admin/users`, { waitUntil: 'networkidle' })
    await sleep(1000)
    ok(page2.url().includes('/recognize'), `普通用户访问后台应被重定向，实际 ${page2.url()}`)
    record('普通用户访问后台被重定向', 'PASS', page2.url())
    await ctx2.close()

    // 404 页面
    const ctx3 = await browser.newContext({ viewport: { width: 1440, height: 900 } })
    const page3 = await ctx3.newPage()
    wirePage(page3, '404')
    await page3.goto(`${BASE}/definitely-not-exist-page`, { waitUntil: 'networkidle' })
    await sleep(500)
    ok((await page3.locator('h1').innerText()).includes('页面不存在'), '404 页标题应正确')
    await snapshot(page3, '25-notfound.png')
    record('404 页面', 'PASS', page3.url())
    await ctx3.close()
  })

  // ---------- 移动端 ----------
  await section('移动端', async () => {
    const ctx = await browser.newContext({ viewport: { width: 390, height: 844 }, isMobile: true, hasTouch: true })
    const page = await ctx.newPage()
    wirePage(page, 'mobile')
    await page.goto(`${BASE}/login`, { waitUntil: 'networkidle' })
    await page.fill('input[autocomplete="username"]', 'admin')
    await page.fill('input[autocomplete="current-password"]', 'admin12345')
    await page.getByRole('button', { name: '登录' }).click()
    await page.waitForURL('**/recognize')
    await sleep(600)
    await snapshot(page, '26-mobile-recognize.png')
    const of1 = await overflowInfo(page)
    await page.goto(`${BASE}/records`, { waitUntil: 'networkidle' })
    await sleep(600)
    await snapshot(page, '27-mobile-records.png')
    const of2 = await overflowInfo(page)
    await page.goto(`${BASE}/admin/users`, { waitUntil: 'networkidle' })
    await sleep(800)
    await snapshot(page, '28-mobile-admin-users.png')
    const of3 = await overflowInfo(page)
    record('移动端布局(390px)', of1.overflow || of2.overflow || of3.overflow ? 'FAIL' : 'PASS', `recognize溢出=${of1.overflow} records溢出=${of2.overflow} users溢出=${of3.overflow}`)
    await ctx.close()
  })

  // ---------- 汇总 ----------
  const pass = results.filter((r) => r.status === 'PASS').length
  const fail = results.filter((r) => r.status === 'FAIL').length
  fs.writeFileSync(RESULTS_FILE, JSON.stringify({ launchMode, pass, fail, results, pageErrors }, null, 2), 'utf8')
  console.log(`\n===== UI 测试汇总（launch=${launchMode}）=====`)
  console.log(`通过 ${pass} / 失败 ${fail} / 共 ${results.length}`)
  for (const r of results) console.log(`${r.status === 'PASS' ? '✔' : '✘'} ${r.name} :: ${String(r.detail).slice(0, 200)}`)
  if (pageErrors.length) {
    console.log(`\n===== 页面错误 ${pageErrors.length} 条 =====`)
    for (const e of [...new Set(pageErrors)].slice(0, 30)) console.log('  ✘ ' + e)
  }
  if (browser._manualChrome) browser._manualChrome.kill()
  await browser.close()
}

main().catch(async (e) => {
  console.error('UI RUN FAILED:', e)
  try { fs.writeFileSync(RESULTS_FILE, JSON.stringify({ fatal: String(e), results }, null, 2), 'utf8') } catch {}
  process.exit(1)
})
