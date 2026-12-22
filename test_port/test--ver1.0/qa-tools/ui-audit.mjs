// UI 程序化审计：对比度、断图、字号、可访问性、资源体积、多视口
import { chromium } from 'playwright'
import fs from 'node:fs'
import path from 'node:path'

const BASE = 'http://localhost:5173'
const OUT = 'D:/test_data/code/web-platform/test/qa-tools/ui-audit.json'
const results = {}

function luminance(rgb) {
  const [r, g, b] = rgb.map((v) => {
    const c = v / 255
    return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4)
  })
  return 0.2126 * r + 0.7152 * g + 0.0722 * b
}
function contrast(fg, bg) {
  const l1 = luminance(fg)
  const l2 = luminance(bg)
  const [hi, lo] = l1 > l2 ? [l1, l2] : [l2, l1]
  return (hi + 0.05) / (lo + 0.05)
}
function parseColor(str) {
  const m = str && str.match(/rgba?\((\d+)[,\s]+(\d+)[,\s]+(\d+)(?:[,\s/]+([\d.]+))?\)/)
  if (m) return { rgb: [parseInt(m[1]), parseInt(m[2]), parseInt(m[3])], alpha: m[4] === undefined ? 1 : parseFloat(m[4]) }
  return null
}
function isTransparent(elStyle) {
  const c = parseColor(elStyle)
  return c && c.alpha < 0.1
}

async function auditPage(page, url, tag) {
  await page.goto(`${BASE}${url}`, { waitUntil: 'networkidle' }).catch(() => {})
  await page.waitForTimeout(500)
  const issues = await page.evaluate(() => {
    const out = { brokenImages: [], smallFonts: [], contrastLow: [], missingAlt: [], emptyButtons: [], dupIds: [], inputNoLabel: [], h1Count: 0 }
    out.h1Count = document.querySelectorAll('h1').length
    // 断图
    for (const img of document.images) {
      if (img.complete && img.naturalWidth === 0 && !img.src.startsWith('data:')) {
        out.brokenImages.push(img.getAttribute('src') || img.src.slice(0, 120))
      }
    }
    // 重复 id
    const ids = {}
    for (const el of document.querySelectorAll('[id]')) {
      ids[el.id] = (ids[el.id] || 0) + 1
    }
    for (const [id, n] of Object.entries(ids)) if (n > 1) out.dupIds.push(`${id}x${n}`)
    // 小字号 / 缺失 alt / 空按钮
    for (const el of document.querySelectorAll('span, p, a, td, th, dd, dt, small, li, button, label, strong, h3, h4')) {
      if (el.offsetParent === null && getComputedStyle(el).position !== 'fixed') continue
      const fs = parseFloat(getComputedStyle(el).fontSize)
      if (fs > 0 && fs < 12) out.smallFonts.push(`${el.tagName}.${el.className || ''} ${fs}px "${el.textContent.trim().slice(0, 20)}"`)
    }
    for (const img of document.images) {
      if (!img.hasAttribute('alt') || img.alt.trim() === '') out.missingAlt.push(img.getAttribute('src') || '(n/a)')
    }
    for (const b of document.querySelectorAll('button')) {
      const t = (b.textContent || '').trim()
      if (!t && !b.getAttribute('aria-label')) out.emptyButtons.push('(unnamed button)')
    }
    // 输入框缺 label
    for (const inp of document.querySelectorAll('input, select, textarea')) {
      if (inp.type === 'hidden' || inp.type === 'file') continue
      const id = inp.id
      const hasLabel = id && document.querySelector(`label[for="${id}"]`)
      const inLabel = inp.closest('label')
      if (!hasLabel && !inLabel && !inp.getAttribute('aria-label') && !inp.getAttribute('placeholder') && inp.type !== 'datetime-local') {
        out.inputNoLabel.push(inp.type + (inp.name ? ` name=${inp.name}` : ''))
      }
    }
    return out
  })
  // 对比度：检查所有可见文本节点与最近非透明背景
  const contrastIssues = await page.evaluate(() => {
    const bad = []
    const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT)
    const texts = []
    while (walker.nextNode()) {
      const t = walker.currentNode.textContent.trim()
      if (t) texts.push(walker.currentNode.parentElement)
    }
    const seen = new Set()
    for (const el of texts) {
      if (seen.has(el)) continue
      seen.add(el)
      const cs = getComputedStyle(el)
      const fs = parseFloat(cs.fontSize)
      if (!fs || fs < 12) continue
      // 找最近非透明背景
      let bg = 'rgba(0, 0, 0, 0)'
      let cur = el
      while (cur && cur !== document.documentElement) {
        const c = getComputedStyle(cur).backgroundColor
        const parsed = c.match(/rgba?\((\d+)[,\s]+(\d+)[,\s]+(\d+)(?:[,\s/]+([\d.]+))?\)/)
        if (parsed && (parsed[4] === undefined || parseFloat(parsed[4]) > 0.5)) { bg = c; break }
        cur = cur.parentElement
      }
      const fgM = cs.color.match(/rgba?\((\d+)[,\s]+(\d+)[,\s]+(\d+)(?:[,\s/]+([\d.]+))?\)/)
      const bgM = bg.match(/rgba?\((\d+)[,\s]+(\d+)[,\s]+(\d+)(?:[,\s/]+([\d.]+))?\)/)
      if (!fgM || !bgM) continue
      const lum = (rgb) => {
        const [r, g, b] = rgb.map((v) => { const c = v / 255; return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4) })
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
      }
      const l1 = lum([+fgM[1], +fgM[2], +fgM[3]])
      const l2 = lum([+bgM[1], +bgM[2], +bgM[3]])
      const ratio = (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05)
      const isBold = parseInt(cs.fontWeight) >= 600
      const need = fs >= 18 || isBold ? 3 : 4.5
      if (ratio < need && ratio > 1) {
        bad.push({ text: el.textContent.trim().slice(0, 24), fg: cs.color, bg, ratio: Math.round(ratio * 100) / 100, fontSize: fs, tag: el.tagName })
      }
    }
    return bad.slice(0, 12)
  })
  // 触控目标（移动端）
  let touchIssues = []
  if (tag.includes('mobile')) {
    touchIssues = await page.evaluate(() => {
      const bad = []
      for (const el of document.querySelectorAll('button, a.nav-link, a[href], input, select')) {
        if (el.offsetParent === null) continue
        const r = el.getBoundingClientRect()
        if (r.width > 0 && r.height > 0 && (r.width < 24 || r.height < 24)) {
          bad.push(`${el.tagName} "${(el.textContent || '').trim().slice(0, 16)}" ${Math.round(r.width)}x${Math.round(r.height)}`)
        }
      }
      return bad.slice(0, 10)
    })
  }
  return { issues, contrastIssues, touchIssues }
}

async function main() {
  const browser = await chromium.launch({ channel: 'chrome', headless: true })
  const ctx = await browser.newContext({ viewport: { width: 1440, height: 900 } })
  const page = await ctx.newPage()
  // 登录
  await page.goto(`${BASE}/login`, { waitUntil: 'networkidle' })
  await page.fill('input[autocomplete="username"]', 'admin')
  await page.fill('input[autocomplete="current-password"]', 'admin12345')
  await page.getByRole('button', { name: '登录' }).click()
  await page.waitForURL('**/recognize')

  // 资源体积统计
  const weights = {}
  page.on('response', async (res) => {
    try {
      const url = new URL(res.url())
      if (!url.hostname.includes('localhost')) return
      const len = parseInt(res.headers()['content-length'] || '0', 10)
      const key = url.pathname.split('/').slice(1, 3).join('/')
      weights[key] = (weights[key] || 0) + len
    } catch { /* ignore */ }
  })

  const targets = [
    { url: '/recognize', tag: 'desktop-recognize' },
    { url: '/records', tag: 'desktop-records' },
    { url: '/species', tag: 'desktop-species' },
    { url: '/species/1', tag: 'desktop-species-detail' },
    { url: '/stats', tag: 'desktop-stats' },
    { url: '/account', tag: 'desktop-account' },
    { url: '/admin/users', tag: 'desktop-admin-users' },
    { url: '/admin/records', tag: 'desktop-admin-records' },
    { url: '/admin/species', tag: 'desktop-admin-species' },
    { url: '/admin/stats', tag: 'desktop-admin-stats' },
    { url: '/admin/operation-logs', tag: 'desktop-admin-logs' },
  ]
  for (const t of targets) {
    results[t.tag] = await auditPage(page, t.url, t.tag)
  }
  // 移动端
  await page.setViewportSize({ width: 390, height: 844 })
  results['mobile-recognize'] = await auditPage(page, '/recognize', 'mobile-recognize')
  results['mobile-records'] = await auditPage(page, '/records', 'mobile-records')
  results['mobile-admin-users'] = await auditPage(page, '/admin/users', 'mobile-admin-users')
  results['pageWeights'] = weights

  fs.writeFileSync(OUT, JSON.stringify(results, null, 2), 'utf8')
  console.log('===== UI 审计完成 =====')
  for (const [k, v] of Object.entries(results)) {
    if (k === 'pageWeights') continue
    const n = (v.issues.brokenImages.length + v.issues.smallFonts.length + v.contrastIssues.length + v.issues.missingAlt.length + v.touchIssues.length + v.issues.dupIds.length + v.issues.inputNoLabel.length)
    console.log(`${n === 0 ? '✔' : '✘'} ${k}: 断图${v.issues.brokenImages.length} 小字号${v.issues.smallFonts.length} 低对比${v.contrastIssues.length} 缺alt${v.issues.missingAlt.length} 触控${v.touchIssues.length} 重复id${v.issues.dupIds.length} 无标签输入${v.issues.inputNoLabel.length}`)
    if (n) {
      console.log('   broken:', v.issues.brokenImages.join(' | ') || '-')
      console.log('   smallFonts:', v.issues.smallFonts.slice(0, 5).join(' | ') || '-')
      console.log('   lowContrast:', v.contrastIssues.map((c) => `${c.text}(${c.ratio}:1,${c.fontSize}px)`).join(' | ') || '-')
      console.log('   missingAlt:', v.issues.missingAlt.join(' | ') || '-')
      console.log('   touch:', v.touchIssues.join(' | ') || '-')
      console.log('   dupIds:', v.issues.dupIds.join(' | ') || '-')
      console.log('   inputNoLabel:', v.issues.inputNoLabel.join(' | ') || '-')
    }
  }
  console.log('weights:', JSON.stringify(weights))
  await browser.close()
}

main().catch((e) => { console.error('AUDIT FAILED:', e); process.exit(1) })
