#!/usr/bin/env python3
"""
Generates 10 radically different 8K-crisp interactive SINGLE_HTML live wallpapers
and updates CodeWall-Studio's encrypted sync.dat feed.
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


PALETTES = [
    {"name": "Cyber", "bg": "#03050c", "c1": "#00f0ff", "c2": "#ff1e8a", "c3": "#7b2cbf", "rgb1": [0.0, 0.94, 1.0], "rgb2": [1.0, 0.12, 0.54], "rgb3": [0.48, 0.17, 0.75]},
    {"name": "Solar", "bg": "#090304", "c1": "#ffb703", "c2": "#fb5607", "c3": "#ff006e", "rgb1": [1.0, 0.72, 0.01], "rgb2": [0.98, 0.34, 0.03], "rgb3": [1.0, 0.0, 0.43]},
    {"name": "Biolume", "bg": "#020b09", "c1": "#00f5d4", "c2": "#00bbf9", "c3": "#9b5de5", "rgb1": [0.0, 0.96, 0.83], "rgb2": [0.0, 0.73, 0.98], "rgb3": [0.61, 0.36, 0.9]},
    {"name": "Ultraviolet", "bg": "#05020e", "c1": "#c77dff", "c2": "#7209b7", "c3": "#4cc9f0", "rgb1": [0.78, 0.49, 1.0], "rgb2": [0.45, 0.04, 0.72], "rgb3": [0.3, 0.79, 0.94]},
    {"name": "Emerald", "bg": "#020a05", "c1": "#38b000", "c2": "#80ffdb", "c3": "#0077b6", "rgb1": [0.22, 0.69, 0.0], "rgb2": [0.5, 1.0, 0.86], "rgb3": [0.0, 0.47, 0.71]},
    {"name": "Crimson", "bg": "#0b0205", "c1": "#ff4d6d", "c2": "#ffccd5", "c3": "#590d22", "rgb1": [1.0, 0.3, 0.43], "rgb2": [1.0, 0.8, 0.84], "rgb3": [0.35, 0.05, 0.13]},
    {"name": "Arctic", "bg": "#020710", "c1": "#90e0ef", "c2": "#0077b6", "c3": "#caf0f8", "rgb1": [0.56, 0.88, 0.94], "rgb2": [0.0, 0.47, 0.71], "rgb3": [0.79, 0.94, 0.97]},
    {"name": "Sunset", "bg": "#0c0408", "c1": "#ff9e00", "c2": "#ff0054", "c3": "#390099", "rgb1": [1.0, 0.62, 0.0], "rgb2": [1.0, 0.0, 0.33], "rgb3": [0.22, 0.0, 0.6]},
    {"name": "Acid", "bg": "#040802", "c1": "#ccff00", "c2": "#00ffd5", "c3": "#ff00aa", "rgb1": [0.8, 1.0, 0.0], "rgb2": [0.0, 1.0, 0.84], "rgb3": [1.0, 0.0, 0.67]},
    {"name": "Gold", "bg": "#080602", "c1": "#ffd166", "c2": "#06d6a0", "c3": "#118ab2", "rgb1": [1.0, 0.82, 0.4], "rgb2": [0.02, 0.84, 0.63], "rgb3": [0.07, 0.54, 0.7]},
]


def wrap_html(title: str, bg: str, body_js: str) -> str:
    return (
        f'<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"/>'
        f'<meta name="viewport" content="width=device-width,initial-scale=1.0,maximum-scale=1.0,user-scalable=no"/>'
        f'<title>{title}</title>'
        f'<style>*{{margin:0;padding:0;box-sizing:border-box}}html,body{{width:100%;height:100%;overflow:hidden;background:{bg};touch-action:none}}canvas{{display:block;width:100vw;height:100vh}}</style>'
        f'</head><body><canvas id="c"></canvas><script>{body_js}</script></body></html>'
    )


def webgl_wrapper(frag_body: str, uniforms_js: str) -> str:
    return f"""(()=>{{
const c=document.getElementById('c');
const gl=c.getContext('webgl',{{antialias:false,preserveDrawingBuffer:true,powerPreference:'high-performance'}});
if(!gl)return;
const vs='attribute vec2 p;void main(){{gl_Position=vec4(p,0.0,1.0);}}';
const fs=`precision highp float;
uniform vec2 u_res;uniform float u_time;uniform vec2 u_touch;
{frag_body}`;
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
{uniforms_js}
function resize(){{const dpr=Math.min(window.devicePixelRatio||1,3.0);c.width=Math.floor((window.innerWidth||412)*dpr);c.height=Math.floor((window.innerHeight||915)*dpr);gl.viewport(0,0,c.width,c.height);}}
resize();window.addEventListener('resize',resize);
let tx=0.5,ty=0.5,paused=false;
function setT(e){{const t=e.touches?e.touches[0]:e;if(!t)return;tx=t.clientX/(window.innerWidth||1);ty=1.0-(t.clientY/(window.innerHeight||1));}}
window.addEventListener('touchstart',setT,{{passive:true}});
window.addEventListener('touchmove',setT,{{passive:true}});
window.addEventListener('pointermove',setT,{{passive:true}});
document.addEventListener('visibilitychange',()=>{{paused=document.hidden;}});
const st=performance.now();
function loop(now){{requestAnimationFrame(loop);if(paused)return;
gl.uniform2f(uRes,c.width,c.height);gl.uniform1f(uTime,(now-st)*0.001);gl.uniform2f(uTouch,tx,ty);
gl.drawArrays(gl.TRIANGLE_STRIP,0,4);}}
requestAnimationFrame(loop);}})();"""


def canvas2d_wrapper(init_and_draw_js: str) -> str:
    return f"""(()=>{{
const c=document.getElementById('c'),ctx=c.getContext('2d');
let W=0,H=0,dpr=1,tx=0.5,ty=0.5,tActive=false,paused=false;
function resize(){{dpr=Math.min(window.devicePixelRatio||1,3.0);W=window.innerWidth||412;H=window.innerHeight||915;c.width=Math.floor(W*dpr);c.height=Math.floor(H*dpr);ctx.setTransform(dpr,0,0,dpr,0,0);}}
resize();window.addEventListener('resize',resize);
function setT(e){{const t=e.touches?e.touches[0]:e;if(!t)return;tx=t.clientX/W;ty=t.clientY/H;tActive=true;}}
window.addEventListener('touchstart',setT,{{passive:true}});
window.addEventListener('touchmove',setT,{{passive:true}});
window.addEventListener('pointermove',setT,{{passive:true}});
window.addEventListener('touchend',()=>{{tActive=false;}},{{passive:true}});
document.addEventListener('visibilitychange',()=>{{paused=document.hidden;}});
{init_and_draw_js}
}})();"""


def build_engine_0_kaleidoscope(pal: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    folds = rng.choice([5, 6, 7, 8, 10, 12])
    speed = round(rng.uniform(0.18, 0.42), 2)
    c1, c2, c3 = pal["rgb1"], pal["rgb2"], pal["rgb3"]
    frag = f"""
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  uv+=(u_touch-0.5)*0.25;
  float t=u_time*{speed};
  vec3 col=vec3(0.0);
  for(float i=0.0;i<4.0;i++){{
    float a=atan(uv.y,uv.x)+t*(0.4+i*0.15);
    float r=length(uv);
    float seg=6.283185/{folds}.0;
    a=abs(mod(a,seg)-seg*0.5);
    uv=vec2(cos(a),sin(a))*r;
    uv=abs(uv)-0.36-0.06*sin(t+i);
    float d=length(uv)*exp(-r*0.8);
    float glow=0.014/(abs(sin(d*8.0+t))+0.008);
    vec3 tint=mix(vec3({c1[0]},{c1[1]},{c1[2]}),vec3({c2[0]},{c2[1]},{c2[2]}),0.5+0.5*sin(i*1.7+t));
    col+=tint*glow*0.22;
  }}
  col+=vec3({c3[0]},{c3[1]},{c3[2]})*0.18*exp(-length(uv)*2.5);
  gl_FragColor=vec4(col,1.0);
}}"""
    title = f"8K {pal['name']} Kaleidoscope {tag}"
    return title, wrap_html(title, pal["bg"], webgl_wrapper(frag, ""))


def build_engine_1_aurora_ferrofluid(pal: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    scale = round(rng.uniform(2.2, 3.8), 2)
    warp = round(rng.uniform(1.8, 3.2), 2)
    c1, c2, c3 = pal["rgb1"], pal["rgb2"], pal["rgb3"]
    frag = f"""
float hash(vec2 p){{return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}}
float noise(vec2 p){{vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);
  return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);}}
float fbm(vec2 p){{float v=0.0,a=0.5;for(int i=0;i<5;i++){{v+=a*noise(p);p*=2.03;a*=0.5;}}return v;}}
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  vec2 p=uv*{scale}+(u_touch-0.5)*0.6;
  float t=u_time*0.22;
  vec2 q=vec2(fbm(p+t),fbm(p+vec2(5.2,1.3)-t*0.7));
  float f=fbm(p+q*{warp}+vec2(sin(t),cos(t)));
  float ridge=1.0-abs(f*2.0-1.0);
  ridge=pow(ridge,3.0);
  vec3 col=mix(vec3({c3[0]},{c3[1]},{c3[2]})*0.25,vec3({c1[0]},{c1[1]},{c1[2]}),smoothstep(0.2,0.85,f));
  col+=vec3({c2[0]},{c2[1]},{c2[2]})*ridge*1.35;
  gl_FragColor=vec4(col,1.0);
}}"""
    title = f"8K {pal['name']} Liquid Aurora {tag}"
    return title, wrap_html(title, pal["bg"], webgl_wrapper(frag, ""))


def build_engine_2_cyber_horizon(pal: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    grid_spd = round(rng.uniform(1.2, 2.8), 2)
    c1, c2, c3 = pal["rgb1"], pal["rgb2"], pal["rgb3"]
    frag = f"""
void main(){{
  vec2 uv=(gl_FragCoord.xy-0.5*u_res)/min(u_res.x,u_res.y);
  float hy=0.08+(u_touch.y-0.5)*0.25;
  vec3 col=mix(vec3({c3[0]},{c3[1]},{c3[2]})*0.4,vec3(0.01,0.01,0.04),smoothstep(hy,0.65,uv.y));
  // Glowing sun/orb
  vec2 sunP=uv-vec2((u_touch.x-0.5)*0.3,hy+0.22);
  float sun=smoothstep(0.22,0.205,length(sunP));
  float scan=step(0.0,sin(uv.y*120.0-u_time*3.0))*0.4+0.6;
  col+=mix(vec3({c2[0]},{c2[1]},{c2[2]}),vec3({c1[0]},{c1[1]},{c1[2]}),smoothstep(0.0,0.4,uv.y))*sun*scan;
  col+=vec3({c2[0]},{c2[1]},{c2[2]})*exp(-length(sunP)*6.0)*0.6;
  // Perspective grid
  if(uv.y<hy){{
    float z=0.45/(hy-uv.y+0.001);
    vec2 g=vec2(uv.x*z,z+u_time*{grid_spd});
    vec2 gv=abs(fract(g)-0.5);
    float line=exp(-min(gv.x,gv.y)*22.0);
    col+=vec3({c1[0]},{c1[1]},{c1[2]})*line*exp(-z*0.08)*1.2;
  }}
  col+=vec3({c1[0]},{c1[1]},{c1[2]})*exp(-abs(uv.y-hy)*45.0)*1.1;
  gl_FragColor=vec4(col,1.0);
}}"""
    title = f"8K {pal['name']} Horizon Grid {tag}"
    return title, wrap_html(title, pal["bg"], webgl_wrapper(frag, ""))


def build_engine_3_flow_field(pal: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    count = rng.randint(240, 340)
    freq = round(rng.uniform(0.003, 0.007), 4)
    js = f"""
const N={count},cols=['{pal["c1"]}','{pal["c2"]}','{pal["c3"]}'];
const pts=Array.from({{length:N}},(_,i)=>({{x:Math.random()*2000,y:Math.random()*2000,c:cols[i%3],sp:1.2+Math.random()*1.8}}));
let t=0;
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.008;
  ctx.fillStyle='rgba(3,5,12,0.06)';ctx.fillRect(0,0,W,H);
  for(let i=0;i<N;i++){{
    const p=pts[i];
    const ang=Math.sin(p.x*{freq}+t)*Math.cos(p.y*{freq}-t)*Math.PI*2.5;
    let vx=Math.cos(ang)*p.sp,vy=Math.sin(ang)*p.sp;
    if(tActive){{const dx=tx*W-p.x,dy=ty*H-p.y,d=Math.hypot(dx,dy)+1;if(d<180){{vx-=dy/d*2.5;vy+=dx/d*2.5;}}}}
    const nx=p.x+vx,ny=p.y+vy;
    ctx.strokeStyle=p.c;ctx.lineWidth=1.4;ctx.beginPath();ctx.moveTo(p.x,p.y);ctx.lineTo(nx,ny);ctx.stroke();
    p.x=nx;p.y=ny;
    if(p.x<0||p.x>W||p.y<0||p.y>H){{p.x=Math.random()*W;p.y=Math.random()*H;}}
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K {pal['name']} Silk Currents {tag}"
    return title, wrap_html(title, pal["bg"], canvas2d_wrapper(js))


def build_engine_4_orbital_constellation(pal: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    rings = rng.randint(5, 8)
    orbs = rng.randint(40, 65)
    js = f"""
const R={rings},M={orbs},cols=['{pal["c1"]}','{pal["c2"]}','{pal["c3"]}'];
const bodies=Array.from({{length:M}},(_,i)=>({{r:35+(i%R)*((Math.min(412,915)*0.45)/R),a:Math.random()*6.28,sp:(0.004+0.012/(1+(i%R)))*(i%2?1:-1),sz:1.5+Math.random()*2.5,c:cols[i%3]}}));
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  ctx.fillStyle='rgba(3,5,12,0.12)';ctx.fillRect(0,0,W,H);
  const cx=W*(0.5+(tx-0.5)*0.22),cy=H*(0.5+(ty-0.5)*0.22);
  const sc=Math.min(W,H)/420;
  for(let r=1;r<=R;r++){{ctx.strokeStyle='rgba(255,255,255,0.05)';ctx.lineWidth=1;ctx.beginPath();ctx.arc(cx,cy,r*(180/R)*sc,0,6.283);ctx.stroke();}}
  const pos=[];
  for(let i=0;i<M;i++){{
    const b=bodies[i];b.a+=b.sp;
    const x=cx+Math.cos(b.a)*b.r*sc,y=cy+Math.sin(b.a)*b.r*sc;
    pos.push([x,y,b.c]);
    ctx.fillStyle=b.c;ctx.beginPath();ctx.arc(x,y,b.sz,0,6.283);ctx.fill();
  }}
  for(let i=0;i<M;i++){{for(let j=i+1;j<M;j++){{
    const d=Math.hypot(pos[i][0]-pos[j][0],pos[i][1]-pos[j][1]);
    if(d<85){{ctx.strokeStyle=pos[i][2];ctx.globalAlpha=(1-d/85)*0.35;ctx.beginPath();ctx.moveTo(pos[i][0],pos[i][1]);ctx.lineTo(pos[j][0],pos[j][1]);ctx.stroke();}}
  }}}}
  ctx.globalAlpha=1;
}}
requestAnimationFrame(loop);"""
    title = f"8K {pal['name']} Orbital Nexus {tag}"
    return title, wrap_html(title, pal["bg"], canvas2d_wrapper(js))


def build_engine_5_strange_attractor(pal: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    a = round(rng.uniform(-1.9, -1.2), 2)
    b = round(rng.uniform(1.2, 2.0), 2)
    c_val = round(rng.uniform(0.6, 1.4), 2)
    d_val = round(rng.uniform(0.7, 1.5), 2)
    js = f"""
let x=0.1,y=0.1,t=0;
const cols=['{pal["c1"]}','{pal["c2"]}','{pal["c3"]}'];
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.004;
  ctx.fillStyle='rgba(3,5,12,0.035)';ctx.fillRect(0,0,W,H);
  const A={a}+Math.sin(t)*0.15+(tx-0.5)*0.4;
  const B={b}+Math.cos(t*0.8)*0.15+(ty-0.5)*0.4;
  const sc=Math.min(W,H)*0.21;
  for(let i=0;i<1800;i++){{
    const nx=Math.sin(A*y)+{c_val}*Math.cos(A*x);
    const ny=Math.sin(B*x)+{d_val}*Math.cos(B*y);
    x=nx;y=ny;
    ctx.fillStyle=cols[i%3];
    ctx.fillRect(W*0.5+x*sc,H*0.5+y*sc,1.1,1.1);
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K {pal['name']} Clifford Attractor {tag}"
    return title, wrap_html(title, pal["bg"], canvas2d_wrapper(js))


def build_engine_6_cymatics_lissajous(pal: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    fx = rng.randint(2, 5)
    fy = rng.randint(3, 7)
    js = f"""
let t=0;const cols=['{pal["c1"]}','{pal["c2"]}','{pal["c3"]}'];
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.018;
  ctx.fillStyle='rgba(3,5,12,0.14)';ctx.fillRect(0,0,W,H);
  const rx=W*0.38,ry=H*0.34;
  for(let k=0;k<6;k++){{
    ctx.beginPath();ctx.strokeStyle=cols[k%3];ctx.lineWidth=1.8;
    const ph=t+k*0.35,mx={fx}+(tx-0.5)*2.0,my={fy}+(ty-0.5)*2.0;
    for(let a=0;a<=6.29;a+=0.025){{
      const x=W*0.5+Math.sin(a*mx+ph)*rx*Math.cos(a*0.5+t*0.2);
      const y=H*0.5+Math.sin(a*my)*ry;
      if(a===0)ctx.moveTo(x,y);else ctx.lineTo(x,y);
    }}
    ctx.stroke();
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K {pal['name']} Harmonic Cymatics {tag}"
    return title, wrap_html(title, pal["bg"], canvas2d_wrapper(js))


def build_engine_7_3d_polyhedra(pal: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    rings = rng.randint(3, 5)
    js = f"""
let t=0;const cols=['{pal["c1"]}','{pal["c2"]}','{pal["c3"]}'];
const pts=[];const N=14;
for(let i=0;i<N;i++){{const a=(i/N)*6.283;pts.push([Math.cos(a),Math.sin(a),0]);pts.push([Math.cos(a),0,Math.sin(a)]);pts.push([0,Math.cos(a),Math.sin(a)]);}}
function rot3(p,ax,ay){{
  let [x,y,z]=p;
  let y1=y*Math.cos(ax)-z*Math.sin(ax),z1=y*Math.sin(ax)+z*Math.cos(ax);
  let x2=x*Math.cos(ay)+z1*Math.sin(ay),z2=-x*Math.sin(ay)+z1*Math.cos(ay);
  return [x2,y1,z2];
}}
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.015;
  ctx.fillStyle='rgba(3,5,12,0.18)';ctx.fillRect(0,0,W,H);
  const ax=t*0.7+(ty-0.5)*3.0,ay=t*0.9+(tx-0.5)*3.0,sc=Math.min(W,H)*0.32;
  for(let layer=0;layer<{rings};layer++){{
    const s=sc*(0.45+layer*0.22);
    ctx.strokeStyle=cols[layer%3];ctx.lineWidth=1.6;
    for(let g=0;g<3;g++){{
      ctx.beginPath();
      for(let i=0;i<=N;i++){{
        const p=rot3(pts[g*N+(i%N)],ax+layer*0.3,ay-layer*0.2);
        const z=3.0/(3.0+p[2]);
        const sx=W*0.5+p[0]*s*z,sy=H*0.5+p[1]*s*z;
        if(i===0)ctx.moveTo(sx,sy);else ctx.lineTo(sx,sy);
      }}
      ctx.stroke();
    }}
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K {pal['name']} Sacred Gyroscope {tag}"
    return title, wrap_html(title, pal["bg"], canvas2d_wrapper(js))


def build_engine_8_biolume_flora(pal: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    tentacles = rng.randint(12, 18)
    js = f"""
let t=0;const T={tentacles},cols=['{pal["c1"]}','{pal["c2"]}','{pal["c3"]}'];
const sp=Array.from({{length:55}},()=>({{x:Math.random(),y:Math.random(),s:0.5+Math.random()*2,v:0.0006+Math.random()*0.0012}}));
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.025;
  ctx.fillStyle='rgba(3,5,12,0.16)';ctx.fillRect(0,0,W,H);
  for(let i=0;i<T;i++){{
    const bx=(i+0.5)/T*W;
    ctx.beginPath();ctx.strokeStyle=cols[i%3];ctx.lineWidth=2.2;
    let x=bx,y=H;ctx.moveTo(x,y);
    for(let s=1;s<=24;s++){{
      const sway=Math.sin(t+i*0.6+s*0.28)*14*(s/24);
      const pull=(tx*W-x)*0.02*(tActive?1:0.2);
      x+=sway*0.22+pull;y-=H*0.032;
      ctx.lineTo(x,y);
    }}
    ctx.stroke();
    ctx.fillStyle=cols[(i+1)%3];ctx.beginPath();ctx.arc(x,y,4,0,6.283);ctx.fill();
  }}
  for(const p of sp){{p.y-=p.v;if(p.y<0)p.y=1;ctx.fillStyle=cols[2];ctx.beginPath();ctx.arc(p.x*W,p.y*H,p.s,0,6.283);ctx.fill();}}
}}
requestAnimationFrame(loop);"""
    title = f"8K {pal['name']} Abyssal Flora {tag}"
    return title, wrap_html(title, pal["bg"], canvas2d_wrapper(js))


def build_engine_9_cyber_matrix(pal: dict, rng: random.Random, tag: str) -> tuple[str, str]:
    cols_count = rng.randint(28, 42)
    js = f"""
const C={cols_count},glyphs='01アイウエオカキクケコ◈◇●◆▲',pal=['{pal["c1"]}','{pal["c2"]}','{pal["c3"]}'];
const drops=Array.from({{length:C}},()=>Math.random()*60);
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  ctx.fillStyle='rgba(3,5,12,0.12)';ctx.fillRect(0,0,W,H);
  const cw=W/C;ctx.font=Math.max(12,Math.floor(cw*0.7))+'px monospace';
  for(let i=0;i<C;i++){{
    const ch=glyphs[Math.floor(Math.random()*glyphs.length)];
    const x=i*cw,y=drops[i]*18;
    const dist=Math.hypot(x-tx*W,y-ty*H);
    ctx.fillStyle=dist<110?pal[1]:(Math.random()>0.85?pal[2]:pal[0]);
    ctx.fillText(ch,x,y);
    if(y>H&&Math.random()>0.96)drops[i]=0;
    drops[i]+=dist<110?1.35:0.75;
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K {pal['name']} Cyber Stream {tag}"
    return title, wrap_html(title, pal["bg"], canvas2d_wrapper(js))


ENGINES = [
    build_engine_0_kaleidoscope,
    build_engine_1_aurora_ferrofluid,
    build_engine_2_cyber_horizon,
    build_engine_3_flow_field,
    build_engine_4_orbital_constellation,
    build_engine_5_strange_attractor,
    build_engine_6_cymatics_lissajous,
    build_engine_7_3d_polyhedra,
    build_engine_8_biolume_flora,
    build_engine_9_cyber_matrix,
]


def generate_batch(seed_str: str, tag: str) -> list[dict]:
    rng = random.Random(seed_str)
    palettes = PALETTES[:]
    rng.shuffle(palettes)
    engines = ENGINES[:]
    rng.shuffle(engines)

    batch = []
    for idx in range(10):
        title, html = engines[idx](palettes[idx], rng, tag)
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

    print(f"Generated 10 distinct 8K wallpapers ({tag}), total={len(verified['dailyWallpapers'])}, bytes={out_bytes}")
    for w in new_wallpapers:
        print(f"  - {w['title']}")


if __name__ == "__main__":
    main()
