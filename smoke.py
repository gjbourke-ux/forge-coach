from playwright.sync_api import sync_playwright
with sync_playwright() as t:
 b=t.chromium.launch()
 p=b.new_page(viewport={'width':390,'height':844});p.on('pageerror',lambda e:print(e));p.set_default_timeout(2000)
 p.goto('file://'+str(__import__('pathlib').Path('app/src/main/assets/index.html').resolve())+'')
 p.screenshot(path='test-home.png')
 for r,n in [('guide',5),('week',12),('plan',1),('family',1),('prayer',1),('settings',1),('coach',1)]:
  for i in range(n):
   p.evaluate(f"show('{r}',{i})");assert p.evaluate("document.body.scrollWidth<=innerWidth")
 p.evaluate("show('settings')");p.fill('#name','Ari');p.click('text=Add as new child');p.click('text=Record a moment');p.fill('#action','<test>');p.fill('#due','2025-01-02');p.click('text=Save entry');p.click('text=Mark complete');p.reload();assert p.evaluate('p.logs[0].closed')
 p.click('text=Open practice');p.click('text=Simplify the first step');p.click('text=Open practice');p.click('text=Advance to week 2');p.reload();assert p.evaluate('p.w===1&&db.kids[0].logs.length===0')
 print('PASS')
 p.evaluate("show('settings')")
 with p.expect_download() as download:p.click('text=Save backup')
 download.value.save_as('test-backup.json')
 p.on('dialog',lambda d:d.accept())
 p.click('text=Delete current profile')
 assert p.evaluate("db.kids.length===1")
 p.set_input_files('#importFile','test-backup.json')
 p.wait_for_function('db.kids.length===2')
 assert p.evaluate("p.name==='Ari'&&p.w===1")
 print('Backup passed')
