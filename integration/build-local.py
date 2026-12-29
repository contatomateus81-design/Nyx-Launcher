#!/usr/bin/env python3
"""Local package builder; no game runtime or assets are distributed in this kit."""
from pathlib import Path
from zipfile import ZipFile
from tempfile import TemporaryDirectory
import argparse, hashlib, shutil, struct, subprocess, xml.etree.ElementTree as ET

p=argparse.ArgumentParser(description=__doc__)
for key in ('donor','samp','apktool','android-jar','r8','keystore','apksigner','output'):
    p.add_argument('--'+key,required=True,type=lambda s:Path(s).resolve())
p.add_argument('--aapt2',default=shutil.which('aapt2'),type=lambda s:Path(s).resolve())
a=p.parse_args()
HERE=Path(__file__).resolve().parent
KIT=HERE.parent
PACKAGE='com.nyxlauncher.app'
ABI='armeabi-v7a'
ENGINE='46c1a97f5423520e4965850cc034648e8a2a11c95f55b24788a4fa208506b9db'
def run(*args): subprocess.run([str(x) for x in args],check=True,timeout=85)

def patch_manifest(path):
    ns='http://schemas.android.com/apk/res/android'
    ET.register_namespace('android',ns)
    attr=lambda key:'{'+ns+'}'+key
    doc=ET.parse(path); m=doc.getroot(); app=m.find('application')
    assert m.get('package')=='com.rockstargames.gtasa' and app is not None
    m.set('package',PACKAGE)
    app.set(attr('label'),'Nyx Launcher'); app.set(attr('icon'),'@drawable/ic_nyx')
    found=set()
    for node in app.findall('activity'):
        name=node.get(attr('name'))
        if name and name.startswith('com.fastman92.main_activity_launcher.'):
            found.add(name.rsplit('.',1)[-1]); node.set(attr('exported'),'false')
            for filt in node.findall('intent-filter'): node.remove(filt)
    assert found=={'MainActivity','SettingsLoader'},found
    for node in app.findall('meta-data'):
        if node.get(attr('name')) in ('LAUNCHER_ANDROID_DATA_DIRECTORY','LAUNCHER_ANDROID_OBB_DIRECTORY'):
            node.set(attr('value'),PACKAGE)
    ui=ET.SubElement(app,'activity',{attr('name'):PACKAGE+'.MainActivity',attr('exported'):'true',attr('theme'):'@android:style/Theme.Material.NoActionBar'})
    filt=ET.SubElement(ui,'intent-filter')
    ET.SubElement(filt,'action',{attr('name'):'android.intent.action.MAIN'})
    ET.SubElement(filt,'category',{attr('name'):'android.intent.category.LAUNCHER'})
    doc.write(path,encoding='utf-8',xml_declaration=True)

def patch_host(path):
    text=path.read_text(encoding='utf-8')
    pos=text.index('.method public onCreate(Landroid/os/Bundle;)V\n')
    hook='    move-object/from16 v0, p0\n'
    at=text.index(hook,pos)+len(hook)
    assert at<text.index('.end method',pos)
    text=text[:at]+'\n    invoke-static {v0}, Lcom/nyxlauncher/app/GameBridge;->beforeGame(Landroid/app/Activity;)V\n'+text[at:]
    path.write_text(text,encoding='utf-8')

def java_sources(dir):
    src=KIT/'app/src/main/java/com/nyxlauncher/app'
    for filename in ('Build69Profile.java','SampQuery.java','MainActivity.java'):
        text=(src/filename).read_text(encoding='utf-8')
        if filename=='MainActivity.java':
            original='        text(play,"Prévia: o motor multiplayer ainda não está integrado. Esta versão não abre outro launcher.",15,MUTED,false);\n        Button disabled=new Button(this); disabled.setText("Jogar · indisponível"); disabled.setEnabled(false); play.addView(disabled);'
            assert original in text
            text=text.replace(original, '        text(play,"Build experimental ARMv7. Requer os dados do jogo e do SA-MP preparados para o Nyx.",15,MUTED,false);\n        Button start=new Button(this); start.setText("Jogar · experimental"); play.addView(start);\n        start.setOnClickListener(v->{\n            try {\n                Build69Profile p=Build69Profile.parse(server.getText().toString(),nickname.getText().toString());\n                saveProfile(); GameBridge.start(this,p);\n            } catch (RuntimeException e) { result.setText(e.getMessage()); }\n        });')
            text=text.replace('R.drawable.ic_nyx','getResources().getIdentifier("ic_nyx","drawable",getPackageName())')
            a=text.index('        String msg;'); b=text.index('        gta.setText(msg);',a)
            text=text[:a]+'        String msg="ABI: " + String.join(", ",Build.SUPPORTED_ABIS) + ". Motor ARMv7 incluído neste build local.";\n'+text[b:]
        (dir/filename).write_text(text,encoding='utf-8')
    shutil.copy2(HERE/'GameBridge.java',dir)

with ZipFile(a.donor) as donor:
    engine=donor.read(f'lib/{ABI}/libGTASA.so')
    if hashlib.sha256(engine).hexdigest()!=ENGINE or 'classes2.dex' in donor.namelist():
        p.error('somente o APK 2.00 FLA+AML analisado é aceito')
data=a.samp.read_bytes()
if data[:6]!=b'\x7fELF\x01\x01' or struct.unpack_from('<H',data,18)[0]!=40 or b'Java_com_nyxlauncher_app_Build69Profile_nativeConfigure\x00' not in data:
    p.error('lib inválida: use o libsamp.so ARMv7 compilado com o patch Nyx')
with TemporaryDirectory(prefix='nyx-local-') as temp:
    t=Path(temp); dec=t/'donor'; src=t/'src'; dex=t/'dex'; classes=t/'classes'
    for x in (src,dex,classes): x.mkdir()
    run('java','-jar',a.apktool,'d','-o',dec,a.donor)
    patch_manifest(dec/'AndroidManifest.xml')
    patch_host(dec/'smali/com/rockstargames/gtasa/GTASA.smali')
    shutil.copy2(KIT/'app/src/main/res/drawable/ic_nyx.xml', dec/'res/drawable')
    shutil.copy2(a.samp,dec/f'lib/{ABI}/libsamp.so')
    java_sources(src)
    run('javac','--release','17','-classpath',a.android_jar,'-d',classes,*src.glob('*.java'))
    run('java','-cp',a.r8,'com.android.tools.r8.D8','--min-api','24','--lib',a.android_jar,'--output',dex,*classes.rglob('*.class'))
    rebuilt=t/'rebuilt.apk'; merged=t/'merged.apk'
    cmd=['java','-jar',a.apktool,'b','-o',rebuilt]
    if a.aapt2: cmd+=['--aapt',a.aapt2]
    run(*cmd,dec)
    with ZipFile(rebuilt) as orig,ZipFile(merged,'w') as new:
        assert 'classes2.dex' not in orig.namelist()
        for info in orig.infolist():
            if not info.filename.startswith('META-INF/'):
                new.writestr(info,orig.read(info))
        new.write(dex/'classes.dex','classes2.dex')
    if a.output in (a.donor,a.samp,a.keystore): p.error('saída não pode sobrescrever a entrada')
    a.output.parent.mkdir(parents=True,exist_ok=True)
    run('java','-jar',a.apksigner,'sign','--min-sdk-version','24','--ks',a.keystore,'--ks-key-alias','androiddebugkey','--ks-pass','pass:android','--key-pass','pass:android','--out',a.output,merged)
    run('java','-jar',a.apksigner,'verify','--verbose',a.output)
    with ZipFile(a.output) as final:
        assert final.testzip() is None
        assert final.read(f'lib/{ABI}/libGTASA.so')==engine
        assert final.read(f'lib/{ABI}/libsamp.so')==data
        assert b'Lcom/nyxlauncher/app/GameBridge;' in final.read('classes2.dex')
    print(a.output,a.output.stat().st_size)
