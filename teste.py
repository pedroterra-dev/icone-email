import subprocess as s,time,re,os
os.makedirs('telas',exist_ok=True)
def sh(c): return s.run('adb '+c,shell=True,capture_output=True,text=True).stdout
def shot(n): s.run(f'adb exec-out screencap -p > telas/{n}.png',shell=True)
def dump():
    sh('shell uiautomator dump /sdcard/u.xml'); return sh('shell cat /sdcard/u.xml')
def tap(t):
    for _ in range(4):
        m=re.search(r'(?:text|content-desc)="[^"]*'+t+r'[^"]*"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',dump())
        if m:
            a=list(map(int,m.groups())); sh(f'shell input tap {(a[0]+a[2])//2} {(a[1]+a[3])//2}'); return print('tap',t)
        time.sleep(2)
    print('nao achei',t)
P='br.terra.icone'
def go(n): sh(f'shell am start -W -n {P}/.MainActivity'); time.sleep(3); shot(n)
sh('install -r app/build/outputs/apk/debug/app-debug.apk')
sh('logcat -c')
go('1-inicio')
tap('Widget na tela'); time.sleep(3); shot('2-pedido')
open('telas/pedido.xml','w').write(dump())
tap('Add to home'); time.sleep(3); shot('3-depois')
tap('Testar'); time.sleep(1); shot('4-piscando')
sh('shell input keyevent HOME'); time.sleep(3)
import hashlib
def serie(nome,n):
    hs=[]; t0=time.time()
    for i in range(n):
        d=s.run('adb exec-out screencap -p',shell=True,capture_output=True).stdout
        h=hashlib.md5(d).hexdigest()[:5]; hs.append(f'{time.time()-t0:.1f}:{h}')
        if i in (0,1,2,n-3,n-2,n-1): open(f'telas/{nome}{i:02d}.png','wb').write(d)
        time.sleep(.13+.17*(i%5))
    return nome+' '+' '.join(hs)+'\n'
r=serie('a',40)
sh('shell input keyevent SLEEP'); time.sleep(4); sh('shell input keyevent WAKEUP'); time.sleep(1); sh('shell wm dismiss-keyguard'); time.sleep(3)
r+=serie('b',20)
open('telas/serie.txt','w').write(r)
open('telas/log.txt','w').write(sh('logcat -d -v brief AndroidRuntime:E IconeEmail:V *:S'))
