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
for i in range(4): shot(f'5-casa{i}'); time.sleep(.2)
sh(f'shell am force-stop {P}')
x='<?xml version="1.0" encoding="utf-8" standalone="yes" ?><map><string name="conta">nome.sobrenome@gmail.com</string></map>'
open('e.xml','w').write(x); sh('push e.xml /data/local/tmp/e.xml'); sh(f'shell "run-as {P} cp /data/local/tmp/e.xml shared_prefs/estado.xml"')
go('6-permissao')
sh('shell settings put system font_scale 1.3'); time.sleep(2); go('7-letra-grande')
open('telas/log.txt','w').write(sh('logcat -d -v brief AndroidRuntime:E IconeEmail:V *:S'))
