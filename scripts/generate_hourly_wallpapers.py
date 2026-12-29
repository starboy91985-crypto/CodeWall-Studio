#!/usr/bin/env python3
"""
Advanced 8K HTML Live Wallpaper Generator for CodeWall Studio.
Composes 10 genuinely distinct 3D Raymarched SDF, Volumetric, Fractal,
Relativistic, and Ping-Pong FBO GPU Simulation wallpapers every hour.
"""

import argparse
import base64
import datetime
import json
import os
import random
from cryptography.hazmat.primitives.ciphers.aead import AESGCM

KEY_PART_A = bytes([
    0x73, 0x74, 0x61, 0x72, 0x62, 0x6f, 0x79, 0x7a,
    0x69, 0x6e, 0x64, 0x5f, 0x63, 0x6f, 0x64, 0x65,
])
KEY_PART_B = bytes([
    0x77, 0x61, 0x6c, 0x6c, 0x5f, 0x32, 0x30, 0x32,
    0x36, 0x5f, 0x76, 0x61, 0x75, 0x6c, 0x74, 0x21,
])
MASK = 0x1A


def derive_key() -> bytes:
    return bytes(b ^ MASK for b in (KEY_PART_A + KEY_PART_B))


def decrypt_sync(path: str, key: bytes) -> dict:
    with open(path, "rb") as f:
        raw = f.read().strip()
    payload = base64.b64decode(raw)
    iv, ct = payload[:12], payload[12:]
    pt = AESGCM(key).decrypt(iv, ct, None)
    return json.loads(pt.decode("utf-8"))


def encrypt_sync(data: dict, path: str, key: bytes) -> int:
    pt = json.dumps(data, separators=(",", ":"), ensure_ascii=False).encode("utf-8")
    iv = os.urandom(12)
    ct = AESGCM(key).encrypt(iv, pt, None)
    enc = base64.b64encode(iv + ct)
    with open(path, "wb") as f:
        f.write(enc)
    return len(enc)


# Distinct material & lighting themes (used alongside distinct 3D geometries)
THEMES = [
    {"name": "Obsidian Gold", "a": [0.02, 0.02, 0.03], "b": [1.0, 0.78, 0.28], "c": [0.18, 0.55, 0.95]},
    {"name": "Biolume Abyss", "a": [0.01, 0.03, 0.06], "b": [0.0, 0.95, 0.78], "c": [0.45, 0.22, 1.0]},
    {"name": "Singularity Crimson", "a": [0.03, 0.01, 0.02], "b": [1.0, 0.22, 0.42], "c": [1.0, 0.72, 0.25]},
    {"name": "Aether Cyan", "a": [0.01, 0.02, 0.05], "b": [0.1, 0.88, 1.0], "c": [0.95, 0.3, 0.85]},
    {"name": "Jade Nebula", "a": [0.01, 0.04, 0.03], "b": [0.22, 1.0, 0.55], "c": [0.0, 0.65, 1.0]},
    {"name": "Ultraviolet Chrome", "a": [0.02, 0.01, 0.05], "b": [0.78, 0.35, 1.0], "c": [0.25, 0.95, 0.9]},
    {"name": "Solar Corona", "a": [0.04, 0.01, 0.0], "b": [1.0, 0.55, 0.08], "c": [1.0, 0.92, 0.6]},
    {"name": "Arctic Sapphire", "a": [0.01, 0.03, 0.07], "b": [0.45, 0.85, 1.0], "c": [0.92, 0.97, 1.0]},
    {"name": "Hyperion Rose", "a": [0.03, 0.01, 0.04], "b": [1.0, 0.32, 0.65], "c": [0.35, 0.85, 1.0]},
    {"name": "Quantum Emerald", "a": [0.01, 0.03, 0.02], "b": [0.65, 1.0, 0.18], "c": [0.0, 0.85, 0.75]},
]


def wrap_html(title: str, js_code: str) -> str:
    return (
        '<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"/>'
        '<meta name="viewport" content="width=device-width,initial-scale=1.0,maximum-scale=1.0,user-scalable=no"/>'
        f'<title>{title}</title>'
        '<style>*{margin:0;padding:0;box-sizing:border-box}html,body{width:100%;height:100%;overflow:hidden;background:#020308;touch-action:none}canvas{display:block;width:100vw;height:100vh}</style>'
        f'</head><body><canvas id="c"></canvas><script>{js_code}</script></body></html>'
    )


def webgl_shader_app(frag_glsl: str) -> str:
    return f"""(()=>{{
const c=document.getElementById('c');
const gl=c.getContext('webgl',{{antialias:false,preserveDrawingBuffer:true,powerPreference:'high-performance'}});
if(!gl)return;
const vs='attribute vec2 p;void main(){{gl_Position=vec4(p,0.0,1.0);}}';
const fs=`precision highp float;
uniform vec2 u_res;uniform float u_time;uniform vec2 u_touch;
{frag_glsl}`;
function comp(t,s){{const sh=gl.createShader(t);gl.shaderSource(sh,s);gl.compileShader(sh);return sh;}}
const pr=gl.createProgram();
gl.attachShader(pr,comp(gl.VERTEX_SHADER,vs));
gl.attachShader(pr,comp(gl.FRAGMENT_SHADER,fs));
gl.linkProgram(pr);gl.useProgram(pr);
const b=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,b);
gl.bufferData(gl.ARRAY_BUFFER,new Float32Array([-1,-1,1,-1,-1,1,1,1]),gl.STATIC_DRAW);
const loc=gl.getAttribLocation(pr,'p');gl.enableVertexAttribArray(loc);
gl.vertexAttribPointer(loc,2,gl.FLOAT,false,0,0);
const uRes=gl.getUniformLocation(pr,'u_res');
const uTime=gl.getUniformLocation(pr,'u_time');
const uTouch=gl.getUniformLocation(pr,'u_touch');
function resize(){{
  const dpr=Math.min(window.devicePixelRatio||1,3.0);
  c.width=Math.floor((window.innerWidth||412)*dpr);
  c.height=Math.floor((window.innerHeight||915)*dpr);
  gl.viewport(0,0,c.width,c.height);
}}
resize();window.addEventListener('resize',resize);
let tx=0.5,ty=0.5,stx=0.5,sty=0.5,paused=false;
function setT(e){{const t=e.touches?e.touches[0]:e;if(!t)return;tx=t.clientX/(window.innerWidth||1);ty=1.0-(t.clientY/(window.innerHeight||1));}}
window.addEventListener('touchstart',setT,{{passive:true}});
window.addEventListener('touchmove',setT,{{passive:true}});
window.addEventListener('pointermove',setT,{{passive:true}});
document.addEventListener('visibilitychange',()=>{{paused=document.hidden;}});
const st=performance.now();
function loop(now){{
  requestAnimationFrame(loop);if(paused)return;
  stx+=(tx-stx)*0.08;sty+=(ty-sty)*0.08;
  gl.uniform2f(uRes,c.width,c.height);
  gl.uniform1f(uTime,(now-st)*0.001);
  gl.uniform2f(uTouch,stx,sty);
  gl.drawArrays(gl.TRIANGLE_STRIP,0,4);
}}
requestAnimationFrame(loop);}})();"""


def arch_0_gyroid_cathedral(th: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    variant = rng.choice(["Gyroid", "SchwarzP", "Lidinoid"])
    freq = round(rng.uniform(2.6, 4.2), 2)
    thickness = round(rng.uniform(0.06, 0.14), 3)
    a, b, c = th["a"], th["b"], th["c"]
    if variant == "Gyroid":
        tpms = f"dot(sin(p*{freq}),cos(p.yzx*{freq}))"
    elif variant == "SchwarzP":
        tpms = f"(cos(p.x*{freq})+cos(p.y*{freq})+cos(p.z*{freq}))*0.55"
    else:
        tpms = f"(sin(2.0*p.x)*cos(p.y)*sin(p.z)+sin(2.0*p.y)*cos(p.z)*sin(p.x)+sin(2.0*p.z)*cos(p.x)*sin(p.y))*0.7"
    frag = f"""
mat2 rot(float a){{float s=sin(a),c=cos(a);return mat2(c,-s,s,c);}}
float map(vec3 p){{
  p.xy*=rot(p.z*0.18+u_time*0.08);
  float g={tpms};
  float d=(abs(g)-{thickness})*0.42;
  float core=length(p.xy)-0.45;
  return max(d,-core);
}}
vec3 calcN(vec3 p){{
  vec2 e=vec2(0.002,0.0);
  return normalize(vec3(map(p+e.xyy)-map(p-e.xyy),map(p+e.yxy)-map(p-e.yxy),map(p+e.yyx)-map(p-e.yyx)));
}}
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  vec3 ro=vec3((u_touch.x-0.5)*0.7,(u_touch.y-0.5)*0.7,u_time*0.85);
  vec3 rd=normalize(vec3(uv,1.15));
  rd.xz*=rot((u_touch.x-0.5)*0.6);
  float t=0.0,glow=0.0;
  for(int i=0;i<72;i++){{
    vec3 p=ro+rd*t;
    float d=map(p);
    glow+=0.012/(0.03+abs(d));
    if(d<0.002||t>14.0)break;
    t+=d*0.75;
  }}
  vec3 col=vec3({a[0]},{a[1]},{a[2]});
  if(t<14.0){{
    vec3 p=ro+rd*t;
    vec3 n=calcN(p);
    vec3 ld=normalize(vec3(0.5,0.8,-0.6));
    float diff=max(dot(n,ld),0.0);
    float fres=pow(1.0-max(dot(n,-rd),0.0),3.5);
    float sss=clamp(map(p+ld*0.25)*4.0,0.0,1.0);
    vec3 mat=mix(vec3({b[0]},{b[1]},{b[2]}),vec3({c[0]},{c[1]},{c[2]}),0.5+0.5*sin(p.z*0.9));
    col=mat*(diff*0.7+0.15)+vec3({c[0]},{c[1]},{c[2]})*fres*1.4+mat*sss*0.35;
  }}
  col+=vec3({b[0]},{b[1]},{b[2]})*glow*0.025;
  col=mix(col,vec3({a[0]},{a[1]},{a[2]}),1.0-exp(-t*0.14));
  col=pow(clamp(col,0.0,1.0),vec3(0.85));
  gl_FragColor=vec4(col,1.0);
}}"""
    title = f"8K {th['name']} {variant} Cathedral {tag}"
    return title, wrap_html(title, webgl_shader_app(frag))


def arch_1_mandelbulb_fractal(th: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    power = round(rng.uniform(6.0, 9.5), 1)
    a, b, c = th["a"], th["b"], th["c"]
    frag = f"""
mat2 rot(float a){{float s=sin(a),c=cos(a);return mat2(c,-s,s,c);}}
vec2 de(vec3 pos){{
  vec3 z=pos;float dr=1.0,r=0.0,trap=1e9;
  float pw={power}+sin(u_time*0.25)*0.6;
  for(int i=0;i<7;i++){{
    r=length(z);if(r>2.2)break;
    trap=min(trap,abs(z.y)+abs(z.x)*0.4);
    float theta=acos(clamp(z.z/r,-1.0,1.0));
    float phi=atan(z.y,z.x);
    dr=pow(r,pw-1.0)*pw*dr+1.0;
    float zr=pow(r,pw);
    theta*=pw;phi*=pw;
    z=zr*vec3(sin(theta)*cos(phi),sin(phi)*sin(theta),cos(theta))+pos;
  }}
  return vec2(0.5*log(r)*r/dr,trap);
}}
vec3 calcN(vec3 p){{vec2 e=vec2(0.0015,0.0);return normalize(vec3(de(p+e.xyy).x-de(p-e.xyy).x,de(p+e.yxy).x-de(p-e.yxy).x,de(p+e.yyx).x-de(p-e.yyx).x));}}
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  vec3 ro=vec3(0.0,0.0,-2.55);
  vec3 rd=normalize(vec3(uv,1.45));
  float ax=u_time*0.18+(u_touch.y-0.5)*2.5;
  float ay=u_time*0.23+(u_touch.x-0.5)*3.2;
  ro.yz*=rot(ax);rd.yz*=rot(ax);
  ro.xz*=rot(ay);rd.xz*=rot(ay);
  float t=0.0,trap=0.0;int steps=0;
  for(int i=0;i<76;i++){{
    vec2 res=de(ro+rd*t);
    trap=res.y;steps=i;
    if(res.x<0.0012||t>5.0)break;
    t+=res.x*0.85;
  }}
  vec3 col=vec3({a[0]},{a[1]},{a[2]});
  if(t<5.0){{
    vec3 p=ro+rd*t;
    vec3 n=calcN(p);
    float ao=1.0-float(steps)/76.0;
    float fres=pow(1.0-max(dot(n,-rd),0.0),3.0);
    float diff=max(dot(n,normalize(vec3(0.6,0.9,-0.5))),0.0);
    vec3 orbit=mix(vec3({b[0]},{b[1]},{b[2]}),vec3({c[0]},{c[1]},{c[2]}),clamp(trap*1.8,0.0,1.0));
    col=orbit*(diff*0.8+0.18)*ao+vec3({c[0]},{c[1]},{c[2]})*fres*1.2;
  }}else{{
    col+=vec3({b[0]},{b[1]},{b[2]})*0.18*exp(-length(uv)*2.5);
  }}
  col=pow(clamp(col,0.0,1.0),vec3(0.85));
  gl_FragColor=vec4(col,1.0);
}}"""
    title = f"8K {th['name']} Mandelbulb 3D {tag}"
    return title, wrap_html(title, webgl_shader_app(frag))


def arch_2_liquid_chrome_metaballs(th: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    blobs = rng.randint(6, 9)
    a, b, c = th["a"], th["b"], th["c"]
    frag = f"""
float smin(float a,float b,float k){{float h=clamp(0.5+0.5*(b-a)/k,0.0,1.0);return mix(b,a,h)-k*h*(1.0-h);}}
float map(vec3 p){{
  float t=u_time*0.75;
  float d=10.0;
  for(int i=0;i<{blobs};i++){{
    float fi=float(i);
    vec3 pos=vec3(sin(t*0.9+fi*1.7)*0.85,cos(t*0.7+fi*2.3)*0.95,sin(t*0.6+fi*3.1)*0.65);
    if(i==0)pos=mix(pos,vec3((u_touch.x-0.5)*1.8,(u_touch.y-0.5)*2.0,0.0),0.75);
    float r=0.28+0.12*sin(fi*2.1+t);
    d=smin(d,length(p-pos)-r,0.45);
  }}
  return d;
}}
vec3 calcN(vec3 p){{vec2 e=vec2(0.002,0.0);return normalize(vec3(map(p+e.xyy)-map(p-e.xyy),map(p+e.yxy)-map(p-e.yxy),map(p+e.yyx)-map(p-e.yyx)));}}
vec3 env(vec3 r){{
  float s=0.5+0.5*sin(r.y*6.0+r.x*3.0+u_time*0.5);
  vec3 e=mix(vec3({a[0]},{a[1]},{a[2]}),vec3({b[0]},{b[1]},{b[2]}),smoothstep(0.1,0.9,s));
  e+=vec3({c[0]},{c[1]},{c[2]})*pow(max(dot(r,normalize(vec3(0.4,0.8,-0.4))),0.0),10.0)*1.6;
  return e;
}}
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  vec3 ro=vec3(0.0,0.0,-3.2);
  vec3 rd=normalize(vec3(uv,1.4));
  float t=0.0;
  for(int i=0;i<68;i++){{float d=map(ro+rd*t);if(d<0.002||t>8.0)break;t+=d;}}
  vec3 col=env(rd)*0.22;
  if(t<8.0){{
    vec3 p=ro+rd*t;
    vec3 n=calcN(p);
    vec3 r=reflect(rd,n);
    float fres=pow(1.0-max(dot(n,-rd),0.0),4.0);
    vec3 irid=0.5+0.5*cos(6.283*(fres*0.8+vec3(0.0,0.33,0.67)+u_time*0.08));
    col=env(r)*(0.75+0.5*irid)+vec3({c[0]},{c[1]},{c[2]})*fres*1.3;
  }}
  col=pow(clamp(col,0.0,1.0),vec3(0.88));
  gl_FragColor=vec4(col,1.0);
}}"""
    title = f"8K {th['name']} Liquid Chrome {tag}"
    return title, wrap_html(title, webgl_shader_app(frag))


def arch_3_volumetric_nebula(th: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    density_scale = round(rng.uniform(1.6, 2.5), 2)
    a, b, c = th["a"], th["b"], th["c"]
    frag = f"""
float hash(vec3 p){{p=fract(p*0.3183099+0.1);p*=17.0;return fract(p.x*p.y*p.z*(p.x+p.y+p.z));}}
float noise(vec3 x){{
  vec3 i=floor(x),f=fract(x);f=f*f*(3.0-2.0*f);
  return mix(mix(mix(hash(i+vec3(0,0,0)),hash(i+vec3(1,0,0)),f.x),
                 mix(hash(i+vec3(0,1,0)),hash(i+vec3(1,1,0)),f.x),f.y),
             mix(mix(hash(i+vec3(0,0,1)),hash(i+vec3(1,0,1)),f.x),
                 mix(hash(i+vec3(0,1,1)),hash(i+vec3(1,1,1)),f.x),f.y),f.z);
}}
float fbm(vec3 p){{float v=0.0,a=0.5;for(int i=0;i<4;i++){{v+=a*noise(p);p=p*2.05+0.17;a*=0.5;}}return v;}}
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  vec3 ro=vec3((u_touch.x-0.5)*1.5,(u_touch.y-0.5)*1.5,u_time*0.45);
  vec3 rd=normalize(vec3(uv,1.1));
  vec3 sum=vec3(0.0);float trans=1.0;
  for(int i=0;i<42;i++){{
    float fi=float(i);
    vec3 p=ro+rd*(0.4+fi*0.14);
    float d=fbm(p*{density_scale}+vec3(0.0,0.0,u_time*0.1));
    float dens=max(d-0.42,0.0)*1.9;
    if(dens>0.01){{
      vec3 c_loc=mix(vec3({b[0]},{b[1]},{b[2]}),vec3({c[0]},{c[1]},{c[2]}),smoothstep(0.4,0.85,d));
      sum+=trans*c_loc*dens*0.18;
      trans*=exp(-dens*0.22);
      if(trans<0.02)break;
    }}
  }}
  float star=pow(hash(floor(vec3(uv*220.0,1.0))),28.0)*2.5;
  vec3 col=vec3({a[0]},{a[1]},{a[2]})+sum+vec3(0.9,0.95,1.0)*star*trans;
  col=pow(clamp(col,0.0,1.0),vec3(0.85));
  gl_FragColor=vec4(col,1.0);
}}"""
    title = f"8K {th['name']} Volumetric Nebula {tag}"
    return title, wrap_html(title, webgl_shader_app(frag))


def arch_4_ocean_caustics(th: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    chop = round(rng.uniform(0.14, 0.28), 2)
    a, b, c = th["a"], th["b"], th["c"]
    frag = f"""
float wave(vec2 p){{
  float h=0.0;float t=u_time*1.3;
  h+=sin(p.x*2.1+t)*cos(p.y*1.7-t)*0.5;
  h+=sin(p.x*4.3-t*1.4+p.y*2.9)*0.25;
  h+=cos(p.x*7.1+p.y*6.3+t*2.1)*0.12;
  return h*{chop};
}}
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  vec3 ro=vec3((u_touch.x-0.5)*2.0,1.35+(u_touch.y-0.5)*0.6,u_time*0.9);
  vec3 rd=normalize(vec3(uv.x,uv.y-0.32,1.1));
  vec3 col=mix(vec3({a[0]},{a[1]},{a[2]}),vec3({c[0]},{c[1]},{c[2]})*0.45,exp(-max(rd.y,0.0)*4.5));
  if(rd.y<-0.01){{
    float t=(0.0-ro.y)/rd.y;
    for(int i=0;i<10;i++){{vec3 p=ro+rd*t;t+=(p.y-wave(p.xz))*0.65;}}
    vec3 p=ro+rd*t;
    vec2 e=vec2(0.03,0.0);
    vec3 n=normalize(vec3(wave(p.xz-e.xy)-wave(p.xz+e.xy),0.06,wave(p.xz-e.yx)-wave(p.xz+e.yx)));
    vec3 r=reflect(rd,n);
    float fres=pow(1.0-max(dot(n,-rd),0.0),4.0);
    float caus=pow(abs(sin(p.x*3.5+wave(p.xz)*6.0)+cos(p.z*3.5-u_time)),3.0)*0.18;
    vec3 water=mix(vec3({a[0]},{a[1]},{a[2]}),vec3({b[0]},{b[1]},{b[2]}),0.45)+caus*vec3({c[0]},{c[1]},{c[2]});
    vec3 skyR=mix(vec3({b[0]},{b[1]},{b[2]})*0.6,vec3({c[0]},{c[1]},{c[2]}),smoothstep(0.0,0.4,r.y));
    col=mix(water,skyR,fres);
    col=mix(col,vec3({a[0]},{a[1]},{a[2]}),1.0-exp(-t*0.06));
  }}
  col=pow(clamp(col,0.0,1.0),vec3(0.88));
  gl_FragColor=vec4(col,1.0);
}}"""
    title = f"8K {th['name']} Caustic Ocean {tag}"
    return title, wrap_html(title, webgl_shader_app(frag))


def arch_5_dyson_megastructure(th: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    cell = round(rng.uniform(1.8, 2.6), 2)
    a, b, c = th["a"], th["b"], th["c"]
    frag = f"""
mat2 rot(float a){{float s=sin(a),c=cos(a);return mat2(c,-s,s,c);}}
float sdBox(vec3 p,vec3 b){{vec3 q=abs(p)-b;return length(max(q,0.0))+min(max(q.x,max(q.y,q.z)),0.0);}}
float map(vec3 p){{
  vec3 q=p;
  q.z=mod(q.z+u_time*1.2,{cell})-{cell}*0.5;
  q.xy*=rot(floor((p.z+u_time*1.2)/{cell})*0.45+u_time*0.15);
  vec3 a=abs(q);
  float ring=abs(length(q.xy)-0.95)-0.08;
  float pillars=sdBox(vec3(a.x-0.75,a.y-0.75,q.z),vec3(0.14,0.14,0.65));
  float gates=sdBox(q,vec3(1.1,0.12,0.12));
  return min(min(pillars,gates),max(ring,abs(q.z)-0.16));
}}
vec3 calcN(vec3 p){{vec2 e=vec2(0.002,0.0);return normalize(vec3(map(p+e.xyy)-map(p-e.xyy),map(p+e.yxy)-map(p-e.yxy),map(p+e.yyx)-map(p-e.yyx)));}}
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  vec3 ro=vec3((u_touch.x-0.5)*0.55,(u_touch.y-0.5)*0.55,0.0);
  vec3 rd=normalize(vec3(uv,1.2));
  float t=0.0,glow=0.0;
  for(int i=0;i<72;i++){{
    float d=map(ro+rd*t);
    glow+=0.01/(0.02+abs(d));
    if(d<0.002||t>18.0)break;
    t+=d*0.8;
  }}
  vec3 col=vec3({a[0]},{a[1]},{a[2]});
  if(t<18.0){{
    vec3 p=ro+rd*t;
    vec3 n=calcN(p);
    float diff=max(dot(n,normalize(vec3(0.4,0.7,-0.8))),0.0);
    float edge=pow(1.0-max(dot(n,-rd),0.0),3.0);
    col=vec3(0.08,0.1,0.14)*(diff+0.2)+vec3({b[0]},{b[1]},{b[2]})*edge*1.4;
  }}
  col+=vec3({c[0]},{c[1]},{c[2]})*glow*0.028;
  col=mix(col,vec3({a[0]},{a[1]},{a[2]}),1.0-exp(-t*0.09));
  gl_FragColor=vec4(pow(clamp(col,0.0,1.0),vec3(0.86)),1.0);
}}"""
    title = f"8K {th['name']} Dyson Vault {tag}"
    return title, wrap_html(title, webgl_shader_app(frag))


def arch_6_gravitational_wormhole(th: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    tilt = round(rng.uniform(0.22, 0.45), 2)
    a, b, c = th["a"], th["b"], th["c"]
    frag = f"""
float hash(vec2 p){{return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}}
float noise(vec2 p){{vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);}}
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  vec3 ro=vec3(0.0,0.6+(u_touch.y-0.5)*1.2,-3.6);
  vec3 rd=normalize(vec3(uv.x+(u_touch.x-0.5)*0.4,uv.y-{tilt}*0.4,1.35));
  vec3 p=ro,col=vec3(0.0);float hit=0.0;
  for(int i=0;i<84;i++){{
    float r=length(p);
    if(r<0.42){{hit=1.0;break;}}
    vec3 acc=-p*(0.42/(r*r*r+0.02));
    rd=normalize(rd+acc*0.08);
    p+=rd*0.08;
    // Relativistic accretion disk
    float diskD=abs(p.y);
    if(diskD<0.12&&r>0.55&&r<2.3){{
      float ang=atan(p.z,p.x)+u_time*1.6/(r+0.3);
      float n=noise(vec2(r*5.0,ang*3.0));
      float band=exp(-diskD*24.0)*smoothstep(0.55,0.85,r)*smoothstep(2.3,1.2,r);
      vec3 dcol=mix(vec3({b[0]},{b[1]},{b[2]}),vec3({c[0]},{c[1]},{c[2]}),n);
      col+=dcol*band*(0.16+0.25*n);
    }}
  }}
  if(hit<0.5){{
    float st=pow(hash(floor(rd.xy*180.0)),24.0)*2.0;
    col+=vec3({a[0]},{a[1]},{a[2]})+vec3(0.9,0.95,1.0)*st;
  }}
  col+=vec3({b[0]},{b[1]},{b[2]})*0.25*exp(-length(uv)*3.5)*(1.0-hit);
  gl_FragColor=vec4(pow(clamp(col,0.0,1.0),vec3(0.85)),1.0);
}}"""
    title = f"8K {th['name']} Singularity Lens {tag}"
    return title, wrap_html(title, webgl_shader_app(frag))


def arch_7_reaction_diffusion_fbo(th: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    feed = round(rng.uniform(0.032, 0.056), 4)
    kill = round(rng.uniform(0.058, 0.065), 4)
    b, c = th["b"], th["c"]
    js = f"""(()=>{{
const cv=document.getElementById('c');
const gl=cv.getContext('webgl',{{antialias:false,preserveDrawingBuffer:true,powerPreference:'high-performance'}});
if(!gl)return;
const S=256;
const vs='attribute vec2 p;varying vec2 v;void main(){{v=p*0.5+0.5;gl_Position=vec4(p,0.0,1.0);}}';
const simFs=`precision highp float;varying vec2 v;uniform sampler2D u_tex;uniform vec2 u_px;uniform vec2 u_touch;uniform float u_act;
void main(){{
  vec2 ab=texture2D(u_tex,v).rg;
  vec2 lap=texture2D(u_tex,v+vec2(u_px.x,0)).rg*0.2+texture2D(u_tex,v-vec2(u_px.x,0)).rg*0.2
          +texture2D(u_tex,v+vec2(0,u_px.y)).rg*0.2+texture2D(u_tex,v-vec2(0,u_px.y)).rg*0.2
          +texture2D(u_tex,v+u_px).rg*0.05+texture2D(u_tex,v-u_px).rg*0.05
          +texture2D(u_tex,v+vec2(u_px.x,-u_px.y)).rg*0.05+texture2D(u_tex,v+vec2(-u_px.x,u_px.y)).rg*0.05-ab;
  float a=ab.x,b=ab.y,abb=a*b*b;
  float na=clamp(a+(1.0*lap.x-abb+{feed}*(1.0-a))*0.9,0.0,1.0);
  float nb=clamp(b+(0.5*lap.y+abb-({kill}+{feed})*b)*0.9,0.0,1.0);
  if(u_act>0.5&&length(v-u_touch)<0.045)nb=0.9;
  gl_FragColor=vec4(na,nb,0.0,1.0);
}}`;
const dispFs=`precision highp float;varying vec2 v;uniform sampler2D u_tex;uniform vec2 u_px;
void main(){{
  float h=texture2D(u_tex,v).g;
  float hx=texture2D(u_tex,v+vec2(u_px.x,0)).g-texture2D(u_tex,v-vec2(u_px.x,0)).g;
  float hy=texture2D(u_tex,v+vec2(0,u_px.y)).g-texture2D(u_tex,v-vec2(0,u_px.y)).g;
  vec3 n=normalize(vec3(-hx*8.0,-hy*8.0,1.0));
  float spec=pow(max(dot(n,normalize(vec3(0.4,0.6,0.7))),0.0),18.0);
  vec3 col=mix(vec3(0.02,0.03,0.06),vec3({b[0]},{b[1]},{b[2]}),smoothstep(0.08,0.45,h));
  col+=vec3({c[0]},{c[1]},{c[2]})*spec*1.2;
  gl_FragColor=vec4(col,1.0);
}}`;
function mkP(fs){{const p=gl.createProgram();
  function cs(t,s){{const x=gl.createShader(t);gl.shaderSource(x,s);gl.compileShader(x);return x;}}
  gl.attachShader(p,cs(gl.VERTEX_SHADER,vs));gl.attachShader(p,cs(gl.FRAGMENT_SHADER,fs));gl.linkProgram(p);return p;}}
const simP=mkP(simFs),dispP=mkP(dispFs);
const buf=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,buf);
gl.bufferData(gl.ARRAY_BUFFER,new Float32Array([-1,-1,1,-1,-1,1,1,1]),gl.STATIC_DRAW);
const init=new Uint8Array(S*S*4);
for(let i=0;i<S*S;i++){{init[i*4]=255;init[i*4+1]=0;init[i*4+3]=255;}}
for(let k=0;k<18;k++){{const cx=Math.floor(Math.random()*S),cy=Math.floor(Math.random()*S);
  for(let dy=-4;dy<=4;dy++)for(let dx=-4;dx<=4;dx++){{const x=(cx+dx+S)%S,y=(cy+dy+S)%S;init[(y*S+x)*4+1]=230;}}}}
function mkT(d){{const t=gl.createTexture();gl.bindTexture(gl.TEXTURE_2D,t);
  gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MIN_FILTER,gl.LINEAR);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_MAG_FILTER,gl.LINEAR);
  gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_WRAP_S,gl.REPEAT);gl.texParameteri(gl.TEXTURE_2D,gl.TEXTURE_WRAP_T,gl.REPEAT);
  gl.texImage2D(gl.TEXTURE_2D,0,gl.RGBA,S,S,0,gl.RGBA,gl.UNSIGNED_BYTE,d);return t;}}
const tex=[mkT(init),mkT(null)];
const fbo=tex.map(t=>{{const f=gl.createFramebuffer();gl.bindFramebuffer(gl.FRAMEBUFFER,f);
  gl.framebufferTexture2D(gl.FRAMEBUFFER,gl.COLOR_ATTACHMENT0,gl.TEXTURE_2D,t,0);return f;}});
let cur=0,tx=0.5,ty=0.5,act=0,paused=false;
function resize(){{const dpr=Math.min(window.devicePixelRatio||1,3.0);cv.width=Math.floor((window.innerWidth||412)*dpr);cv.height=Math.floor((window.innerHeight||915)*dpr);}}
resize();window.addEventListener('resize',resize);
function setT(e){{const t=e.touches?e.touches[0]:e;if(!t)return;tx=t.clientX/(window.innerWidth||1);ty=1.0-(t.clientY/(window.innerHeight||1));act=1;}}
window.addEventListener('touchstart',setT,{{passive:true}});window.addEventListener('touchmove',setT,{{passive:true}});
window.addEventListener('touchend',()=>{{act=0;}},{{passive:true}});
document.addEventListener('visibilitychange',()=>{{paused=document.hidden;}});
function draw(){{
  requestAnimationFrame(draw);if(paused)return;
  gl.useProgram(simP);
  const lp=gl.getAttribLocation(simP,'p');gl.enableVertexAttribArray(lp);gl.vertexAttribPointer(lp,2,gl.FLOAT,false,0,0);
  gl.uniform2f(gl.getUniformLocation(simP,'u_px'),1/S,1/S);
  gl.uniform2f(gl.getUniformLocation(simP,'u_touch'),tx,ty);
  gl.viewport(0,0,S,S);
  for(let i=0;i<8;i++){{
    gl.uniform1f(gl.getUniformLocation(simP,'u_act'),i===0?act:0);
    gl.bindFramebuffer(gl.FRAMEBUFFER,fbo[1-cur]);
    gl.bindTexture(gl.TEXTURE_2D,tex[cur]);
    gl.drawArrays(gl.TRIANGLE_STRIP,0,4);cur=1-cur;
  }}
  gl.bindFramebuffer(gl.FRAMEBUFFER,null);gl.viewport(0,0,cv.width,cv.height);
  gl.useProgram(dispP);
  const dp=gl.getAttribLocation(dispP,'p');gl.enableVertexAttribArray(dp);gl.vertexAttribPointer(dp,2,gl.FLOAT,false,0,0);
  gl.uniform2f(gl.getUniformLocation(dispP,'u_px'),1/S,1/S);
  gl.bindTexture(gl.TEXTURE_2D,tex[cur]);
  gl.drawArrays(gl.TRIANGLE_STRIP,0,4);
}}
requestAnimationFrame(draw);}})();"""
    title = f"8K {th['name']} Living Turing Coral {tag}"
    return title, wrap_html(title, js)


def arch_8_voronoi_crystal_geode(th: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    scale = round(rng.uniform(2.5, 4.0), 2)
    a, b, c = th["a"], th["b"], th["c"]
    frag = f"""
vec3 hash3(vec3 p){{p=vec3(dot(p,vec3(127.1,311.7,74.7)),dot(p,vec3(269.5,183.3,246.1)),dot(p,vec3(113.5,271.9,124.6)));return fract(sin(p)*43758.5453);}}
vec2 voronoi3(vec3 x){{
  vec3 n=floor(x),f=fract(x);
  float m1=8.0,m2=8.0;
  for(int k=-1;k<=1;k++)for(int j=-1;j<=1;j++)for(int i=-1;i<=1;i++){{
    vec3 g=vec3(float(i),float(j),float(k));
    vec3 o=hash3(n+g);
    o=0.5+0.45*sin(u_time*0.6+6.2831*o);
    vec3 r=g-f+o;
    float d=dot(r,r);
    if(d<m1){{m2=m1;m1=d;}}else if(d<m2){{m2=d;}}
  }}
  return vec2(sqrt(m1),sqrt(m2)-sqrt(m1));
}}
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  vec3 p=vec3(uv*{scale}+(u_touch-0.5)*1.2,u_time*0.18);
  vec2 v=voronoi3(p);
  vec2 vx=voronoi3(p+vec3(0.02,0.0,0.0));
  vec2 vy=voronoi3(p+vec3(0.0,0.02,0.0));
  vec3 n=normalize(vec3((v.x-vx.x)*18.0,(v.x-vy.x)*18.0,1.0));
  float rim=exp(-v.y*16.0);
  float spec=pow(max(dot(n,normalize(vec3(0.4,0.7,0.6))),0.0),22.0);
  vec3 col=mix(vec3({a[0]},{a[1]},{a[2]}),vec3({b[0]},{b[1]},{b[2]})*0.7,v.x);
  col+=vec3({c[0]},{c[1]},{c[2]})*rim*1.45+vec3(1.0)*spec*0.65;
  gl_FragColor=vec4(pow(clamp(col,0.0,1.0),vec3(0.88)),1.0);
}}"""
    title = f"8K {th['name']} Voronoi Geode {tag}"
    return title, wrap_html(title, webgl_shader_app(frag))


def arch_9_torus_knot_refraction(th: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    p_k = rng.choice([2, 3])
    q_k = rng.choice([3, 5, 7])
    a, b, c = th["a"], th["b"], th["c"]
    frag = f"""
mat2 rot(float a){{float s=sin(a),c=cos(a);return mat2(c,-s,s,c);}}
float map(vec3 pos){{
  pos.xz*=rot(u_time*0.35+(u_touch.x-0.5)*3.0);
  pos.yz*=rot(u_time*0.22+(u_touch.y-0.5)*2.5);
  float r=length(pos.xz)-1.05;
  float a=atan(pos.z,pos.x);
  vec2 cp=vec2(r,pos.y);
  cp*=rot(a*{q_k}/{p_k}.0);
  cp.x=abs(cp.x)-0.34;
  return length(cp)-0.13;
}}
vec3 calcN(vec3 p){{vec2 e=vec2(0.002,0.0);return normalize(vec3(map(p+e.xyy)-map(p-e.xyy),map(p+e.yxy)-map(p-e.yxy),map(p+e.yyx)-map(p-e.yyx)));}}
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  vec3 ro=vec3(0.0,0.0,-3.1);
  vec3 rd=normalize(vec3(uv,1.35));
  float t=0.0,glow=0.0;
  for(int i=0;i<72;i++){{float d=map(ro+rd*t);glow+=0.01/(0.025+abs(d));if(d<0.002||t>7.0)break;t+=d*0.75;}}
  vec3 col=vec3({a[0]},{a[1]},{a[2]});
  if(t<7.0){{
    vec3 p=ro+rd*t;vec3 n=calcN(p);
    float fres=pow(1.0-max(dot(n,-rd),0.0),3.5);
    float spec=pow(max(dot(reflect(rd,n),normalize(vec3(0.5,0.8,-0.5))),0.0),24.0);
    col=mix(vec3({b[0]},{b[1]},{b[2]}),vec3({c[0]},{c[1]},{c[2]}),fres)+vec3(1.0)*spec*0.8;
  }}
  col+=vec3({b[0]},{b[1]},{b[2]})*glow*0.03;
  gl_FragColor=vec4(pow(clamp(col,0.0,1.0),vec3(0.86)),1.0);
}}"""
    title = f"8K {th['name']} Torus Knot {p_k}x{q_k} {tag}"
    return title, wrap_html(title, webgl_shader_app(frag))


ARCHS = [
    arch_0_gyroid_cathedral,
    arch_1_mandelbulb_fractal,
    arch_2_liquid_chrome_metaballs,
    arch_3_volumetric_nebula,
    arch_4_ocean_caustics,
    arch_5_dyson_megastructure,
    arch_6_gravitational_wormhole,
    arch_7_reaction_diffusion_fbo,
    arch_8_voronoi_crystal_geode,
    arch_9_torus_knot_refraction,
]


def generate_batch(seed_str: str, tag: str) -> list[dict]:
    rng = random.Random(seed_str)
    themes = THEMES[:]
    rng.shuffle(themes)
    archs = ARCHS[:]
    rng.shuffle(archs)

    batch = []
    for idx in range(10):
        title, html = archs[idx](themes[idx], rng, tag)
        batch.append({
            "title": title,
            "codeType": "SINGLE_HTML",
            "htmlCode": html,
            "cssCode": "",
            "jsCode": "",
            "pythonCode": "",
            "glslCode": "",
            "targetFps": 60,
            "touchEnabled": True,
            "isLocked": False,
            "isPremium": False,
            "category": "Daily",
        })
    return batch


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--sync-dat", required=True, help="Path to existing/output sync.dat")
    parser.add_argument("--out-json", default="", help="Optional path to also write decrypted feed.json")
    parser.add_argument("--max-items", type=int, default=30, help="Max dailyWallpapers to retain")
    args = parser.parse_args()

    now_utc = datetime.datetime.now(datetime.timezone.utc)
    now_ist = now_utc + datetime.timedelta(hours=5, minutes=30)
    tag = now_ist.strftime("%d%b-%H%M")
    seed_str = now_utc.strftime("%Y-%m-%d-%H-%M")

    key = derive_key()
    data = decrypt_sync(args.sync_dat, key)
    new_wallpapers = generate_batch(seed_str, tag)
    new_titles = {w["title"] for w in new_wallpapers}

    existing = [w for w in data.get("dailyWallpapers", []) if w.get("title") not in new_titles]
    data["dailyWallpapers"] = (new_wallpapers + existing)[: args.max_items]

    out_bytes = encrypt_sync(data, args.sync_dat, key)
    verified = decrypt_sync(args.sync_dat, key)

    if args.out_json:
        with open(args.out_json, "w", encoding="utf-8") as f:
            json.dump(verified, f, indent=2, ensure_ascii=False)
            f.write("\n")

    print(f"Generated 10 advanced 8K wallpapers ({tag}), total={len(verified['dailyWallpapers'])}, bytes={out_bytes}")
    for w in new_wallpapers:
        print(f"  - {w['title']}")


if __name__ == "__main__":
    main()
