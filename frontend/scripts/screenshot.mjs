// Takes full-page screenshots of a page at one or more widths (default 1440), for
// comparing what we build with the Stitch designs in design/stitch/.
//
//   npm run screenshot -- <url> <output-prefix> [width,width,...]
//   npm run screenshot -- http://localhost:5173/ /tmp/home 1280,1440
//
// writes /tmp/home-1280.png and /tmp/home-1440.png, and prints any browser
// console errors. Uses the installed Google Chrome (Playwright's own Chromium
// build does not support macOS 13), headless with a throwaway profile.

import { chromium } from 'playwright'

const [url, prefix, widthList = '1440'] = process.argv.slice(2)
if (!url || !prefix) {
  console.error('Usage: npm run screenshot -- <url> <output-prefix> [widths]')
  process.exit(1)
}

const browser = await chromium.launch({ channel: 'chrome' })
let failed = false
try {
  for (const width of widthList.split(',').map(Number)) {
    const page = await browser.newPage({ viewport: { width, height: 900 } })
    page.on('console', (msg) => {
      if (msg.type() === 'error') {
        failed = true
        console.error(`[${width}px] console error: ${msg.text()}`)
      }
    })
    page.on('pageerror', (err) => {
      failed = true
      console.error(`[${width}px] page error: ${err.message}`)
    })
    await page.goto(url, { waitUntil: 'networkidle' })
    const file = `${prefix}-${width}.png`
    await page.screenshot({ path: file, fullPage: true })
    console.log(file)
    await page.close()
  }
} finally {
  await browser.close()
}
process.exit(failed ? 2 : 0)
