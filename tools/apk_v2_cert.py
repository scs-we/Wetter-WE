#!/usr/bin/env python3
import hashlib,struct,sys
from pathlib import Path
MAGIC=b'APK Sig Block 42'
V2_ID=0x7109871a
V3_ID=0xf05368c0

def u32(b,o): return struct.unpack_from('<I',b,o)[0]
def u64(b,o): return struct.unpack_from('<Q',b,o)[0]
def lp32(b,o):
 n=u32(b,o); o+=4
 if o+n>len(b): raise ValueError('length-prefixed field exceeds container')
 return b[o:o+n],o+n

def first_item(seq):
 item,end=lp32(seq,0)
 return item

def certificate_from_signer_value(value):
 signers=first_item(value)
 signer=first_item(signers)
 signed_data,_=lp32(signer,0)
 _,o=lp32(signed_data,0)       # digests
 certificates,o=lp32(signed_data,o)
 cert=first_item(certificates)
 return cert

def cert(path):
 b=Path(path).read_bytes()
 eocd=b.rfind(b'PK\x05\x06')
 if eocd<0: raise ValueError('EOCD not found')
 cd=u32(b,eocd+16)
 if b[cd-16:cd]!=MAGIC: raise ValueError('APK Signing Block magic not found')
 size2=u64(b,cd-24); start=cd-(size2+8)
 if u64(b,start)!=size2: raise ValueError('APK Signing Block sizes disagree')
 o=start+8; limit=cd-24
 while o<limit:
  n=u64(b,o); o+=8
  pair=b[o:o+n]; o+=n
  ident=u32(pair,0); value=pair[4:]
  if ident in (V2_ID,V3_ID):
   der=certificate_from_signer_value(value)
   return ident,der
 raise ValueError('v2/v3 signer block not found')

for name in sys.argv[1:]:
 ident,der=cert(name)
 print(f'{name}: scheme-id=0x{ident:08x} cert-sha256={hashlib.sha256(der).hexdigest()} cert-bytes={len(der)}')
