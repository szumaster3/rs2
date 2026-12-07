#!/usr/bin/env python3
import argparse, bz2, csv, gzip, json, struct, zipfile, zlib, colorsys, time, shutil
from pathlib import Path
from collections import Counter

class Reader:
    def __init__(self, data): self.data, self.pos = data, 0
    def take(self, n):
        if n < 0 or self.pos+n > len(self.data): raise ValueError('unexpected EOF')
        v=self.data[self.pos:self.pos+n]; self.pos+=n; return v
    def number(self,n): return int.from_bytes(self.take(n),'big')
    def u8(self):
        pos=self.pos
        if pos>=len(self.data): raise ValueError('unexpected EOF')
        self.pos=pos+1
        return self.data[pos]
    def u16(self):
        pos=self.pos
        if pos+2>len(self.data): raise ValueError('unexpected EOF')
        self.pos=pos+2
        return (self.data[pos]<<8)|self.data[pos+1]
    def u32(self): return self.number(4)
    def smart(self): return self.u8() if self.data[self.pos]<128 else self.u16()-32768
    def bigsmart(self):
        n=0
        while True:
            v=self.smart(); n+=v
            if v!=32767: return n



class ProgressBar:
    def __init__(self, total, label, width=32, mode='auto'):
        self.total = max(1, total)
        self.label = label
        self.width = width
        self.current = 0
        self.live = mode != 'never'
        self.last_draw = 0.0
        self.previous_length = 0
        if self.live:
            self._draw()

    def update(self, step=1):
        self.current = min(self.total, self.current + step)
        if self.live and self.current < self.total and time.monotonic() - self.last_draw >= 0.1:
            self._draw()

    def _draw(self, finished=False):
        fraction = self.current / self.total
        suffix = f' {self.current}/{self.total} {fraction:6.2%}'
        columns = max(1, shutil.get_terminal_size((80, 24)).columns - 1)
        width = max(0, min(self.width, columns - len(self.label) - len(suffix) - 4))
        filled = int(fraction * width)
        bar = '#' * filled + '-' * (width - filled)
        message = f'{self.label}: [{bar}]{suffix}' if width else f'{self.label}:{suffix}'
        if self.live:
            message = message[:columns]
            print('\r' + message.ljust(min(columns, self.previous_length)),
                  end='\n' if finished else '', flush=True)
            self.previous_length = len(message)
        else:
            print(message, flush=True)
        self.last_draw = time.monotonic()

    def done(self):
        self.current = self.total
        self._draw(finished=True)


def output_path(value):
    p=Path(value).expanduser()
    return p if p.parent != Path('.') else Path('output') / p

def name_hash(name):
    h=0
    for c in name: h=(31*h+ord(c))&0xffffffff
    return h

class Disk:
    def __init__(self,path):
        path=Path(path); self.indices={}
        if path.is_file():
            with zipfile.ZipFile(path) as z:
                self.dat=z.read(next(n for n in z.namelist() if n.endswith('main_file_cache.dat2')))
                for n in z.namelist():
                    if 'main_file_cache.idx' in n: self.indices[int(n.rsplit('idx',1)[1])]=z.read(n)
        else:
            if not (path/'main_file_cache.dat2').is_file(): path=path/'cache'
            self.dat=(path/'main_file_cache.dat2').read_bytes()
            self.indices={int(p.name.rsplit('idx',1)[1]):p.read_bytes() for p in path.glob('main_file_cache.idx*')}
    def group(self,archive,gid):
        idx=self.indices[archive]; ent=idx[gid*6:gid*6+6]
        if len(ent)!=6: raise ValueError('missing index entry')
        length=int.from_bytes(ent[:3],'big'); sector=int.from_bytes(ent[3:],'big')
        if not length or not sector: raise ValueError('missing group')
        out=bytearray(); part=0; seen=set()
        while len(out)<length:
            if sector in seen or not sector: raise ValueError('invalid sector chain')
            seen.add(sector); off=sector*520; header=self.dat[off:off+8]
            if len(header)!=8: raise ValueError('sector out of bounds')
            g,p=struct.unpack_from('>HH',header); nxt=int.from_bytes(header[4:7],'big')
            if (g,p,header[7])!=(gid,part,archive): raise ValueError('sector header mismatch')
            count=min(512,length-len(out)); data=self.dat[off+8:off+8+count]
            if len(data)!=count: raise ValueError('truncated sector')
            out.extend(data); sector=nxt; part+=1
        return bytes(out)
    def index(self,a):
        r=Reader(unpack(self.group(255,a))); protocol=r.u8()
        if protocol not in (5,6): raise ValueError(f'unsupported index protocol {protocol}')
        if protocol==6: r.u32()
        flags=r.u8(); n=r.u16(); ids=[]; gid=0
        for _ in range(n): gid+=r.u16(); ids.append(gid)
        names=[r.u32() for _ in ids] if flags&1 else [None]*n
        if flags&2: r.take(n*64)
        crcs=[r.u32() for _ in ids]; versions=[r.u32() for _ in ids]; counts=[r.u16() for _ in ids]; files=[]
        for count in counts:
            f=[]; v=0
            for _ in range(count): v+=r.u16(); f.append(v)
            files.append(f)
        if flags&1: r.take(sum(counts)*4)
        if r.pos!=len(r.data): raise ValueError('trailing index data')
        return {g:(h,c,v,f) for g,h,c,v,f in zip(ids,names,crcs,versions,files)}

def xtea(data,key,end):
    a=bytearray(data); mask=0xffffffff; k=[v&mask for v in key]
    rounds=[]; s=0xc6ef3720
    for _ in range(32):
        w_key=(s+k[(s>>11)&3])&mask
        s=(s-0x9e3779b9)&mask
        rounds.append((w_key,(s+k[s&3])&mask))
    block=struct.Struct('>II')
    for i in range(5,5+(end-5)//8*8,8):
        v,w=block.unpack_from(a,i)
        for w_key,v_key in rounds:
            w=(w-((((v<<4)^(v>>5))+v)^w_key))&mask
            v=(v-((((w<<4)^(w>>5))+w)^v_key))&mask
        block.pack_into(a,i,v,w)
    return a

def unpack(raw,key=None):
    if len(raw)<5: raise ValueError('short container')
    t=raw[0]; n=int.from_bytes(raw[1:5],'big'); end=(5 if t==0 else 9)+n
    if t not in (0,1,2) or end>len(raw) or n>5000000: raise ValueError('invalid container header')
    if key and any(key): raw=xtea(raw,key,end)
    if t==0: return bytes(raw[5:end])
    size=int.from_bytes(raw[5:9],'big')
    if size>20000000: raise ValueError('invalid uncompressed size')
    data=bytes(raw[9:end]); out=bz2.decompress(b'BZh1'+data) if t==1 else gzip.decompress(data)
    if len(out)!=size: raise ValueError('uncompressed size mismatch')
    return out

def checked(disk,index,a,g):
    raw=disk.group(a,g); _,crc,version,_=index[g]; end=(5 if raw[0]==0 else 9)+int.from_bytes(raw[1:5],'big')
    if len(raw)!=end+2 or zlib.crc32(raw[:end])!=crc or int.from_bytes(raw[end:],'big')!=(version&65535): raise ValueError('CRC/version mismatch')
    return raw

def landscape(data):
    r=Reader(data); count=0; obj=-1
    while True:
        v=r.bigsmart()
        if not v: break
        obj+=v; loc=0
        while True:
            v=r.smart()
            if not v: break
            loc+=v-1; t=r.u8()>>2
            if loc>=16384 or t>22: raise ValueError('invalid object position/type')
            count+=1
    if r.pos!=len(data): raise ValueError('trailing landscape data')
    return count

def terrain(data,colors=None):
    pos=0
    try:
        if not colors:
            for _ in range(4*64*64):
                while True:
                    code=data[pos]; pos+=1
                    if code==0: break
                    if code==1:
                        if pos>=len(data): raise ValueError('unexpected EOF')
                        pos+=1; break
                    if code<=49: pos+=1
            return None

        under,over=colors
        pixels=[0]*4096
        for _ in range(4):
            for x in range(64):
                pixel=63*64+x
                for y in range(64):
                    u=o=shape=0
                    while True:
                        code=data[pos]; pos+=1
                        if code==0: break
                        if code==1:
                            if pos>=len(data): raise ValueError('unexpected EOF')
                            pos+=1; break
                        if code<=49:
                            o=data[pos]; pos+=1; shape=(code-2)//4
                        elif code>81: u=code-81
                    c=under[u-1] if u else 0
                    if o and shape==0: c=over[o-1]
                    if c: pixels[pixel]=c
                    pixel-=64
        return pixels
    except IndexError:
        raise ValueError('unexpected EOF') from None

def load_keys(path):
    data=json.loads(Path(path).read_text(encoding='utf-8-sig'))
    if isinstance(data,dict): data=data['xteas']
    out={}
    for e in data:
        region=int(e.get('regionId',e.get('mapsquare',e.get('region')))); k=e.get('keys',e.get('key'))
        if isinstance(k,str): k=k.split(',')
        k=tuple(map(int,k))
        if len(k)!=4 or region in out: raise ValueError(f'invalid or duplicate XTEA {region}')
        out[region]=k
    return out

def regions(index):
    byhash={h:g for g,(h,*_) in index.items() if h is not None}; out={}
    for x in range(256):
        for y in range(256):
            m=byhash.get(name_hash(f'm{x}_{y}')); l=byhash.get(name_hash(f'l{x}_{y}'))
            if m is not None or l is not None: out[x*256+y]=(m,l)
    return out

def group_files(disk,a,g):
    index=disk.index(a); ids=index[g][3]; data=unpack(disk.group(a,g))
    if len(ids)==1: return {ids[0]:data}
    chunks=data[-1]; start=len(data)-1-chunks*len(ids)*4; table=Reader(data[start:-1]); files=[bytearray() for _ in ids]; pos=0
    for _ in range(chunks):
        size=0
        for f in files:
            size+=int.from_bytes(table.take(4),'big',signed=True)
            if size<0 or pos+size>start: raise ValueError('invalid group chunk')
            f.extend(data[pos:pos+size]); pos+=size
    if pos!=start: raise ValueError('invalid group split')
    return dict(zip(ids,files))

def palette(disk):
    under={}; overlays={}
    for i, data in group_files(disk,2,1).items():
        r=Reader(data); c=0
        while (op:=r.u8()):
            if op==1: c=r.number(3)
            elif op in (2,3): r.take(2)
            elif op not in (4,5): raise ValueError(f'unknown underlay opcode {op}')
        under[i]=c
    for i,data in group_files(disk,2,4).items():
        r=Reader(data); c=0; texture=blend=-1
        while (op:=r.u8()):
            if op==1: c=r.number(3)
            elif op==2: texture=r.u8()
            elif op==3: texture=r.u16(); texture=-1 if texture==65535 else texture
            elif op==7: blend=r.number(3)
            elif op in (9,15): r.take(2)
            elif op in (11,14,16): r.take(1)
            elif op==13: r.take(3)
            elif op not in (5,8,10,12): raise ValueError(f'unknown overlay opcode {op}')
        overlays[i]=(c,texture,blend)
    r=Reader(group_files(disk,26,0)[0]); n=r.u16(); ids=[i for i in range(n) if r.u8()]; used={i for i in ids if r.u8()}
    while r.pos+len(ids)<=len(r.data) and ids and all(v<=1 for v in r.data[r.pos:r.pos+len(ids)]): r.take(len(ids))
    r.take(len(ids)*4); textures={i:r.u16() for i in ids}
    def texture_rgb(v):
        v=(v&0xff80)|min(126,max(2,((v&127)*96)>>7))
        h=(v>>10)/64+0.0078125; s=((v>>7)&7)/8+0.0625; l=(v&127)/128
        a,b,c=(int(ch**0.8*256) for ch in colorsys.hls_to_rgb(h,l,s))
        return ((a<<16)|(b<<8)|c) or 1
    return under,{i:blend if blend!=-1 else texture_rgb(textures[t]) if t in used else 0 if c==0xff00ff else c for i,(c,t,blend) in overlays.items()}

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('cache', nargs='?', help='cache directory or ZIP (overrides config)')
    p.add_argument('xteas', nargs='?', help='fork or OpenRS2 keys JSON (overrides config)')
    p.add_argument('--config', type=Path, default=Path(__file__).resolve().with_name('config.json'),
                   help='configuration JSON (default: config.json next to the script)')
    p.add_argument('--output', default='map.png')
    p.add_argument('--csv', default='region-audit.csv')
    p.add_argument('--audit-only', action='store_true')
    p.add_argument('--font', help='optional path to TrueType font')
    p.add_argument('--progress', choices=('auto', 'always', 'never'), default='auto',
                   help='live progress display (auto and always update in place; never shows only final states)')
    args = p.parse_args()

    if args.cache is None or args.xteas is None:
        config_path = args.config.resolve()
        try:
            config = json.loads(config_path.read_text(encoding='utf-8-sig'))
            if not isinstance(config, dict):
                raise ValueError('expected a JSON object')
            for field in ('cache', 'xteas'):
                if getattr(args, field) is not None:
                    continue
                value = config.get(field)
                if not isinstance(value, str) or not value.strip():
                    raise ValueError(f'"{field}" must be a non-empty path')
                setattr(args, field, config_path.parent / Path(value).expanduser())
        except (OSError, ValueError) as e:
            p.error(f'{config_path}: {e}')

    cache_path = Path(args.cache).expanduser()
    xteas_path = Path(args.xteas).expanduser()
    if not cache_path.exists():
        p.error(f'cache path not found: {cache_path}')
    if not xteas_path.is_file():
        p.error(f'XTEA file not found: {xteas_path}')
    args.cache, args.xteas = cache_path, xteas_path
    args.output = output_path(args.output)
    args.csv = output_path(args.csv)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.csv.parent.mkdir(parents=True, exist_ok=True)
    disk=Disk(args.cache); keys=load_keys(args.xteas); idx=disk.index(5); rs=regions(idx)
    if not rs: raise ValueError('no named regions')
    rows=[]; states={}; x0=min(r>>8 for r in rs); x1=max(r>>8 for r in rs); y0=min(r&255 for r in rs); y1=max(r&255 for r in rs)
    if not args.audit_only:
        from PIL import Image,ImageDraw,ImageFont
        colors=palette(disk); image=Image.new('RGB',((x1-x0+1)*64,(y1-y0+1)*64))
    audit_progress=ProgressBar(len(rs), 'Auditing regions', mode=args.progress)
    for r,(m,l) in rs.items():
        x,y=r>>8,r&255; row={'region_id':r,'region_x':x,'region_y':y,'map_group':m,'landscape_group':l,'key_status':'missing' if r not in keys else 'nonzero' if any(keys[r]) else 'zero','map_status':'ok','map_error':'','landscape_status':'ok','landscape_error':'','objects':'','without_key_status':'not_tested','state':'VALID'}
        try:
            data=unpack(checked(disk,idx,5,m)); pixels=terrain(data,None if args.audit_only else colors)
            if not args.audit_only:
                tile=Image.new('RGB',(64,64)); tile.putdata([(c>>16&255,c>>8&255,c&255) for c in pixels]); image.paste(tile,((x-x0)*64,(y1-y)*64))
        except Exception as e: row['map_status']='unreadable'; row['map_error']=str(e)
        raw=None
        try:
            raw=checked(disk,idx,5,l); row['objects']=landscape(unpack(raw,keys.get(r)))
            if not any(keys.get(r,())): row['without_key_status']='ok'
        except Exception as e:
            row['landscape_status']='unreadable'; row['landscape_error']=str(e); row['state']='UNKNOWN'
            if raw is not None and any(keys.get(r,())):
                try: landscape(unpack(raw)); row['without_key_status']='ok'
                except Exception: row['without_key_status']='unreadable'
            elif raw is not None: row['without_key_status']='unreadable'
        if row['map_status']!='ok': row['state']='UNKNOWN'
        states[r]=row['state']; rows.append(row)
        audit_progress.update()
    audit_progress.done()
    with open(args.csv,'w',newline='',encoding='utf-8') as f:
        w=csv.DictWriter(f,fieldnames=list(rows[0])); w.writeheader(); w.writerows(rows)
    if not args.audit_only:
        try: font=ImageFont.truetype(args.font or 'DejaVuSans.ttf',12)
        except OSError: font=ImageFont.load_default()
        draw=ImageDraw.Draw(image)
        draw_progress=ProgressBar(len(states), 'Drawing overlays', mode=args.progress)
        for r,state in states.items():
            x=((r>>8)-x0)*64; y=(y1-(r&255))*64; color=(0,255,0) if state=='VALID' else (255,0,0)
            if state!='VALID':
                tile=image.crop((x,y,x+64,y+64)); tile=Image.blend(tile,Image.new('RGB',(64,64),color),128/255); image.paste(tile,(x,y))
            draw.rectangle((x,y,x+63,y+63),outline=color)
            label=f'{r>>8}_{r&255}'; draw.text((x+33,y+32),label,font=font,fill='black',anchor='mm'); draw.text((x+32,y+33),label,font=font,fill='black',anchor='mm'); draw.text((x+32,y+32),label,font=font,fill='white',anchor='mm')
            draw_progress.update()
        draw_progress.done()
        image.save(args.output)
    print()
    print('Regions:',len(rows),'Mapscapes:',dict(Counter(r['map_status'] for r in rows)),'Landscapes:',dict(Counter(r['landscape_status'] for r in rows)))
    print('Verified empty landscapes:',sum(r['objects']==0 for r in rows))
    print()
    if not args.audit_only:
        print('PNG:',str(args.output),image.size)
    print('CSV:',str(args.csv))
    return int(any(r['map_status']!='ok' or r['landscape_status']!='ok' for r in rows))

if __name__=='__main__': raise SystemExit(main())
