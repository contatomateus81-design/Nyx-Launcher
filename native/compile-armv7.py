#!/usr/bin/env python3
"""Build the patched Build 69 on a host with Clang 19, LLD and unpacked NDK r16b."""
from pathlib import Path
from concurrent.futures import ThreadPoolExecutor
import argparse, re, subprocess, sys
ap=argparse.ArgumentParser(); ap.add_argument('source',type=Path); ap.add_argument('ndk',type=Path); ap.add_argument('output',type=Path); ap.add_argument('-j',type=int,default=6); a=ap.parse_args()
s,n,o=(x.resolve() for x in (a.source,a.ndk,a.output)); o.mkdir(parents=True,exist_ok=True)
stl=n/'sources/cxx-stl/gnu-libstdc++/4.9'; abi=stl/'libs/armeabi-v7a'; sysroot=n/'sysroot'; platform=n/'platforms/android-16/arch-arm/usr/lib'
gcc=next(n.glob('toolchains/arm-linux-androideabi-4.9/prebuilt/*/lib/gcc/arm-linux-androideabi/*/armv7-a/thumb/libgcc.a'),None)
if gcc is None: sys.exit('Missing NDK r16b ARM libgcc.a')
flags=['--target=armv7a-linux-androideabi16',f'--sysroot={sysroot}','-isystem',str(sysroot/'usr/include/arm-linux-androideabi'),'-I',str(s),'-mthumb','-fPIC','-O1','-w']
cpp=['-isystem',str(stl/'include'),'-isystem',str(abi/'include'),'-std=c++14','-fno-sized-deallocation','-fpack-struct=1','-fexceptions']
makefile=(s/'Android.mk').read_text()
excluded={s/g for line in makefile.splitlines() if line.startswith('FILE_LIST := $(filter-out ') for g in re.findall(r'\$\(LOCAL_PATH\)/([^\s,]+)',line)}
files=sorted({p for g in re.findall(r'\$\(wildcard \$\(LOCAL_PATH\)/([^\)]+)\)',makefile) for p in s.glob(g)}-excluded)
if not files: sys.exit('No source files found')
def compile_one(p):
 obj=o/p.relative_to(s).with_suffix(p.suffix+'.o'); obj.parent.mkdir(parents=True,exist_ok=True)
 iscpp=p.suffix!='.c'; r=subprocess.run(['clang++' if iscpp else 'clang',*flags,*(cpp if iscpp else []),'-c',p,'-o',obj],text=True,capture_output=True); return p,obj,r
errors=[]; objects=[]
with ThreadPoolExecutor(max_workers=a.j) as ex:
 for p,obj,r in ex.map(compile_one,files):
  if r.returncode: errors.append((p.relative_to(s), r.stderr))
  else: objects.append(obj)
print(f'{len(objects)}/{len(files)} translation units compiled',flush=True)
if errors:
 for p,e in errors: print(f'=== {p} ===\n{e}',file=sys.stderr)
 sys.exit(1)
subprocess.run(['ld.lld','-m','armelf_linux_eabi','-shared','-soname','libsamp.so','--no-undefined','--gc-sections','-z','relro','-z','now',platform/'crtbegin_so.o',*objects,'--start-group',abi/'libgnustl_static.a',abi/'libsupc++.a',gcc,'--end-group',f'-L{platform}','-l:liblog.so','-l:libdl.so','-l:libm.so','-l:libc.so',platform/'crtend_so.o','-o',o/'libsamp.so'],check=True)
print(o/'libsamp.so')
