#!/usr/bin/env python3
import struct,sys
from pathlib import Path

TYPE_NAMES={0x00:'NULL',0x01:'REFERENCE',0x02:'ATTRIBUTE',0x03:'STRING',0x04:'FLOAT',0x05:'DIMENSION',0x06:'FRACTION',0x10:'INT_DEC',0x11:'INT_HEX',0x12:'BOOLEAN',0x1c:'COLOR_ARGB8',0x1d:'COLOR_RGB8',0x1e:'COLOR_ARGB4',0x1f:'COLOR_RGB4'}
UNITS=['px','dp','sp','pt','in','mm','','']
RADIX_MULTS=[1.0,1.0/(1<<7),1.0/(1<<15),1.0/(1<<23)]

def u16(b,o): return struct.unpack_from('<H',b,o)[0]
def u32(b,o): return struct.unpack_from('<I',b,o)[0]
def i32(b,o): return struct.unpack_from('<i',b,o)[0]

def decode_len8(b,o):
 x=b[o]; o+=1
 if x&0x80: x=((x&0x7f)<<8)|b[o]; o+=1
 return x,o

def decode_len16(b,o):
 x=u16(b,o); o+=2
 if x&0x8000: x=((x&0x7fff)<<16)|u16(b,o); o+=2
 return x,o

def parse_string_pool(b,o):
 header=u16(b,o+2); size=u32(b,o+4); count=u32(b,o+8); flags=u32(b,o+16); strings_start=u32(b,o+20)
 utf8=bool(flags&0x100); offsets=[u32(b,o+header+4*i) for i in range(count)]; out=[]
 base=o+strings_start
 for off in offsets:
  p=base+off
  if utf8:
   _,p=decode_len8(b,p); n,p=decode_len8(b,p); out.append(b[p:p+n].decode('utf-8','replace'))
  else:
   n,p=decode_len16(b,p); out.append(b[p:p+2*n].decode('utf-16le','replace'))
 return out,size

def complex_val(data):
 mant=(data & 0xffffff00)
 if mant & 0x80000000: mant-=1<<32
 v=(mant/256.0)*RADIX_MULTS[(data>>4)&3]
 unit=UNITS[data&0xf] if (data&0xf)<len(UNITS) else f'u{data&0xf}'
 return f'{v:g}{unit}'

def val(dtype,data,strings):
 if dtype==0x03: return strings[data] if data<len(strings) else f'@str#{data}'
 if dtype==0x05: return complex_val(data)
 if dtype==0x12: return 'true' if data else 'false'
 if dtype==0x10: return str(struct.unpack('<i',struct.pack('<I',data))[0])
 if dtype==0x11: return hex(data)
 if dtype in (0x1c,0x1d,0x1e,0x1f): return f'#{data:08x}'
 if dtype in (0x01,0x02): return f'@0x{data:08x}'
 return f'{TYPE_NAMES.get(dtype,hex(dtype))}:0x{data:08x}'

def dump(path):
 b=Path(path).read_bytes(); total=u32(b,4); o=u16(b,2); strings=[]; depth=0
 print(f'# {path} bytes={len(b)} declared={total}')
 while o+8<=len(b):
  typ=u16(b,o); header=u16(b,o+2); size=u32(b,o+4)
  if size<8 or o+size>len(b): print('BAD',hex(o),hex(typ),header,size); break
  if typ==0x0001:
   strings,_=parse_string_pool(b,o)
  elif typ==0x0102:
   name_idx=u32(b,o+20); name=strings[name_idx]
   attr_start=u16(b,o+24); attr_size=u16(b,o+26); attr_count=u16(b,o+28)
   attrs=[]; abase=o+16+attr_start
   for i in range(attr_count):
    p=abase+i*attr_size; ns=u32(b,p); ni=u32(b,p+4); raw=u32(b,p+8); dtype=b[p+15]; data=u32(b,p+16)
    an=strings[ni]
    av=strings[raw] if raw!=0xffffffff else val(dtype,data,strings)
    attrs.append((an,av,dtype,data))
   print('  '*depth+'<'+name)
   for an,av,dt,da in attrs: print('  '*(depth+1)+f'{an}={av!r} [{TYPE_NAMES.get(dt,hex(dt))} 0x{da:08x}]')
   print('  '*depth+'>'); depth+=1
  elif typ==0x0103:
   depth=max(0,depth-1)
  o+=size

if __name__=='__main__':
 for p in sys.argv[1:]: dump(p)
