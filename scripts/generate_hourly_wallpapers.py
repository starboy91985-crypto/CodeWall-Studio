#!/usr/bin/env python3
"""
Razor-Sharp 8K Interactive HTML Wallpaper Generator for CodeWall Studio.
Every wallpaper is a crisp, recognizable, logic-driven scene rendered at
full native devicePixelRatio (up to 3.0x) with real physics/kinematics/3D math
and zero blurry low-res shaders.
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


def wrap_canvas(title: str, bg: str, js_body: str) -> str:
    return (
        '<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"/>'
        '<meta name="viewport" content="width=device-width,initial-scale=1.0,maximum-scale=1.0,user-scalable=no"/>'
        f'<title>{title}</title>'
        f'<style>*{{margin:0;padding:0;box-sizing:border-box}}html,body{{width:100%;height:100%;overflow:hidden;background:{bg};touch-action:none}}canvas{{display:block;width:100vw;height:100vh}}</style>'
        '</head><body><canvas id="c"></canvas><script>'
        '(()=>{'
        'const c=document.getElementById("c"),ctx=c.getContext("2d");'
        'let W=412,H=915,dpr=1,tx=0.5,ty=0.5,tapX=0.5,tapY=0.5,tapTime=-99,tDown=false,paused=false;'
        'function resize(){dpr=Math.min(window.devicePixelRatio||1,3.0);W=window.innerWidth||412;H=window.innerHeight||915;c.width=Math.floor(W*dpr);c.height=Math.floor(H*dpr);ctx.setTransform(dpr,0,0,dpr,0,0);}'
        'resize();window.addEventListener("resize",resize);'
        'function onDown(e){const t=e.touches?e.touches[0]:e;if(!t)return;tx=t.clientX/W;ty=t.clientY/H;tapX=tx;tapY=ty;tapTime=performance.now()*0.001;tDown=true;}'
        'function onMove(e){const t=e.touches?e.touches[0]:e;if(!t)return;tx=t.clientX/W;ty=t.clientY/H;}'
        'window.addEventListener("touchstart",onDown,{passive:true});'
        'window.addEventListener("touchmove",onMove,{passive:true});'
        'window.addEventListener("pointerdown",onDown,{passive:true});'
        'window.addEventListener("pointermove",onMove,{passive:true});'
        'window.addEventListener("touchend",()=>{tDown=false;},{passive:true});'
        'document.addEventListener("visibilitychange",()=>{paused=document.hidden;});'
        f'{js_body}'
        '})();</script></body></html>'
    )


def scene_0_koi_pond(rng: random.Random, tag: str) -> tuple[str, str]:
    water_top = rng.choice(["#031824", "#041c1a", "#061428"])
    water_bot = rng.choice(["#010a12", "#020e0d", "#020814"])
    koi_pal = rng.choice([["#ff5722", "#ffffff"], ["#ff9800", "#ffd54f"], ["#e91e63", "#ffffff"]])
    js = f"""
const ripples=[];
const pads=Array.from({{length:7}},(_,i)=>({{x:0.15+((i*0.37)%0.7),y:0.12+((i*0.29)%0.76),r:22+i*4,ang:i*1.1,lotus:i%3===0}}));
const kois=Array.from({{length:5}},(_,i)=>({{
  x:(0.2+i*0.15)*(W||412),y:(0.2+i*0.14)*(H||915),
  ang:i*1.3,sp:1.3+i*0.18,len:48+i*5,
  col:i%2===0?'{koi_pal[0]}':'{koi_pal[1]}',
  spot:i%2===0?'{koi_pal[1]}':'{koi_pal[0]}',
  phase:i*1.4
}}));
window.addEventListener('touchstart',e=>{{const t=e.touches[0];if(t)ripples.push({{x:t.clientX,y:t.clientY,r:4,a:0.9}});}},{{passive:true}});
window.addEventListener('pointerdown',e=>{{ripples.push({{x:e.clientX,y:e.clientY,r:4,a:0.9}});}},{{passive:true}});
let t=0;
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.04;
  const g=ctx.createLinearGradient(0,0,0,H);g.addColorStop(0,'{water_top}');g.addColorStop(1,'{water_bot}');
  ctx.fillStyle=g;ctx.fillRect(0,0,W,H);
  // Subtle caustic net
  ctx.strokeStyle='rgba(80,220,255,0.04)';ctx.lineWidth=1;
  for(let i=0;i<6;i++){{ctx.beginPath();for(let x=0;x<=W;x+=24){{const y=(i+0.5)*(H/6)+Math.sin(x*0.02+t+i)*18;if(x===0)ctx.moveTo(x,y);else ctx.lineTo(x,y);}}ctx.stroke();}}
  // Koi fish with sinusoidal spine kinematics
  for(const k of kois){{
    if(tDown){{const dx=tx*W-k.x,dy=ty*H-k.y,d=Math.hypot(dx,dy);if(d>20&&d<280){{const ta=Math.atan2(dy,dx);let da=ta-k.ang;while(da>Math.PI)da-=6.283;while(da<-Math.PI)da+=6.283;k.ang+=da*0.04;}}}}
    k.ang+=Math.sin(t*0.5+k.phase)*0.025;
    k.x+=Math.cos(k.ang)*k.sp;k.y+=Math.sin(k.ang)*k.sp;
    if(k.x<-60)k.x=W+60;if(k.x>W+60)k.x=-60;
    if(k.y<-60)k.y=H+60;if(k.y>H+60)k.y=-60;
    const pts=[];
    for(let s=0;s<10;s++){{
      const wag=Math.sin(t*2.4+k.phase-s*0.55)*(s*1.3);
      const bx=k.x-Math.cos(k.ang)*s*(k.len/10)-Math.sin(k.ang)*wag;
      const by=k.y-Math.sin(k.ang)*s*(k.len/10)+Math.cos(k.ang)*wag;
      pts.push([bx,by]);
    }}
    // Shadow
    ctx.fillStyle='rgba(0,0,0,0.32)';
    for(let s=0;s<9;s++){{ctx.beginPath();ctx.arc(pts[s][0]+6,pts[s][1]+10,(9-s)*1.25,0,6.283);ctx.fill();}}
    // Tail & fins
    ctx.fillStyle=k.col;
    for(let s=8;s>=0;s--){{
      const rad=s===0?7.5:(s===1?9:(9-s)*1.2+1.5);
      ctx.beginPath();ctx.arc(pts[s][0],pts[s][1],rad,0,6.283);ctx.fill();
      if(s===2||s===5){{ctx.fillStyle=k.spot;ctx.beginPath();ctx.arc(pts[s][0],pts[s][1],rad*0.55,0,6.283);ctx.fill();ctx.fillStyle=k.col;}}
    }}
  }}
  // Lily pads & lotus
  for(const p of pads){{
    const px=p.x*W,py=p.y*H;
    ctx.save();ctx.translate(px,py);ctx.rotate(p.ang+Math.sin(t*0.3+p.x)*0.08);
    ctx.fillStyle='#0d4d2b';ctx.beginPath();ctx.moveTo(0,0);ctx.arc(0,0,p.r,0.2,6.08);ctx.closePath();ctx.fill();
    ctx.strokeStyle='#1d7a46';ctx.lineWidth=1.5;ctx.stroke();
    if(p.lotus){{for(let pet=0;pet<8;pet++){{ctx.save();ctx.rotate(pet*0.785);ctx.fillStyle='#ff80ab';ctx.beginPath();ctx.ellipse(0,-8,4,9,0,0,6.283);ctx.fill();ctx.restore();}}ctx.fillStyle='#ffd54f';ctx.beginPath();ctx.arc(0,0,3.5,0,6.283);ctx.fill();}}
    ctx.restore();
  }}
  // Touch ripples
  if(Math.random()<0.03)ripples.push({{x:Math.random()*W,y:Math.random()*H,r:3,a:0.55}});
  for(let i=ripples.length-1;i>=0;i--){{
    const r=ripples[i];r.r+=1.8;r.a*=0.965;
    ctx.strokeStyle=`rgba(160,240,255,${{r.a}})`;ctx.lineWidth=1.5;ctx.beginPath();ctx.arc(r.x,r.y,r.r,0,6.283);ctx.stroke();
    if(r.a<0.02)ripples.splice(i,1);
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K Zen Koi Pond {tag}"
    return title, wrap_canvas(title, water_top, js)


def scene_1_solar_orrery(rng: random.Random, tag: str) -> tuple[str, str]:
    tilt_base = round(rng.uniform(0.32, 0.52), 2)
    js = f"""
const stars=Array.from({{length:180}},()=>({{x:Math.random(),y:Math.random(),r:0.5+Math.random()*1.4,tw:Math.random()*6.28}}));
const planets=[
  {{r:42,sz:4,sp:0.032,c:'#b0bec5',ring:false,a:0.4}},
  {{r:66,sz:6.5,sp:0.022,c:'#ffcc80',ring:false,a:1.8}},
  {{r:95,sz:7.5,sp:0.016,c:'#29b6f6',ring:false,a:3.1,moon:true}},
  {{r:124,sz:5.5,sp:0.012,c:'#ff7043',ring:false,a:5.0}},
  {{r:165,sz:14,sp:0.007,c:'#ffe0b2',ring:false,a:0.9}},
  {{r:212,sz:11.5,sp:0.0048,c:'#ffd54f',ring:true,a:2.4}},
  {{r:252,sz:8.5,sp:0.0032,c:'#80deea',ring:false,a:4.2}}
];
let t=0;
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.02;
  ctx.fillStyle='#02030a';ctx.fillRect(0,0,W,H);
  for(const s of stars){{const a=0.35+0.65*Math.abs(Math.sin(t+s.tw));ctx.fillStyle=`rgba(230,240,255,${{a}})`;ctx.beginPath();ctx.arc(s.x*W,s.y*H,s.r,0,6.283);ctx.fill();}}
  const cx=W*0.5,cy=H*0.5,tilt={tilt_base}+(ty-0.5)*0.45,sc=Math.min(W,H)/540;
  // Sun corona
  const sg=ctx.createRadialGradient(cx,cy,4,cx,cy,48*sc);
  sg.addColorStop(0,'#fffde7');sg.addColorStop(0.35,'#ffb300');sg.addColorStop(0.7,'rgba(255,111,0,0.35)');sg.addColorStop(1,'rgba(255,111,0,0)');
  ctx.fillStyle=sg;ctx.beginPath();ctx.arc(cx,cy,48*sc,0,6.283);ctx.fill();
  // Orbits + Planets
  for(const p of planets){{
    p.a+=p.sp;
    const rx=p.r*sc,ry=p.r*sc*tilt;
    ctx.strokeStyle='rgba(120,180,255,0.14)';ctx.lineWidth=1;
    ctx.beginPath();ctx.ellipse(cx,cy,rx,ry,0,0,6.283);ctx.stroke();
    const px=cx+Math.cos(p.a)*rx,py=cy+Math.sin(p.a)*ry;
    if(p.ring){{ctx.strokeStyle='rgba(255,224,130,0.65)';ctx.lineWidth=2.5*sc;ctx.beginPath();ctx.ellipse(px,py,p.sz*2.1*sc,p.sz*0.7*sc,-0.25,0,6.283);ctx.stroke();}}
    const pg=ctx.createRadialGradient(px-p.sz*0.3*sc,py-p.sz*0.3*sc,1,px,py,p.sz*sc);
    pg.addColorStop(0,'#ffffff');pg.addColorStop(0.35,p.c);pg.addColorStop(1,'#090d16');
    ctx.fillStyle=pg;ctx.beginPath();ctx.arc(px,py,p.sz*sc,0,6.283);ctx.fill();
    if(p.moon){{const mx=px+Math.cos(t*4)*14*sc,my=py+Math.sin(t*4)*7*sc;ctx.fillStyle='#e0e0e0';ctx.beginPath();ctx.arc(mx,my,2.1*sc,0,6.283);ctx.fill();}}
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K Solar System Orrery {tag}"
    return title, wrap_canvas(title, "#02030a", js)


def scene_2_arc_reactor_hud(rng: random.Random, tag: str) -> tuple[str, str]:
    c1, c2 = rng.choice([("#00f0ff", "#0077ff"), ("#ff3d00", "#ffab00"), ("#00ffa3", "#00b8ff")])
    js = f"""
let t=0,pulse=0;
window.addEventListener('touchstart',()=>{{pulse=1.0;}},{{passive:true}});
window.addEventListener('pointerdown',()=>{{pulse=1.0;}},{{passive:true}});
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.02;pulse*=0.93;
  ctx.fillStyle='#02050c';ctx.fillRect(0,0,W,H);
  const cx=W*0.5+(tx-0.5)*24,cy=H*0.5+(ty-0.5)*24,R=Math.min(W,H)*0.38*(1+pulse*0.06);
  // Core radial glow
  const cg=ctx.createRadialGradient(cx,cy,2,cx,cy,R*0.65);
  cg.addColorStop(0,'#ffffff');cg.addColorStop(0.25,'{c1}');cg.addColorStop(1,'rgba(0,0,0,0)');
  ctx.fillStyle=cg;ctx.beginPath();ctx.arc(cx,cy,R*0.65,0,6.283);ctx.fill();
  // Precision mechanical rings
  const rings=[
    {{r:R*0.32,w:3,sp:0.8,seg:12,c:'{c1}'}},
    {{r:R*0.48,w:2,sp:-0.5,seg:24,c:'{c2}'}},
    {{r:R*0.66,w:4,sp:0.35,seg:8,c:'{c1}'}},
    {{r:R*0.84,w:1.8,sp:-0.25,seg:36,c:'{c2}'}},
    {{r:R*0.98,w:2.5,sp:0.15,seg:16,c:'{c1}'}}
  ];
  for(const rg of rings){{
    ctx.save();ctx.translate(cx,cy);ctx.rotate(t*rg.sp);
    ctx.strokeStyle=rg.c;ctx.lineWidth=rg.w;
    for(let i=0;i<rg.seg;i++){{
      const a0=(i/rg.seg)*6.283,a1=a0+(0.68/rg.seg)*6.283;
      ctx.beginPath();ctx.arc(0,0,rg.r,a0,a1);ctx.stroke();
    }}
    ctx.restore();
  }}
  // Degree ticks
  ctx.save();ctx.translate(cx,cy);ctx.rotate(-t*0.1);
  ctx.strokeStyle='rgba(255,255,255,0.45)';ctx.lineWidth=1.2;
  for(let i=0;i<72;i++){{
    const a=(i/72)*6.283,r0=R*0.72,r1=i%6===0?R*0.79:R*0.75;
    ctx.beginPath();ctx.moveTo(Math.cos(a)*r0,Math.sin(a)*r0);ctx.lineTo(Math.cos(a)*r1,Math.sin(a)*r1);ctx.stroke();
  }}
  ctx.restore();
}}
requestAnimationFrame(loop);"""
    title = f"8K Quantum Arc Reactor HUD {tag}"
    return title, wrap_canvas(title, "#02050c", js)


def scene_3_alpine_lightning(rng: random.Random, tag: str) -> tuple[str, str]:
    bolt_col = rng.choice(["#bfefff", "#e1bee7", "#80deea"])
    js = f"""
const rain=Array.from({{length:110}},()=>({{x:Math.random(),y:Math.random(),l:12+Math.random()*18,v:0.025+Math.random()*0.02}}));
let bolts=[],flash=0,t=0;
function mkBolt(x0,y0,x1,y1,disp){{
  if(disp<4)return [[x0,y0,x1,y1]];
  const mx=(x0+x1)*0.5+(Math.random()-0.5)*disp,my=(y0+y1)*0.5+(Math.random()-0.5)*disp*0.4;
  let segs=mkBolt(x0,y0,mx,my,disp*0.55).concat(mkBolt(mx,my,x1,y1,disp*0.55));
  if(Math.random()<0.25&&disp>18)segs=segs.concat(mkBolt(mx,my,mx+(Math.random()-0.5)*140,my+120,disp*0.45));
  return segs;
}}
function strike(sx){{bolts=mkBolt(sx,0,sx+(Math.random()-0.5)*120,H*0.72,110);flash=1.0;}}
window.addEventListener('touchstart',e=>{{if(e.touches[0])strike(e.touches[0].clientX);}},{{passive:true}});
window.addEventListener('pointerdown',e=>strike(e.clientX),{{passive:true}});
function drawMtn(baseY,amp,col){{
  ctx.fillStyle=col;ctx.beginPath();ctx.moveTo(0,H);
  for(let x=0;x<=W+20;x+=20){{const y=baseY-Math.abs(Math.sin(x*0.008+amp))*amp-Math.sin(x*0.021)*amp*0.25;ctx.lineTo(x,y);}}
  ctx.lineTo(W,H);ctx.closePath();ctx.fill();
}}
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.02;flash*=0.86;
  if(Math.random()<0.012)strike(Math.random()*W);
  const bg=ctx.createLinearGradient(0,0,0,H);
  bg.addColorStop(0,`rgb(${{Math.floor(8+flash*45)}},${{Math.floor(12+flash*55)}},${{Math.floor(28+flash*85)}})`);
  bg.addColorStop(1,'#04060d');
  ctx.fillStyle=bg;ctx.fillRect(0,0,W,H);
  if(flash>0.05){{
    ctx.strokeStyle=`rgba(220,245,255,${{flash}})`;ctx.lineWidth=2.5;
    ctx.beginPath();for(const s of bolts){{ctx.moveTo(s[0],s[1]);ctx.lineTo(s[2],s[3]);}}ctx.stroke();
    ctx.strokeStyle=`{bolt_col}`;ctx.globalAlpha=flash*0.35;ctx.lineWidth=7;ctx.stroke();ctx.globalAlpha=1;
  }}
  drawMtn(H*0.72,110,'#0b1120');
  drawMtn(H*0.82,85,'#070b14');
  drawMtn(H*0.91,55,'#03050a');
  ctx.strokeStyle='rgba(170,215,255,0.28)';ctx.lineWidth=1;
  ctx.beginPath();
  for(const r of rain){{r.y+=r.v;r.x-=0.003;if(r.y>1){{r.y=0;r.x=Math.random();}}if(r.x<0)r.x=1;
    ctx.moveTo(r.x*W,r.y*H);ctx.lineTo(r.x*W-4,r.y*H+r.l);}}
  ctx.stroke();
}}
requestAnimationFrame(loop);"""
    title = f"8K Alpine Lightning Storm {tag}"
    return title, wrap_canvas(title, "#04060d", js)


def scene_4_dna_helix(rng: random.Random, tag: str) -> tuple[str, str]:
    c1, c2 = rng.choice([("#00e5ff", "#ff4081"), ("#69f0ae", "#448aff"), ("#ffd740", "#e040fb")])
    js = f"""
let t=0;
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.025+(tx-0.5)*0.04;
  ctx.fillStyle='#03050e';ctx.fillRect(0,0,W,H);
  const cx=W*0.5,amp=Math.min(W,H)*0.24,rows=28,gap=H/(rows+2);
  const items=[];
  for(let i=0;i<rows;i++){{
    const y=gap*(i+1.5),ang=t+i*0.32+(ty-0.5)*3.0;
    const x1=cx+Math.sin(ang)*amp,z1=Math.cos(ang);
    const x2=cx+Math.sin(ang+Math.PI)*amp,z2=Math.cos(ang+Math.PI);
    items.push({{y,x1,z1,x2,z2,i}});
  }}
  for(const it of items){{
    ctx.strokeStyle='rgba(255,255,255,0.22)';ctx.lineWidth=2;
    ctx.beginPath();ctx.moveTo(it.x1,it.y);ctx.lineTo(it.x2,it.y);ctx.stroke();
    const drawNode=(x,z,col)=>{{
      const r=(5.5+z*3.2)*(W/412);
      ctx.globalAlpha=0.45+(z+1)*0.27;
      ctx.fillStyle=col;ctx.beginPath();ctx.arc(x,it.y,Math.max(2,r),0,6.283);ctx.fill();
      ctx.fillStyle='#ffffff';ctx.beginPath();ctx.arc(x-r*0.25,it.y-r*0.25,Math.max(1,r*0.3),0,6.283);ctx.fill();
      ctx.globalAlpha=1;
    }};
    if(it.z1<it.z2){{drawNode(it.x1,it.z1,'{c1}');drawNode(it.x2,it.z2,'{c2}');}}
    else{{drawNode(it.x2,it.z2,'{c2}');drawNode(it.x1,it.z1,'{c1}');}}
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K Bio-Quantum DNA Helix {tag}"
    return title, wrap_canvas(title, "#03050e", js)


def scene_5_isometric_cubes(rng: random.Random, tag: str) -> tuple[str, str]:
    top_c, left_c, right_c = rng.choice([
        ("#00e5ff", "#006064", "#0097a7"),
        ("#ffca28", "#e65100", "#ff8f00"),
        ("#ea80fc", "#4a148c", "#8e24aa"),
    ])
    js = f"""
let t=0;
function drawCube(x,y,s,h){{
  const dx=s*0.866,dy=s*0.5;
  ctx.fillStyle='{top_c}';ctx.beginPath();ctx.moveTo(x,y-h);ctx.lineTo(x+dx,y+dy-h);ctx.lineTo(x,y+2*dy-h);ctx.lineTo(x-dx,y+dy-h);ctx.closePath();ctx.fill();
  ctx.fillStyle='{left_c}';ctx.beginPath();ctx.moveTo(x-dx,y+dy-h);ctx.lineTo(x,y+2*dy-h);ctx.lineTo(x,y+2*dy+s);ctx.lineTo(x-dx,y+dy+s);ctx.closePath();ctx.fill();
  ctx.fillStyle='{right_c}';ctx.beginPath();ctx.moveTo(x+dx,y+dy-h);ctx.lineTo(x,y+2*dy-h);ctx.lineTo(x,y+2*dy+s);ctx.lineTo(x+dx,y+dy+s);ctx.closePath();ctx.fill();
}}
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.04;
  ctx.fillStyle='#05070f';ctx.fillRect(0,0,W,H);
  const s=Math.max(24,Math.min(W,H)/12),dx=s*0.866,dy=s*0.5;
  const cols=Math.ceil(W/dx)+2,rows=Math.ceil(H/(dy*2))+4;
  for(let r=-1;r<rows;r++){{
    for(let c=-1;c<cols;c++){{
      const x=c*dx*2+(r%2)*dx,y=r*dy*2;
      const dist=Math.hypot(x-tx*W,y-ty*H);
      const wave=Math.sin(dist*0.025-t*2.0)*18+Math.cos(c*0.6+r*0.6+t)*10;
      drawCube(x,y,s,wave);
    }}
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K Isometric Crystal Matrix {tag}"
    return title, wrap_canvas(title, "#05070f", js)


def scene_6_neural_synapse(rng: random.Random, tag: str) -> tuple[str, str]:
    c1, c2 = rng.choice([("#00f5d4", "#ff006e"), ("#38bdf8", "#a855f7"), ("#fde047", "#22d3ee")])
    js = f"""
const N=48;
const nodes=Array.from({{length:N}},()=>({{x:Math.random(),y:Math.random(),vx:(Math.random()-0.5)*0.0012,vy:(Math.random()-0.5)*0.0012,glow:0}}));
const pulses=[];
window.addEventListener('touchstart',e=>{{const t=e.touches[0];if(!t)return;nodes.forEach((n,i)=>{{if(Math.hypot(n.x*W-t.clientX,n.y*H-t.clientY)<120){{n.glow=1;pulses.push({{from:i,to:(i+1)%N,p:0}});}}}});}},{{passive:true}});
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  ctx.fillStyle='#02040a';ctx.fillRect(0,0,W,H);
  for(const n of nodes){{n.x+=n.vx;n.y+=n.vy;n.glow*=0.94;if(n.x<0.05||n.x>0.95)n.vx*=-1;if(n.y<0.05||n.y>0.95)n.vy*=-1;}}
  for(let i=0;i<N;i++){{for(let j=i+1;j<N;j++){{
    const x1=nodes[i].x*W,y1=nodes[i].y*H,x2=nodes[j].x*W,y2=nodes[j].y*H,d=Math.hypot(x2-x1,y2-y1);
    if(d<135){{ctx.strokeStyle=`rgba(100,200,255,${{(1-d/135)*0.32}})`;ctx.lineWidth=1.1;ctx.beginPath();ctx.moveTo(x1,y1);ctx.lineTo(x2,y2);ctx.stroke();
      if(Math.random()<0.0015)pulses.push({{from:i,to:j,p:0}});}}
  }}}}
  for(let k=pulses.length-1;k>=0;k--){{
    const q=pulses[k];q.p+=0.045;
    if(q.p>=1){{nodes[q.to].glow=1.0;pulses.splice(k,1);continue;}}
    const px=(nodes[q.from].x+(nodes[q.to].x-nodes[q.from].x)*q.p)*W;
    const py=(nodes[q.from].y+(nodes[q.to].y-nodes[q.from].y)*q.p)*H;
    ctx.fillStyle='{c2}';ctx.beginPath();ctx.arc(px,py,3.2,0,6.283);ctx.fill();
  }}
  for(const n of nodes){{
    const r=3+n.glow*4.5;
    ctx.fillStyle=n.glow>0.2?'{c2}':'{c1}';
    ctx.beginPath();ctx.arc(n.x*W,n.y*H,r,0,6.283);ctx.fill();
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K Neural Synapse Network {tag}"
    return title, wrap_canvas(title, "#02040a", js)


def scene_7_torii_sakura_moon(rng: random.Random, tag: str) -> tuple[str, str]:
    moon_col = rng.choice(["#fff3e0", "#ffe0b2", "#fce4ec"])
    js = f"""
const petals=Array.from({{length:55}},()=>({{x:Math.random(),y:Math.random(),s:3+Math.random()*4,sp:0.0015+Math.random()*0.002,a:Math.random()*6.28}}));
let t=0;
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  t+=0.02;
  const g=ctx.createLinearGradient(0,0,0,H);g.addColorStop(0,'#090518');g.addColorStop(0.62,'#1e0b2e');g.addColorStop(1,'#04030a');
  ctx.fillStyle=g;ctx.fillRect(0,0,W,H);
  const hy=H*0.64,mx=W*0.5,my=hy-H*0.18,mr=Math.min(W,H)*0.19;
  // Luminous full moon
  const mg=ctx.createRadialGradient(mx,my,mr*0.2,mx,my,mr*1.8);
  mg.addColorStop(0,'{moon_col}');mg.addColorStop(0.55,'{moon_col}');mg.addColorStop(0.58,'rgba(255,180,200,0.28)');mg.addColorStop(1,'rgba(255,180,200,0)');
  ctx.fillStyle=mg;ctx.beginPath();ctx.arc(mx,my,mr*1.8,0,6.283);ctx.fill();
  // Torii Gate silhouette
  ctx.fillStyle='#080310';
  const tw=mr*1.4,th=mr*1.5;
  ctx.fillRect(mx-tw*0.38,hy-th*0.82,12,th*0.82);ctx.fillRect(mx+tw*0.38-12,hy-th*0.82,12,th*0.82);
  ctx.fillRect(mx-tw*0.55,hy-th*0.86,tw*1.1,14);ctx.fillRect(mx-tw*0.44,hy-th*0.64,tw*0.88,10);
  // Water reflection shimmer
  ctx.fillStyle='rgba(255,215,225,0.14)';
  for(let y=hy+6;y<H;y+=7){{const w=mr*(1.2-(y-hy)/(H-hy)*0.8)+Math.sin(t*2+y*0.1)*12;ctx.fillRect(mx-w*0.5,y,w,2.5);}}
  // Drifting Sakura petals
  for(const p of petals){{
    p.y+=p.sp;p.x+=0.0008+Math.sin(t+p.a)*0.001+(tDown?(tx-0.5)*0.006:0);p.a+=0.03;
    if(p.y>1){{p.y=-0.02;p.x=Math.random();}}if(p.x>1)p.x=0;if(p.x<0)p.x=1;
    ctx.save();ctx.translate(p.x*W,p.y*H);ctx.rotate(p.a);
    ctx.fillStyle='#ff9ebb';ctx.beginPath();ctx.ellipse(0,0,p.s,p.s*0.55,0,0,6.283);ctx.fill();ctx.restore();
  }}
}}
requestAnimationFrame(loop);"""
    title = f"8K Torii Shrine & Sakura Moon {tag}"
    return title, wrap_canvas(title, "#090518", js)


def scene_8_quantum_astrolabe_clock(rng: random.Random, tag: str) -> tuple[str, str]:
    c1, c2 = rng.choice([("#ffd54f", "#00e5ff"), ("#80ffdb", "#a855f7"), ("#ff6e40", "#40c4ff")])
    js = f"""
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  const now=new Date(),ms=now.getMilliseconds(),sec=now.getSeconds()+ms/1000,min=now.getMinutes()+sec/60,hr=(now.getHours()%12)+min/60;
  ctx.fillStyle='#03040b';ctx.fillRect(0,0,W,H);
  const cx=W*0.5+(tx-0.5)*16,cy=H*0.5+(ty-0.5)*16,R=Math.min(W,H)*0.39;
  // Dial ticks
  ctx.strokeStyle='rgba(255,255,255,0.28)';
  for(let i=0;i<60;i++){{
    const a=(i/60)*6.283-1.5708,r0=i%5===0?R*0.82:R*0.88,r1=R*0.94;
    ctx.lineWidth=i%5===0?2.5:1;
    ctx.beginPath();ctx.moveTo(cx+Math.cos(a)*r0,cy+Math.sin(a)*r0);ctx.lineTo(cx+Math.cos(a)*r1,cy+Math.sin(a)*r1);ctx.stroke();
  }}
  // Arcs for Hour / Minute / Second
  const arc=(r,frac,w,col)=>{{ctx.strokeStyle=col;ctx.lineWidth=w;ctx.beginPath();ctx.arc(cx,cy,r,-1.5708,-1.5708+frac*6.283);ctx.stroke();}};
  arc(R*0.74,hr/12,5,'{c1}');
  arc(R*0.60,min/60,3.5,'{c2}');
  arc(R*0.46,sec/60,2,'#ffffff');
  // Hands
  const hand=(frac,len,w,col)=>{{const a=frac*6.283-1.5708;ctx.strokeStyle=col;ctx.lineWidth=w;ctx.lineCap='round';ctx.beginPath();ctx.moveTo(cx,cy);ctx.lineTo(cx+Math.cos(a)*len,cy+Math.sin(a)*len);ctx.stroke();}};
  hand(hr/12,R*0.42,5,'{c1}');
  hand(min/60,R*0.64,3,'{c2}');
  hand(sec/60,R*0.78,1.5,'#ffffff');
  ctx.fillStyle='#ffffff';ctx.beginPath();ctx.arc(cx,cy,5,0,6.283);ctx.fill();
  ctx.fillStyle='rgba(255,255,255,0.7)';ctx.font='600 15px monospace';ctx.textAlign='center';
  ctx.fillText(now.toTimeString().slice(0,8),cx,cy+R*1.16);
}}
requestAnimationFrame(loop);"""
    title = f"8K Quantum Astrolabe Clock {tag}"
    return title, wrap_canvas(title, "#03040b", js)


def scene_9_cyberpunk_skyline_rain(rng: random.Random, tag: str) -> tuple[str, str]:
    neon1, neon2 = rng.choice([("#00f0ff", "#ff007f"), ("#ffd600", "#00e5ff"), ("#00ffa3", "#7c4dff")])
    js = f"""
const bldgs=Array.from({{length:18}},(_,i)=>({{x:i/18,w:0.06+Math.random()*0.04,h:0.25+Math.random()*0.42,c:i%2===0?'{neon1}':'{neon2}'}}));
const cars=Array.from({{length:14}},(_,i)=>({{x:Math.random(),y:0.25+Math.random()*0.45,v:(0.004+Math.random()*0.006)*(i%2?1:-1),c:i%2===0?'{neon1}':'{neon2}'}}));
const rain=Array.from({{length:95}},()=>({{x:Math.random(),y:Math.random(),v:0.025+Math.random()*0.015}}));
function loop(){{
  requestAnimationFrame(loop);if(paused)return;
  ctx.fillStyle='#04050e';ctx.fillRect(0,0,W,H);
  const hy=H*0.76;
  // Skyscrapers & crisp lit windows
  for(const b of bldgs){{
    const bx=b.x*W+(tx-0.5)*14,bw=b.w*W,bh=b.h*H;
    ctx.fillStyle='#090d1a';ctx.fillRect(bx,hy-bh,bw,bh);
    ctx.fillStyle=b.c;ctx.fillRect(bx,hy-bh,bw,2);
    ctx.fillStyle='rgba(255,255,255,0.22)';
    for(let wy=hy-bh+10;wy<hy-10;wy+=12)for(let wx=bx+5;wx<bx+bw-6;wx+=9)if(((wx+wy)&7)>2)ctx.fillRect(wx,wy,4,6);
    // Wet street reflection
    ctx.globalAlpha=0.22;ctx.fillStyle=b.c;ctx.fillRect(bx,hy+4,bw,bh*0.35);ctx.globalAlpha=1;
  }}
  // Flying traffic streaks
  for(const c of cars){{c.x+=c.v;if(c.x>1.1)c.x=-0.1;if(c.x<-0.1)c.x=1.1;ctx.fillStyle=c.c;ctx.fillRect(c.x*W,c.y*H,26,2.2);}}
  // Rain
  ctx.strokeStyle='rgba(180,235,255,0.28)';ctx.lineWidth=1;ctx.beginPath();
  for(const r of rain){{r.y+=r.v;if(r.y>1)r.y=0;ctx.moveTo(r.x*W,r.y*H);ctx.lineTo(r.x*W-2,r.y*H+14);}}
  ctx.stroke();
}}
requestAnimationFrame(loop);"""
    title = f"8K Cyberpunk Neon Skyline {tag}"
    return title, wrap_canvas(title, "#04050e", js)


SCENES = [
    scene_0_koi_pond,
    scene_1_solar_orrery,
    scene_2_arc_reactor_hud,
    scene_3_alpine_lightning,
    scene_4_dna_helix,
    scene_5_isometric_cubes,
    scene_6_neural_synapse,
    scene_7_torii_sakura_moon,
    scene_8_quantum_astrolabe_clock,
    scene_9_cyberpunk_skyline_rain,
]


def generate_batch(seed_str: str, tag: str) -> list[dict]:
    rng = random.Random(seed_str)
    scenes = SCENES[:]
    rng.shuffle(scenes)
    batch = []
    for fn in scenes:
        title, html = fn(rng, tag)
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

    print(f"Generated 10 razor-sharp 8K scenes ({tag}), total={len(verified['dailyWallpapers'])}, bytes={out_bytes}")
    for w in new_wallpapers:
        print(f"  - {w['title']}")


if __name__ == "__main__":
    main()
