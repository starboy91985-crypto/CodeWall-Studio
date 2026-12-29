#!/usr/bin/env python3
"""
Museum-Grade 3D WebGL Sculpted 8K Wallpaper Generator for CodeWall Studio.
Builds ultra-detailed 3D botanical, anatomical, and mythical sculptures
from 5,000-8,000+ 3D-projected, depth-buffered, chiaroscuro-lit primitives.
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


WEBGL_3D_SHELL = """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8"/>
<meta name="viewport" content="width=device-width,initial-scale=1.0,maximum-scale=1.0,user-scalable=no"/>
<title>__TITLE__</title>
<style>
*{margin:0;padding:0;box-sizing:border-box}
html,body{width:100%;height:100%;overflow:hidden;background:#020104;touch-action:none}
canvas{display:block;width:100vw;height:100vh}
</style>
</head>
<body>
<canvas id="gl"></canvas>
<script>
(()=>{
const canvas=document.getElementById('gl');
const gl=canvas.getContext('webgl',{antialias:true,alpha:false,preserveDrawingBuffer:true,powerPreference:'high-performance'});
if(!gl)return;
function resize(){
  const dpr=Math.min(window.devicePixelRatio||1,3.0);
  canvas.width=Math.floor((window.innerWidth||412)*dpr);
  canvas.height=Math.floor((window.innerHeight||915)*dpr);
  gl.viewport(0,0,canvas.width,canvas.height);
}
resize();
window.addEventListener('resize',resize);
let rotX=0.15,rotY=0.0,targetRX=0.15,targetRY=0.0,zoom=1.0,targetZoom=1.0,down=false,lx=0,ly=0,paused=false;
function pDown(e){const t=e.touches?e.touches[0]:e;if(!t)return;down=true;lx=t.clientX;ly=t.clientY;}
function pMove(e){if(!down)return;const t=e.touches?e.touches[0]:e;if(!t)return;targetRY+=(t.clientX-lx)*0.008;targetRX+=(t.clientY-ly)*0.006;targetRX=Math.max(-1.1,Math.min(1.1,targetRX));lx=t.clientX;ly=t.clientY;}
function pUp(){down=false;}
window.addEventListener('touchstart',pDown,{passive:true});
window.addEventListener('touchmove',pMove,{passive:true});
window.addEventListener('touchend',pUp,{passive:true});
window.addEventListener('pointerdown',pDown,{passive:true});
window.addEventListener('pointermove',pMove,{passive:true});
window.addEventListener('pointerup',pUp,{passive:true});
document.addEventListener('visibilitychange',()=>{paused=document.hidden;});

function mkProg(vsSrc,fsSrc){
  function cs(t,s){const sh=gl.createShader(t);gl.shaderSource(sh,s);gl.compileShader(sh);if(!gl.getShaderParameter(sh,gl.COMPILE_STATUS))console.error(gl.getShaderInfoLog(sh));return sh;}
  const p=gl.createProgram();
  gl.attachShader(p,cs(gl.VERTEX_SHADER,vsSrc));
  gl.attachShader(p,cs(gl.FRAGMENT_SHADER,fsSrc));
  gl.linkProgram(p);
  return p;
}
__SCENE_JS__
})();
</script>
</body>
</html>"""


SCENE_SPIDER_LILY_HEART = """
// 6,000+ 3D Spider Lilies sculpted onto a beating anatomical human heart
// with coronary arteries/veins, chiaroscuro lighting, and electric-blue aortic crown
const bgP=mkProg(
  `attribute vec2 p;varying vec2 v;void main(){v=p;gl_Position=vec4(p,0.999,1.0);}`,
  `precision highp float;varying vec2 v;
   void main(){
     float r=length(v*vec2(0.85,1.0));
     vec3 c=mix(vec3(0.09,0.01,0.025),vec3(0.008,0.003,0.012),smoothstep(0.0,1.05,r));
     gl_FragColor=vec4(c,1.0);
   }`
);
const bgBuf=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,bgBuf);
gl.bufferData(gl.ARRAY_BUFFER,new Float32Array([-1,-1,1,-1,-1,1,1,1]),gl.STATIC_DRAW);

const vs=`
precision highp float;
attribute vec3 aPos,aNorm,aCol;
attribute float aSize,aKind;
uniform float uTime,uAspect,uBeat;
uniform vec2 uRot;
varying vec3 vCol,vNorm;
varying float vKind,vDepth;
mat2 rot(float a){float s=sin(a),c=cos(a);return mat2(c,-s,s,c);}
void main(){
  vec3 p=aPos;
  vec3 n=aNorm;
  // Anatomical LUB-DUB heartbeat expansion (stronger on ventricles)
  float ventMask=smoothstep(0.55,-0.5,p.y);
  float scale=1.0+uBeat*(0.065+0.055*ventMask);
  p*=scale;
  if(aKind>1.5){
    // Electric-blue aortic crown stamens sway organically
    p.x+=sin(uTime*1.8+p.y*7.0+p.z*5.0)*0.018;
    p.z+=cos(uTime*1.5+p.x*6.0)*0.018;
  }
  p.xz*=rot(uRot.y); n.xz*=rot(uRot.y);
  p.yz*=rot(uRot.x); n.yz*=rot(uRot.x);
  float z=p.z+3.15;
  float fov=1.85;
  gl_Position=vec4(p.x*fov/uAspect,p.y*fov, (z-1.5)/4.0, z);
  gl_PointSize=aSize*(2.8/max(z,0.8))*min(uAspect*0.85+0.4,1.6);
  vCol=aCol; vNorm=normalize(n); vKind=aKind; vDepth=z;
}`;

const fs=`
precision highp float;
varying vec3 vCol,vNorm;
varying float vKind,vDepth;
void main(){
  vec2 uv=gl_PointCoord*2.0-1.0;
  float r=length(uv);
  if(r>1.0)discard;
  vec3 ld=normalize(vec3(0.45,0.75,-0.65));
  float diff=max(dot(vNorm,ld),0.0);
  float rim=pow(1.0-abs(vNorm.z),2.6);
  float alpha=1.0;
  vec3 col=vCol;
  if(vKind<0.5){
    // Sculpted spider-lily petal cluster with dark chiaroscuro core
    float ang=atan(uv.y,uv.x);
    float petals=0.55+0.45*cos(ang*6.0);
    if(r>petals)discard;
    float shade=0.22+0.88*diff+0.35*rim;
    col*=shade*(1.0-r*0.35);
    alpha=smoothstep(petals,petals*0.45,r);
  }else if(vKind<1.5){
    // Glowing coronary arteries & veins
    col*=1.25*(1.0-r*0.5);
    alpha=smoothstep(1.0,0.2,r);
  }else{
    // Electric-blue luminous stamen tip & ambient spores
    float glow=exp(-r*r*3.2);
    col=mix(col,vec3(0.85,0.96,1.0),glow*0.75);
    alpha=glow;
  }
  float fog=smoothstep(4.6,2.2,vDepth);
  gl_FragColor=vec4(col*fog,alpha);
}`;

const prog=mkProg(vs,fs);
const pos=[],norm=[],col=[],sz=[],kind=[];

function pushPt(px,py,pz,nx,ny,nz,r,g,b,s,k){
  pos.push(px,py,pz); norm.push(nx,ny,nz); col.push(r,g,b); sz.push(s); kind.push(k);
}

// Procedural 3D anatomical heart surface sampler
let seed=1337;
function rnd(){seed=(seed*16807)%2147483647;return (seed-1)/2147483646;}

// 1. Main Ventricular Heart Body (5,200 spider lily clusters)
for(let i=0;i<5200;i++){
  const u=rnd()*Math.PI*2;
  const v=Math.acos(2*rnd()-1);
  // Parametric anatomical heart with slight asymmetric apex tilt
  let sx=Math.sin(v)*Math.cos(u);
  let sy=Math.cos(v);
  let sz=Math.sin(v)*Math.sin(u);
  // Heart shaping
  let x=sx*0.66*(1.0-0.25*sy);
  let y=sy*0.78 - 0.14*Math.sqrt(Math.abs(x)+0.01);
  // Taper bottom apex toward viewer's right-bottom
  if(y<0){
    const k=Math.min(1.0,-y/0.9);
    x*=1.0-k*0.62;
    sz*=1.0-k*0.58;
    x+=k*0.14;
  }
  let z=sz*0.52;
  // Subtle surface petal relief
  const rad=0.95+0.08*rnd();
  x*=rad;y*=rad;z*=rad;
  const nl=Math.hypot(x,y,z)||1;
  // Color zones: crimson ventricles, golden coronary groove, plum upper atria
  let r=0.82+0.18*rnd(), g=0.05+0.06*rnd(), b=0.09+0.06*rnd();
  if(y>0.26){
    // Plum/violet upper chambers
    r=0.38+0.18*rnd(); g=0.09+0.06*rnd(); b=0.52+0.22*rnd();
    if(Math.abs(x)>0.36 && rnd()<0.25){r=0.88;g=0.92;b=0.98;} // Ice white shoulder blossoms
  }else if(Math.abs(y-0.08+x*0.25)<0.09 && rnd()<0.55){
    // Golden-amber coronary band
    r=0.95; g=0.62+0.2*rnd(); b=0.12;
  }
  // Chiaroscuro bottom shadow
  const shadow=0.45+0.55*Math.max(0, (y+0.9)/1.7);
  pushPt(x,y,z, x/nl,y/nl,z/nl, r*shadow,g*shadow,b*shadow, 8.0+rnd()*7.5, 0.0);
}

// 2. Ascending Aorta & Pulmonary Vessels (650 plum/crimson lilies)
for(let i=0;i<650;i++){
  const t=rnd(), ang=rnd()*Math.PI*2;
  const pipe=i%2;
  const cx=pipe===0?(-0.12+t*0.16):(0.22-t*0.08);
  const cy=0.38+t*0.36;
  const cz=pipe===0?(-0.05+Math.sin(t*2)*0.08):(0.12);
  const rad=0.16-t*0.03;
  const x=cx+Math.cos(ang)*rad, z=cz+Math.sin(ang)*rad, y=cy;
  const nl=Math.hypot(Math.cos(ang),0.2,Math.sin(ang))||1;
  const r=pipe===0?0.42:0.52, g=0.12, b=pipe===0?0.62:0.72;
  pushPt(x,y,z, Math.cos(ang)/nl,0.2/nl,Math.sin(ang)/nl, r,g,b, 7.5+rnd()*5.0, 0.0);
}

// 3. Coronary Arteries (bright red) & Veins (royal blue) tracing the front
for(let br=0;br<6;br++){
  const isBlue=br%2===1;
  let cx=(br-2.5)*0.12, cy=0.22, cz=0.48;
  for(let s=0;s<35;s++){
    cy-=0.025; cx+=Math.sin(s*0.3+br)*0.018;
    cz=Math.sqrt(Math.max(0.02, 0.34 - cx*cx*0.7 - cy*cy*0.35));
    pushPt(cx,cy,cz, 0,0,1, isBlue?0.18:1.0, isBlue?0.48:0.15, isBlue?1.0:0.22, 4.2, 1.0);
  }
}

// 4. Electric-Blue Aortic Crown Spider-Lily Stamens (420 glowing filaments)
for(let i=0;i<420;i++){
  const ang=rnd()*Math.PI*2, r0=0.04+rnd()*0.22;
  const steps=5;
  for(let s=0;s<steps;s++){
    const f=s/(steps-1);
    const spread=r0*(1.0+f*1.35);
    const x=-0.04+Math.cos(ang)*spread;
    const z=Math.sin(ang)*spread;
    const y=0.72+f*0.34+Math.sin(f*1.5)*0.04;
    pushPt(x,y,z, 0,1,0, 0.12+f*0.35, 0.58+f*0.35, 1.0, 3.2+f*3.0, 2.0);
  }
}

// 5. Floating atmospheric dust particles (180)
for(let i=0;i<180;i++){
  const x=(rnd()-0.5)*2.4, y=(rnd()-0.5)*2.8, z=(rnd()-0.5)*1.8;
  const isBlue=rnd()<0.35;
  pushPt(x,y,z, 0,0,1, isBlue?0.3:0.95, isBlue?0.7:0.22, isBlue?1.0:0.25, 2.5+rnd()*3.0, 2.0);
}

function mkBuf(arr){const b=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,b);gl.bufferData(gl.ARRAY_BUFFER,new Float32Array(arr),gl.STATIC_DRAW);return b;}
const bPos=mkBuf(pos),bNorm=mkBuf(norm),bCol=mkBuf(col),bSz=mkBuf(sz),bKind=mkBuf(kind);
const count=sz.length;

function bindAttr(prog,buf,name,dim){
  const loc=gl.getAttribLocation(prog,name);
  if(loc<0)return;
  gl.bindBuffer(gl.ARRAY_BUFFER,buf);
  gl.enableVertexAttribArray(loc);
  gl.vertexAttribPointer(loc,dim,gl.FLOAT,false,0,0);
}

const st=performance.now();
function loop(now){
  requestAnimationFrame(loop);if(paused)return;
  const t=(now-st)*0.001;
  // LUB-DUB cardiac beat (60 BPM)
  const cyc=t%1.0;
  const lub=Math.exp(-Math.pow((cyc-0.12)/0.055,2.0));
  const dub=0.62*Math.exp(-Math.pow((cyc-0.34)/0.06,2.0));
  const beat=lub+dub;

  if(!down)targetRY+=0.0045;
  rotX+=(targetRX-rotX)*0.08;
  rotY+=(targetRY-rotY)*0.08;

  gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);
  gl.disable(gl.DEPTH_TEST);
  gl.disable(gl.BLEND);
  gl.useProgram(bgP);
  bindAttr(bgP,bgBuf,'p',2);
  gl.drawArrays(gl.TRIANGLE_STRIP,0,4);

  gl.enable(gl.DEPTH_TEST);
  gl.enable(gl.BLEND);
  gl.blendFunc(gl.SRC_ALPHA,gl.ONE_MINUS_SRC_ALPHA);
  gl.useProgram(prog);
  bindAttr(prog,bPos,'aPos',3);
  bindAttr(prog,bNorm,'aNorm',3);
  bindAttr(prog,bCol,'aCol',3);
  bindAttr(prog,bSz,'aSize',1);
  bindAttr(prog,bKind,'aKind',1);
  gl.uniform1f(gl.getUniformLocation(prog,'uTime'),t);
  gl.uniform1f(gl.getUniformLocation(prog,'uAspect'),canvas.width/Math.max(canvas.height,1));
  gl.uniform1f(gl.getUniformLocation(prog,'uBeat'),beat);
  gl.uniform2f(gl.getUniformLocation(prog,'uRot'),rotX,rotY);
  gl.drawArrays(gl.POINTS,0,count);
}
requestAnimationFrame(loop);
"""


SCENE_GOLDEN_FIBONACCI_ROSE = """
// 5,800+ 3D-sculpted Fibonacci phyllotaxis rose petals with velvet chiaroscuro & gold rim
const bgP=mkProg(
  `attribute vec2 p;varying vec2 v;void main(){v=p;gl_Position=vec4(p,0.999,1.0);}`,
  `precision highp float;varying vec2 v;
   void main(){
     float r=length(v);
     gl_FragColor=vec4(mix(vec3(0.06,0.015,0.03),vec3(0.005,0.002,0.008),smoothstep(0.0,1.1,r)),1.0);
   }`
);
const bgBuf=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,bgBuf);
gl.bufferData(gl.ARRAY_BUFFER,new Float32Array([-1,-1,1,-1,-1,1,1,1]),gl.STATIC_DRAW);

const vs=`
precision highp float;
attribute vec3 aPos,aNorm,aCol;
attribute float aSize;
uniform float uTime,uAspect;
uniform vec2 uRot;
varying vec3 vCol,vNorm;varying float vDepth;
mat2 rot(float a){float s=sin(a),c=cos(a);return mat2(c,-s,s,c);}
void main(){
  vec3 p=aPos,n=aNorm;
  float breathe=1.0+0.03*sin(uTime*1.4+length(p)*3.0);
  p*=breathe;
  p.xz*=rot(uRot.y); n.xz*=rot(uRot.y);
  p.yz*=rot(uRot.x+0.42); n.yz*=rot(uRot.x+0.42);
  float z=p.z+2.9;
  gl_Position=vec4(p.x*1.85/uAspect,p.y*1.85,(z-1.2)/4.0,z);
  gl_PointSize=aSize*(2.7/max(z,0.8))*min(uAspect*0.85+0.4,1.6);
  vCol=aCol;vNorm=normalize(n);vDepth=z;
}`;
const fs=`
precision highp float;
varying vec3 vCol,vNorm;varying float vDepth;
void main(){
  vec2 uv=gl_PointCoord*2.0-1.0;
  float r=length(uv);if(r>1.0)discard;
  vec3 ld=normalize(vec3(0.5,0.8,-0.6));
  float diff=max(dot(vNorm,ld),0.0);
  float rim=pow(1.0-abs(vNorm.z),3.0);
  vec3 col=vCol*(0.24+0.85*diff)+vec3(1.0,0.82,0.35)*rim*0.48;
  gl_FragColor=vec4(col*smoothstep(4.5,2.0,vDepth),smoothstep(1.0,0.35,r));
}`;
const prog=mkProg(vs,fs);
const pos=[],norm=[],col=[],sz=[];
let seed=4242;function rnd(){seed=(seed*16807)%2147483647;return (seed-1)/2147483646;}
const golden=Math.PI*(3.0-Math.sqrt(5.0));
for(let i=0;i<5800;i++){
  const f=i/5800;
  const theta=i*golden;
  const rad=Math.pow(f,0.58)*0.92;
  const cup=Math.pow(rad,1.45)*0.65 - 0.25*Math.cos(rad*5.2);
  const wave=0.05*Math.sin(theta*5.0+f*12.0)*rad;
  const x=Math.cos(theta)*rad, z=Math.sin(theta)*rad, y=cup+wave-0.15;
  const nx=Math.cos(theta)*0.55, ny=0.82, nz=Math.sin(theta)*0.55;
  const nl=Math.hypot(nx,ny,nz)||1;
  const r=0.55+0.45*f, g=0.03+0.16*Math.pow(f,2.2), b=0.14+0.08*(1-f);
  pos.push(x,y,z);norm.push(nx/nl,ny/nl,nz/nl);col.push(r,g,b);sz.push(8.5+rnd()*6.5);
}
for(let i=0;i<220;i++){
  pos.push((rnd()-0.5)*2.2,(rnd()-0.5)*2.5,(rnd()-0.5)*1.5);
  norm.push(0,0,1);col.push(1.0,0.85,0.4);sz.push(2.5+rnd()*2.5);
}
function mkB(a){const b=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,b);gl.bufferData(gl.ARRAY_BUFFER,new Float32Array(a),gl.STATIC_DRAW);return b;}
const bP=mkB(pos),bN=mkB(norm),bC=mkB(col),bS=mkB(sz),cnt=sz.length;
function ba(p,b,n,d){const l=gl.getAttribLocation(p,n);if(l<0)return;gl.bindBuffer(gl.ARRAY_BUFFER,b);gl.enableVertexAttribArray(l);gl.vertexAttribPointer(l,d,gl.FLOAT,false,0,0);}
const st=performance.now();
function loop(now){
  requestAnimationFrame(loop);if(paused)return;
  const t=(now-st)*0.001;
  if(!down)targetRY+=0.004;
  rotX+=(targetRX-rotX)*0.08;rotY+=(targetRY-rotY)*0.08;
  gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);
  gl.disable(gl.DEPTH_TEST);gl.useProgram(bgP);ba(bgP,bgBuf,'p',2);gl.drawArrays(gl.TRIANGLE_STRIP,0,4);
  gl.enable(gl.DEPTH_TEST);gl.enable(gl.BLEND);gl.blendFunc(gl.SRC_ALPHA,gl.ONE_MINUS_SRC_ALPHA);
  gl.useProgram(prog);ba(prog,bP,'aPos',3);ba(prog,bN,'aNorm',3);ba(prog,bC,'aCol',3);ba(prog,bS,'aSize',1);
  gl.uniform1f(gl.getUniformLocation(prog,'uTime'),t);
  gl.uniform1f(gl.getUniformLocation(prog,'uAspect'),canvas.width/Math.max(canvas.height,1));
  gl.uniform2f(gl.getUniformLocation(prog,'uRot'),rotX,rotY);
  gl.drawArrays(gl.POINTS,0,cnt);
}
requestAnimationFrame(loop);
"""


SCENE_CELESTIAL_PHOENIX = """
// 6,200+ 3D Ember-Feathers forming a soaring Celestial Phoenix with wing-beat kinematics
const bgP=mkProg(
  `attribute vec2 p;varying vec2 v;void main(){v=p;gl_Position=vec4(p,0.999,1.0);}`,
  `precision highp float;varying vec2 v;
   void main(){gl_FragColor=vec4(mix(vec3(0.07,0.02,0.01),vec3(0.005,0.003,0.01),smoothstep(0.0,1.15,length(v))),1.0);}`
);
const bgBuf=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,bgBuf);
gl.bufferData(gl.ARRAY_BUFFER,new Float32Array([-1,-1,1,-1,-1,1,1,1]),gl.STATIC_DRAW);

const vs=`
precision highp float;
attribute vec3 aPos,aCol;attribute float aSize,aWing;
uniform float uTime,uAspect;uniform vec2 uRot;
varying vec3 vCol;varying float vDepth;
mat2 rot(float a){float s=sin(a),c=cos(a);return mat2(c,-s,s,c);}
void main(){
  vec3 p=aPos;
  float flap=sin(uTime*2.6-abs(p.x)*2.4)*0.32*aWing;
  p.y+=flap;
  p.z+=cos(uTime*2.0+p.y*3.0)*0.05;
  p.xz*=rot(uRot.y);p.yz*=rot(uRot.x+0.25);
  float z=p.z+3.4;
  gl_Position=vec4(p.x*1.85/uAspect,p.y*1.85,(z-1.2)/5.0,z);
  gl_PointSize=aSize*(2.8/max(z,0.8))*min(uAspect*0.85+0.4,1.6);
  vCol=aCol;vDepth=z;
}`;
const fs=`
precision highp float;
varying vec3 vCol;varying float vDepth;
void main(){
  vec2 uv=gl_PointCoord*2.0-1.0;
  float r=length(uv);if(r>1.0)discard;
  float g=exp(-r*r*2.6);
  gl_FragColor=vec4(vCol*smoothstep(5.0,2.2,vDepth),g);
}`;
const prog=mkProg(vs,fs);
const pos=[],col=[],sz=[],wing=[];
let seed=7777;function rnd(){seed=(seed*16807)%2147483647;return (seed-1)/2147483646;}
// Wings (4,000 feathers)
for(let i=0;i<4000;i++){
  const side=i%2===0?1:-1, u=rnd(), v=rnd();
  const span=0.12+u*1.15;
  const x=side*span;
  const y=0.22+Math.sin(u*2.4)*0.35 - v*(0.45+0.35*(1-u));
  const z=(rnd()-0.5)*0.18 - u*0.25;
  const r=1.0, g=0.22+0.68*(1-v), b=0.05+0.25*(1-u)*(1-v);
  pos.push(x,y,z);col.push(r,g,b);sz.push(5.5+rnd()*5.5);wing.push(u);
}
// Body, Neck & Crown (1,000 feathers)
for(let i=0;i<1000;i++){
  const t=rnd(), a=rnd()*6.283;
  const rad=0.14*(1.0-Math.abs(t-0.45)*0.8);
  const x=Math.cos(a)*rad, z=Math.sin(a)*rad, y=-0.25+t*0.95;
  pos.push(x,y,z);col.push(0.25+t*0.75,0.75+t*0.25,1.0);sz.push(5.0+rnd()*4.5);wing.push(0.0);
}
// Flowing Tail Plumes (1,200 embers)
for(let i=0;i<1200;i++){
  const t=rnd(), pl=i%5-2;
  const x=pl*0.09+Math.sin(t*7.0+pl)*0.12, y=-0.22-t*1.05, z=-t*0.35+(rnd()-0.5)*0.08;
  pos.push(x,y,z);col.push(1.0,0.45*(1-t)+0.1,0.1+t*0.6);sz.push(4.0+rnd()*4.5);wing.push(0.25*t);
}
function mkB(a){const b=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,b);gl.bufferData(gl.ARRAY_BUFFER,new Float32Array(a),gl.STATIC_DRAW);return b;}
const bP=mkB(pos),bC=mkB(col),bS=mkB(sz),bW=mkB(wing),cnt=sz.length;
function ba(p,b,n,d){const l=gl.getAttribLocation(p,n);if(l<0)return;gl.bindBuffer(gl.ARRAY_BUFFER,b);gl.enableVertexAttribArray(l);gl.vertexAttribPointer(l,d,gl.FLOAT,false,0,0);}
const st=performance.now();
function loop(now){
  requestAnimationFrame(loop);if(paused)return;
  const t=(now-st)*0.001;
  if(!down)targetRY+=0.004;
  rotX+=(targetRX-rotX)*0.08;rotY+=(targetRY-rotY)*0.08;
  gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);
  gl.disable(gl.DEPTH_TEST);gl.useProgram(bgP);ba(bgP,bgBuf,'p',2);gl.drawArrays(gl.TRIANGLE_STRIP,0,4);
  gl.enable(gl.DEPTH_TEST);gl.enable(gl.BLEND);gl.blendFunc(gl.SRC_ALPHA,gl.ONE);
  gl.useProgram(prog);ba(prog,bP,'aPos',3);ba(prog,bC,'aCol',3);ba(prog,bS,'aSize',1);ba(prog,bW,'aWing',1);
  gl.uniform1f(gl.getUniformLocation(prog,'uTime'),t);
  gl.uniform1f(gl.getUniformLocation(prog,'uAspect'),canvas.width/Math.max(canvas.height,1));
  gl.uniform2f(gl.getUniformLocation(prog,'uRot'),rotX,rotY);
  gl.drawArrays(gl.POINTS,0,cnt);
}
requestAnimationFrame(loop);
"""


SCENE_SAKURA_BONSAI = """
// 5,500+ 3D Sakura Blossoms & Fractal Bonsai Tree with warm Spirit Lantern light
const bgP=mkProg(
  `attribute vec2 p;varying vec2 v;void main(){v=p;gl_Position=vec4(p,0.999,1.0);}`,
  `precision highp float;varying vec2 v;
   void main(){gl_FragColor=vec4(mix(vec3(0.05,0.02,0.06),vec3(0.005,0.004,0.012),smoothstep(0.0,1.15,length(v))),1.0);}`
);
const bgBuf=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,bgBuf);
gl.bufferData(gl.ARRAY_BUFFER,new Float32Array([-1,-1,1,-1,-1,1,1,1]),gl.STATIC_DRAW);

const vs=`
precision highp float;
attribute vec3 aPos,aCol;attribute float aSize,aDrift;
uniform float uTime,uAspect;uniform vec2 uRot;
varying vec3 vCol;varying float vDepth;
mat2 rot(float a){float s=sin(a),c=cos(a);return mat2(c,-s,s,c);}
void main(){
  vec3 p=aPos;
  if(aDrift>0.5){
    p.y=mod(p.y-uTime*0.18+1.2,2.4)-1.2;
    p.x+=sin(uTime*1.4+p.y*4.0)*0.09;
  }else{
    p.x+=sin(uTime*1.1+p.y*2.5)*0.012*max(0.0,p.y+0.5);
  }
  p.xz*=rot(uRot.y);p.yz*=rot(uRot.x);
  float z=p.z+3.2;
  gl_Position=vec4(p.x*1.85/uAspect,p.y*1.85,(z-1.2)/5.0,z);
  gl_PointSize=aSize*(2.8/max(z,0.8))*min(uAspect*0.85+0.4,1.6);
  vCol=aCol;vDepth=z;
}`;
const fs=`
precision highp float;
varying vec3 vCol;varying float vDepth;
void main(){
  vec2 uv=gl_PointCoord*2.0-1.0;
  float r=length(uv);if(r>1.0)discard;
  gl_FragColor=vec4(vCol*smoothstep(4.8,2.0,vDepth),smoothstep(1.0,0.3,r));
}`;
const prog=mkProg(vs,fs);
const pos=[],col=[],sz=[],drift=[];
let seed=9090;function rnd(){seed=(seed*16807)%2147483647;return (seed-1)/2147483646;}
function branch(x,y,z,dx,dy,dz,len,depth){
  const steps=16;
  for(let s=0;s<steps;s++){
    const f=s/steps;
    const px=x+dx*len*f, py=y+dy*len*f, pz=z+dz*len*f;
    for(let k=0;k<4;k++){
      const ox=(rnd()-0.5)*0.025*(depth+1),oz=(rnd()-0.5)*0.025*(depth+1);
      pos.push(px+ox,py,pz+oz);col.push(0.24,0.14,0.11);sz.push(4.5+depth*1.8);drift.push(0);
    }
  }
  const nx=x+dx*len, ny=y+dy*len, nz=z+dz*len;
  if(depth<=1){
    for(let b=0;b<140;b++){
      const a=rnd()*6.283, r=Math.pow(rnd(),0.5)*0.24;
      const bx=nx+Math.cos(a)*r, by=ny+(rnd()-0.35)*0.16, bz=nz+Math.sin(a)*r;
      const pk=0.75+0.25*rnd();
      pos.push(bx,by,bz);col.push(1.0,0.58*pk,0.78*pk);sz.push(6.0+rnd()*5.5);drift.push(0);
    }
  }
  if(depth>0){
    for(let c=0;c<2;c++){
      const ang=(c===0?0.48:-0.52)+(rnd()-0.5)*0.25;
      const ndx=dx*Math.cos(ang)-dy*Math.sin(ang)+(rnd()-0.5)*0.2;
      const ndy=dx*Math.sin(ang)+dy*Math.cos(ang)+0.12;
      const ndz=dz+(rnd()-0.5)*0.45;
      const nl=Math.hypot(ndx,ndy,ndz)||1;
      branch(nx,ny,nz,ndx/nl,ndy/nl,ndz/nl,len*0.72,depth-1);
    }
  }
}
branch(0.0,-0.85,0.0, 0.08,0.98,0.02, 0.58, 4);
// Warm Spirit Lantern + drifting petals
for(let i=0;i<180;i++){pos.push(-0.22+(rnd()-0.5)*0.08,0.05+(rnd()-0.5)*0.12,0.15);col.push(1.0,0.78,0.32);sz.push(5.0+rnd()*5.0);drift.push(0);}
for(let i=0;i<260;i++){pos.push((rnd()-0.5)*2.0,(rnd()-0.5)*2.4,(rnd()-0.5)*1.4);col.push(1.0,0.72,0.85);sz.push(4.0+rnd()*4.0);drift.push(1);}

function mkB(a){const b=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,b);gl.bufferData(gl.ARRAY_BUFFER,new Float32Array(a),gl.STATIC_DRAW);return b;}
const bP=mkB(pos),bC=mkB(col),bS=mkB(sz),bD=mkB(drift),cnt=sz.length;
function ba(p,b,n,d){const l=gl.getAttribLocation(p,n);if(l<0)return;gl.bindBuffer(gl.ARRAY_BUFFER,b);gl.enableVertexAttribArray(l);gl.vertexAttribPointer(l,d,gl.FLOAT,false,0,0);}
const st=performance.now();
function loop(now){
  requestAnimationFrame(loop);if(paused)return;
  const t=(now-st)*0.001;
  if(!down)targetRY+=0.0035;
  rotX+=(targetRX-rotX)*0.08;rotY+=(targetRY-rotY)*0.08;
  gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);
  gl.disable(gl.DEPTH_TEST);gl.useProgram(bgP);ba(bgP,bgBuf,'p',2);gl.drawArrays(gl.TRIANGLE_STRIP,0,4);
  gl.enable(gl.DEPTH_TEST);gl.enable(gl.BLEND);gl.blendFunc(gl.SRC_ALPHA,gl.ONE_MINUS_SRC_ALPHA);
  gl.useProgram(prog);ba(prog,bP,'aPos',3);ba(prog,bC,'aCol',3);ba(prog,bS,'aSize',1);ba(prog,bD,'aDrift',1);
  gl.uniform1f(gl.getUniformLocation(prog,'uTime'),t);
  gl.uniform1f(gl.getUniformLocation(prog,'uAspect'),canvas.width/Math.max(canvas.height,1));
  gl.uniform2f(gl.getUniformLocation(prog,'uRot'),rotX,rotY);
  gl.drawArrays(gl.POINTS,0,cnt);
}
requestAnimationFrame(loop);
"""


SCENE_ABYSSAL_LEVIATHAN = """
// 5,000+ 3D Bioluminescent Scales & Fins of a swimming Abyssal Dragon Leviathan
const bgP=mkProg(
  `attribute vec2 p;varying vec2 v;void main(){v=p;gl_Position=vec4(p,0.999,1.0);}`,
  `precision highp float;varying vec2 v;
   void main(){gl_FragColor=vec4(mix(vec3(0.01,0.04,0.08),vec3(0.002,0.005,0.012),smoothstep(0.0,1.15,length(v))),1.0);}`
);
const bgBuf=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,bgBuf);
gl.bufferData(gl.ARRAY_BUFFER,new Float32Array([-1,-1,1,-1,-1,1,1,1]),gl.STATIC_DRAW);

const vs=`
precision highp float;
attribute vec3 aPos,aCol;attribute float aSize,aSeg;
uniform float uTime,uAspect;uniform vec2 uRot;
varying vec3 vCol;varying float vDepth;
mat2 rot(float a){float s=sin(a),c=cos(a);return mat2(c,-s,s,c);}
void main(){
  vec3 p=aPos;
  float wave=sin(uTime*2.4-aSeg*7.5)*0.22*(0.3+aSeg);
  p.x+=wave;
  p.z+=cos(uTime*1.8-aSeg*5.0)*0.15*aSeg;
  p.xz*=rot(uRot.y);p.yz*=rot(uRot.x);
  float z=p.z+3.2;
  gl_Position=vec4(p.x*1.85/uAspect,p.y*1.85,(z-1.2)/5.0,z);
  gl_PointSize=aSize*(2.8/max(z,0.8))*min(uAspect*0.85+0.4,1.6);
  vCol=aCol;vDepth=z;
}`;
const fs=`
precision highp float;
varying vec3 vCol;varying float vDepth;
void main(){
  vec2 uv=gl_PointCoord*2.0-1.0;
  float r=length(uv);if(r>1.0)discard;
  gl_FragColor=vec4(vCol*smoothstep(4.8,2.0,vDepth),exp(-r*r*2.4));
}`;
const prog=mkProg(vs,fs);
const pos=[],col=[],sz=[],seg=[];
let seed=5555;function rnd(){seed=(seed*16807)%2147483647;return (seed-1)/2147483646;}
for(let i=0;i<5000;i++){
  const t=i/5000;
  const ang=rnd()*6.283;
  const rad=(0.04+0.18*Math.sin(t*Math.PI))*(1.0-t*0.35);
  const cx=Math.sin(t*5.5)*0.32, cy=0.95-t*1.9, cz=Math.cos(t*4.5)*0.25;
  const isFin=(i%11===0);
  const x=cx+Math.cos(ang)*rad*(isFin?2.2:1.0);
  const z=cz+Math.sin(ang)*rad*(isFin?2.2:1.0);
  const y=cy;
  const r=isFin?0.45:0.05, g=isFin?0.95:0.75*(1-t*0.4), b=1.0;
  pos.push(x,y,z);col.push(r,g,b);sz.push(isFin?6.5:5.0+rnd()*3.5);seg.push(t);
}
function mkB(a){const b=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,b);gl.bufferData(gl.ARRAY_BUFFER,new Float32Array(a),gl.STATIC_DRAW);return b;}
const bP=mkB(pos),bC=mkB(col),bS=mkB(sz),bSeg=mkB(seg),cnt=sz.length;
function ba(p,b,n,d){const l=gl.getAttribLocation(p,n);if(l<0)return;gl.bindBuffer(gl.ARRAY_BUFFER,b);gl.enableVertexAttribArray(l);gl.vertexAttribPointer(l,d,gl.FLOAT,false,0,0);}
const st=performance.now();
function loop(now){
  requestAnimationFrame(loop);if(paused)return;
  const t=(now-st)*0.001;
  if(!down)targetRY+=0.004;
  rotX+=(targetRX-rotX)*0.08;rotY+=(targetRY-rotY)*0.08;
  gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);
  gl.disable(gl.DEPTH_TEST);gl.useProgram(bgP);ba(bgP,bgBuf,'p',2);gl.drawArrays(gl.TRIANGLE_STRIP,0,4);
  gl.enable(gl.DEPTH_TEST);gl.enable(gl.BLEND);gl.blendFunc(gl.SRC_ALPHA,gl.ONE);
  gl.useProgram(prog);ba(prog,bP,'aPos',3);ba(prog,bC,'aCol',3);ba(prog,bS,'aSize',1);ba(prog,bSeg,'aSeg',1);
  gl.uniform1f(gl.getUniformLocation(prog,'uTime'),t);
  gl.uniform1f(gl.getUniformLocation(prog,'uAspect'),canvas.width/Math.max(canvas.height,1));
  gl.uniform2f(gl.getUniformLocation(prog,'uRot'),rotX,rotY);
  gl.drawArrays(gl.POINTS,0,cnt);
}
requestAnimationFrame(loop);
"""


MASTERPIECES = [
    ("8K Spider-Lily Anatomical Heart", SCENE_SPIDER_LILY_HEART),
    ("8K 5800-Petal Obsidian Gold Rose", SCENE_GOLDEN_FIBONACCI_ROSE),
    ("8K Celestial Ember Phoenix 3D", SCENE_CELESTIAL_PHOENIX),
    ("8K Fractal Sakura Bonsai Shrine", SCENE_SAKURA_BONSAI),
    ("8K Bioluminescent Leviathan 3D", SCENE_ABYSSAL_LEVIATHAN),
]


def generate_batch(tag: str) -> list[dict]:
    batch = []
    for base_title, scene_js in MASTERPIECES:
        title = f"{base_title} {tag}"
        html = WEBGL_3D_SHELL.replace("__TITLE__", title).replace("__SCENE_JS__", scene_js)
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
    parser.add_argument("--max-items", type=int, default=20, help="Max dailyWallpapers to retain")
    args = parser.parse_args()

    now_utc = datetime.datetime.now(datetime.timezone.utc)
    now_ist = now_utc + datetime.timedelta(hours=5, minutes=30)
    tag = now_ist.strftime("%d%b-%H%M")

    key = derive_key()
    data = decrypt_sync(args.sync_dat, key)
    new_wallpapers = generate_batch(tag)
    new_titles = {w["title"] for w in new_wallpapers}

    existing = [w for w in data.get("dailyWallpapers", []) if w.get("title") not in new_titles]
    data["dailyWallpapers"] = (new_wallpapers + existing)[: args.max_items]

    out_bytes = encrypt_sync(data, args.sync_dat, key)
    verified = decrypt_sync(args.sync_dat, key)

    if args.out_json:
        with open(args.out_json, "w", encoding="utf-8") as f:
            json.dump(verified, f, indent=2, ensure_ascii=False)
            f.write("\n")

    print(f"Generated {len(new_wallpapers)} 3D WebGL sculpted masterpieces ({tag}), total={len(verified['dailyWallpapers'])}, bytes={out_bytes}")
    for w in new_wallpapers:
        print(f"  - {w['title']} ({len(w['htmlCode'])} bytes)")


if __name__ == "__main__":
    main()
