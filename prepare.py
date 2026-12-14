from pathlib import Path
from urllib.request import urlopen, Request
from zipfile import ZipFile
from io import BytesIO
import argparse, shutil
root=Path(__file__).resolve().parents[1]
p=argparse.ArgumentParser();p.add_argument('--source-zip',type=Path);p.add_argument('--ref',default='main');a=p.parse_args()
if a.source_zip: data=a.source_zip.read_bytes()
else:
    url='https://codeload.github.com/arisqz/PS5-GameLauncher/zip/'+a.ref
    with urlopen(Request(url,headers={'User-Agent':'BoraGames-Android-build'}),timeout=120) as r:data=r.read()
dest=root/'app/src/main/assets/upstream'
if dest.exists():shutil.rmtree(dest)
dest.mkdir(parents=True)
with ZipFile(BytesIO(data)) as z:
    for n in z.namelist():
        parts=Path(n).parts
        if len(parts)<2 or '..' in parts or n.endswith('/'):continue
        if parts[1]=='renderer' and len(parts)>2:
            target=dest.joinpath(*parts[2:]);target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(z.read(n))
        elif len(parts)==2 and parts[1]=='LICENSE':(dest/'UPSTREAM-LICENSE.txt').write_bytes(z.read(n))
assert (dest/'index.html').is_file() and (dest/'js/app.js').is_file() and (dest/'UPSTREAM-LICENSE.txt').is_file(), 'Unexpected upstream archive'
# Original desktop bridge is replaced, not the original views or CSS.
shutil.copyfile(root/'tools/android-bridge.js',dest/'js/bridge.js')
f=dest/'js/state.js';s=f.read_text(encoding='utf-8');needle='export function artUrl(game, key) {'
assert needle in s, 'Upstream artUrl changed; manual update required'
s=s.replace(needle,needle+"\n  if (game?.id && key === 'icon' && game.art?.icon === 'icon.png') return 'https://launcher.android.local/icons/' + encodeURIComponent(game.id) + '.png';",1)
f.write_text(s,encoding='utf-8')
print('Original renderer bundled; Android bridge installed. Source ref:',a.ref)
