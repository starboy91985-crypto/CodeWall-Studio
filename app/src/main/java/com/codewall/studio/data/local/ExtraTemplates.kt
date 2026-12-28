package com.codewall.studio.data.local

import com.codewall.studio.runtime.CodeType

object ExtraTemplates {

    fun getAll(baseTime: Long): List<WallpaperProjectEntity> {
        var offset = 15_000L
        fun nextTs(): Long {
            offset += 1000L
            return baseTime - offset
        }

        val list = mutableListOf<WallpaperProjectEntity>()

        fun addCanvas(
            title: String,
            category: String,
            html: String,
            isPremium: Boolean = false
        ) {
            list += WallpaperProjectEntity(
                title = title,
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = html,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                isPremium = isPremium,
                category = category,
                updatedAt = nextTs()
            )
        }

        fun addCss(title: String, category: String, css: String, isPremium: Boolean = false) {
            list += WallpaperProjectEntity(
                title = title,
                codeType = CodeType.PURE_CSS.name,
                cssCode = css,
                targetFps = 120,
                touchEnabled = false,
                isStarter = true,
                isLocked = true,
                isPremium = isPremium,
                category = category,
                updatedAt = nextTs()
            )
        }

        fun addPython(title: String, py: String, isPremium: Boolean = false) {
            list += WallpaperProjectEntity(
                title = title,
                codeType = CodeType.PYTHON.name,
                pythonCode = py,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                isPremium = isPremium,
                category = "Python Art",
                updatedAt = nextTs()
            )
        }

        fun addGlsl(title: String, glsl: String, isPremium: Boolean = false) {
            list += WallpaperProjectEntity(
                title = title,
                codeType = CodeType.GLSL_SHADER.name,
                glslCode = glsl,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                isPremium = isPremium,
                category = "Shaders",
                updatedAt = nextTs()
            )
        }

        // --- SPACE (6) ---
        addCanvas("Black Hole Accretion Disk", "Space", blackHoleHtml(), isPremium = true)
        addCanvas("Solar Eclipse Corona", "Space", orbitalHtml("#FF9100", "#FF3D00", 14, 0.025))
        addCanvas("Binary Star Orbit", "Space", orbitalHtml("#00E5FF", "#7C4DFF", 22, 0.035))
        addCanvas("Nebula Dust Cloud", "Space", waveFieldHtml("#1A0B2E", "#FF4081", "#7C4DFF", 6))
        addCanvas("Comet Shower Night", "Space", meteorHtml("#040712", "#80D8FF"))
        addCanvas("Quantum Starlight Drift", "Space", meteorHtml("#090418", "#EA80FC"))

        // --- NEON & CYBER (8) ---
        addCanvas("Hexagon Cyber Hive", "Neon & Cyber", hexGridHtml("#00E5FF", "#7C4DFF"))
        addCanvas("Crimson Matrix Override", "Neon & Cyber", matrixColorHtml("#FF1744", "#FF8A80"))
        addCanvas("Emerald Hacker Stream", "Neon & Cyber", matrixColorHtml("#00E676", "#B9F6CA"))
        addCanvas("Neon Spectrum Equalizer", "Neon & Cyber", spectrumBarsHtml("#00E5FF", "#7C4DFF"))
        addCanvas("3D Wireframe Hypercube", "Neon & Cyber", cube3dHtml("#00E5FF"))
        addCanvas("Laser Synthwave Horizon", "Neon & Cyber", waveFieldHtml("#0E041A", "#00E5FF", "#FF4081", 8), isPremium = true)
        addCss("CSS Neon Pulse Rings", "Neon & Cyber", cssPulseRings("#00E5FF", "#7C4DFF"))
        addCss("CSS Holographic Prism", "Neon & Cyber", cssGradientShift("#0B0E14", "#7C4DFF", "#00E5FF", "#FF4081"))

        // --- NATURE & WEATHER (7) ---
        addCanvas("Fireflies Forest Night", "Nature & Weather", firefliesHtml("#07130D", "#CCFF90"))
        addCanvas("Cherry Blossom Breeze", "Nature & Weather", petalsHtml("#140914", "#FF80AB"))
        addCanvas("Snowfall Alpine Night", "Nature & Weather", snowHtml("#070F1C"))
        addCanvas("Lightning Storm Sky", "Nature & Weather", stormHtml())
        addCanvas("Ocean Bioluminescence", "Nature & Weather", waveFieldHtml("#02101A", "#00E5FF", "#1DE9B6", 7))
        addCanvas("Desert Sunset Dunes", "Nature & Weather", waveFieldHtml("#1E0A08", "#FF6E40", "#FFD740", 5))
        addCss("CSS Twilight Aurora", "Nature & Weather", cssGradientShift("#04151F", "#00BFA5", "#1DE9B6", "#311B92"))

        // --- INTERACTIVE (6) ---
        addCanvas("Touch Gravity Wells", "Interactive", touchAttractHtml("#00E5FF", "#FF4081"), isPremium = true)
        addCanvas("Neon Kaleidoscope Touch", "Interactive", kaleidoscopeHtml())
        addCanvas("Electric Plasma Arcs", "Interactive", touchAttractHtml("#7C4DFF", "#00E5FF"))
        addCanvas("Magnetic Field Lines", "Interactive", hexGridHtml("#FF4081", "#00E5FF"))
        addCanvas("Cyber Ripple Pond", "Interactive", touchRipplesHtml("#00E5FF", "#7C4DFF"))
        addCanvas("Touch Spark Fountain", "Interactive", touchRipplesHtml("#FFD740", "#FF5252"))

        // --- PYTHON ART (5) ---
        addPython("Python DNA Double Helix", pyDnaHelix())
        addPython("Python Lissajous Harmonograph", pyLissajous())
        addPython("Python Radar Sweep HUD", pyRadarSweep())
        addPython("Python Bouncing Neon Orbs", pyBouncingOrbs())
        addPython("Python Kaleidoscope Mandala", pyMandala(), isPremium = true)

        // --- SHADERS (4) ---
        addGlsl("GLSL Cyber Tunnel", glslTunnel(), isPremium = true)
        addGlsl("GLSL Lava Magma", glslLava())
        addGlsl("GLSL Water Caustics", glslCaustics())
        addGlsl("GLSL Quantum Interference", glslQuantum())

        return list
    }

    private fun blackHoleHtml() = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
const pts=Array.from({length:160},(_,i)=>({a:Math.random()*6.28,d:48+Math.random()*160,sp:0.01+Math.random()*0.025,col:i%2?'#FF6D00':'#00E5FF'}));
let last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;ctx.fillStyle='rgba(4,5,10,0.2)';ctx.fillRect(0,0,w,h);
    const cx=w/2,cy=h/2;
    for(const p of pts){p.a+=p.sp*(120/p.d);const x=cx+Math.cos(p.a)*p.d,y=cy+Math.sin(p.a)*p.d*0.42;ctx.fillStyle=p.col;ctx.beginPath();ctx.arc(x,y,2.2,0,6.28);ctx.fill();}
    ctx.fillStyle='#000';ctx.beginPath();ctx.arc(cx,cy,38,0,6.28);ctx.fill();
    ctx.strokeStyle='#FF9100';ctx.lineWidth=2.5;ctx.beginPath();ctx.arc(cx,cy,40,0,6.28);ctx.stroke();
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun orbitalHtml(c1: String, c2: String, count: Int, speed: Double) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
let t=0,last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;t+=$speed;ctx.fillStyle='rgba(6,8,16,0.22)';ctx.fillRect(0,0,w,h);
    const cx=w/2,cy=h/2;
    for(let i=0;i<$count;i++){
      const rad=28+i*14,a=t*(1+i*0.08)+i;
      ctx.strokeStyle='rgba(255,255,255,0.06)';ctx.beginPath();ctx.arc(cx,cy,rad,0,6.28);ctx.stroke();
      ctx.fillStyle=i%2===0?'$c1':'$c2';ctx.beginPath();ctx.arc(cx+Math.cos(a)*rad,cy+Math.sin(a)*rad,4,0,6.28);ctx.fill();
    }
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun waveFieldHtml(bg: String, c1: String, c2: String, waves: Int) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
let t=0,last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;t+=0.025;ctx.fillStyle='$bg';ctx.globalAlpha=0.25;ctx.fillRect(0,0,w,h);ctx.globalAlpha=1;
    for(let k=0;k<$waves;k++){
      ctx.beginPath();ctx.strokeStyle=k%2===0?'$c1':'$c2';ctx.lineWidth=2.2;
      for(let x=0;x<=w;x+=12){
        const y=h*(0.25+k*0.09)+Math.sin(x*0.012+t+k)*42*Math.cos(t*0.4+k);
        if(x===0)ctx.moveTo(x,y);else ctx.lineTo(x,y);
      }
      ctx.stroke();
    }
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun meteorHtml(bg: String, col: String) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
const m=Array.from({length:24},()=>({x:Math.random()*innerWidth,y:Math.random()*innerHeight,sp:4+Math.random()*5,len:35+Math.random()*55}));
let last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;ctx.fillStyle='$bg';ctx.globalAlpha=0.3;ctx.fillRect(0,0,w,h);ctx.globalAlpha=1;
    ctx.strokeStyle='$col';ctx.lineWidth=2;
    for(const s of m){
      s.x-=s.sp;s.y+=s.sp*1.2;
      if(s.y>h+60||s.x<-60){s.x=Math.random()*w*1.4;s.y=-30;}
      ctx.beginPath();ctx.moveTo(s.x,s.y);ctx.lineTo(s.x+s.len*0.6,s.y-s.len*0.7);ctx.stroke();
    }
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun hexGridHtml(c1: String, c2: String) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
let t=0,last=0;
function hex(x,y,r){ctx.beginPath();for(let i=0;i<6;i++){const a=i*1.0472;ctx.lineTo(x+r*Math.cos(a),y+r*Math.sin(a));}ctx.closePath();ctx.stroke();}
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;t+=0.03;ctx.fillStyle='#080B12';ctx.fillRect(0,0,w,h);
    const touch=window.CODEWALL_TOUCH||{};
    for(let y=20;y<h+40;y+=52){
      for(let x=20;x<w+40;x+=46){
        const d=touch.active?Math.hypot(x-touch.px,y-touch.py):Math.hypot(x-w/2,y-h/2);
        const pulse=0.2+0.55*Math.abs(Math.sin(d*0.02-t*2));
        ctx.strokeStyle=(x+y)%2===0?'$c1':'$c2';ctx.globalAlpha=pulse;hex(x+(y%104===20?0:23),y,22);
      }
    }
    ctx.globalAlpha=1;
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun matrixColorHtml(c1: String, c2: String) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
const ch="01XYZ#$@%&";let drops=[];
function r(){c.width=innerWidth;c.height=innerHeight;drops=Array.from({length:Math.floor(c.width/16)},()=>Math.random()*-30)}r();addEventListener('resize',r);
let last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;ctx.fillStyle='rgba(6,8,14,0.1)';ctx.fillRect(0,0,c.width,c.height);ctx.font='15px monospace';
    for(let i=0;i<drops.length;i++){
      ctx.fillStyle=Math.random()>0.92?'$c2':'$c1';
      ctx.fillText(ch[Math.floor(Math.random()*ch.length)],i*16,drops[i]*16);
      if(drops[i]*16>c.height&&Math.random()>0.97)drops[i]=0;
      drops[i]+=0.7;
    }
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun spectrumBarsHtml(c1: String, c2: String) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
let t=0,last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;t+=0.06;ctx.fillStyle='#090C14';ctx.fillRect(0,0,w,h);
    const bars=28,bw=w/bars;
    for(let i=0;i<bars;i++){
      const bh=60+Math.abs(Math.sin(t+i*0.35)*Math.cos(t*0.5+i*0.15))*(h*0.45);
      const g=ctx.createLinearGradient(0,h/2-bh/2,0,h/2+bh/2);
      g.addColorStop(0,'$c1');g.addColorStop(1,'$c2');
      ctx.fillStyle=g;ctx.fillRect(i*bw+3,h/2-bh/2,bw-6,bh);
    }
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun cube3dHtml(col: String) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
const v=[[-1,-1,-1],[1,-1,-1],[1,1,-1],[-1,1,-1],[-1,-1,1],[1,-1,1],[1,1,1],[-1,1,1]];
const e=[[0,1],[1,2],[2,3],[3,0],[4,5],[5,6],[6,7],[7,4],[0,4],[1,5],[2,6],[3,7]];
let t=0,last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;t+=0.025;ctx.fillStyle='rgba(8,11,18,0.3)';ctx.fillRect(0,0,w,h);
    const p=v.map(([x,y,z])=>{
      const x1=x*Math.cos(t)-z*Math.sin(t),z1=x*Math.sin(t)+z*Math.cos(t);
      const y2=y*Math.cos(t*0.7)-z1*Math.sin(t*0.7),z2=y*Math.sin(t*0.7)+z1*Math.cos(t*0.7);
      const k=260/(4+z2);return [w/2+x1*k,h/2+y2*k];
    });
    ctx.strokeStyle='$col';ctx.lineWidth=2.5;
    for(const [a,b] of e){ctx.beginPath();ctx.moveTo(p[a][0],p[a][1]);ctx.lineTo(p[b][0],p[b][1]);ctx.stroke();}
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun firefliesHtml(bg: String, col: String) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
const f=Array.from({length:45},()=>({x:Math.random()*innerWidth,y:Math.random()*innerHeight,vx:(Math.random()-0.5)*0.8,vy:(Math.random()-0.5)*0.8,p:Math.random()*6.28}));
let t=0,last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;t+=0.04;ctx.fillStyle='$bg';ctx.fillRect(0,0,w,h);
    for(const p of f){
      p.x+=p.vx;p.y+=p.vy;if(p.x<0||p.x>w)p.vx*=-1;if(p.y<0||p.y>h)p.vy*=-1;
      const a=0.25+0.75*Math.abs(Math.sin(t+p.p));
      ctx.fillStyle='$col';ctx.globalAlpha=a;ctx.beginPath();ctx.arc(p.x,p.y,3,0,6.28);ctx.fill();
    }
    ctx.globalAlpha=1;
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun petalsHtml(bg: String, col: String) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
const p=Array.from({length:40},()=>({x:Math.random()*innerWidth,y:Math.random()*innerHeight,sp:1+Math.random()*1.8,s:5+Math.random()*5,a:Math.random()*6.28}));
let t=0,last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;t+=0.03;ctx.fillStyle='$bg';ctx.fillRect(0,0,w,h);ctx.fillStyle='$col';
    for(const k of p){k.y+=k.sp;k.x+=Math.sin(t+k.a)*0.9;if(k.y>h+15){k.y=-10;k.x=Math.random()*w;}ctx.beginPath();ctx.ellipse(k.x,k.y,k.s,k.s*0.5,t+k.a,0,6.28);ctx.fill();}
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun snowHtml(bg: String) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
const f=Array.from({length:90},()=>({x:Math.random()*innerWidth,y:Math.random()*innerHeight,r:1.2+Math.random()*3,sp:0.8+Math.random()*1.8}));
let last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;ctx.fillStyle='$bg';ctx.fillRect(0,0,w,h);ctx.fillStyle='rgba(255,255,255,0.85)';
    for(const s of f){s.y+=s.sp;s.x+=Math.sin(s.y*0.02)*0.4;if(s.y>h){s.y=-5;s.x=Math.random()*w;}ctx.beginPath();ctx.arc(s.x,s.y,s.r,0,6.28);ctx.fill();}
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun stormHtml() = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h,flash=0;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
const d=Array.from({length:120},()=>({x:Math.random()*innerWidth,y:Math.random()*innerHeight,sp:9+Math.random()*6}));
let last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;ctx.fillStyle='#080D18';ctx.fillRect(0,0,w,h);
    if(Math.random()>0.985)flash=0.8;
    if(flash>0.02){ctx.fillStyle=`rgba(220,235,255,${'$'}{flash})`;ctx.fillRect(0,0,w,h);flash*=0.82;}
    ctx.strokeStyle='rgba(150,210,255,0.5)';ctx.lineWidth=1.5;
    for(const r of d){r.y+=r.sp;r.x-=1.5;if(r.y>h){r.y=-10;r.x=Math.random()*w;}ctx.beginPath();ctx.moveTo(r.x,r.y);ctx.lineTo(r.x-2,r.y+14);ctx.stroke();}
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun touchAttractHtml(c1: String, c2: String) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
const p=Array.from({length:95},(_,i)=>({x:Math.random()*innerWidth,y:Math.random()*innerHeight,vx:(Math.random()-0.5)*2,vy:(Math.random()-0.5)*2,col:i%2?'$c1':'$c2'}));
let last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;ctx.fillStyle='rgba(8,11,18,0.22)';ctx.fillRect(0,0,w,h);
    const t=window.CODEWALL_TOUCH||{};
    for(const k of p){
      if(t.active){const dx=t.px-k.x,dy=t.py-k.y,d=Math.hypot(dx,dy)||1;k.vx+=(dx/d)*0.45;k.vy+=(dy/d)*0.45;}
      k.vx*=0.97;k.vy*=0.97;k.x+=k.vx;k.y+=k.vy;
      if(k.x<0||k.x>w)k.vx*=-1;if(k.y<0||k.y>h)k.vy*=-1;
      ctx.fillStyle=k.col;ctx.beginPath();ctx.arc(k.x,k.y,2.8,0,6.28);ctx.fill();
    }
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun kaleidoscopeHtml() = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
let t=0,last=0;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;t+=0.03;ctx.fillStyle='rgba(8,10,18,0.12)';ctx.fillRect(0,0,w,h);
    const touch=window.CODEWALL_TOUCH||{};
    const rx=touch.active?(touch.x-0.5)*180:Math.cos(t)*90,ry=touch.active?(touch.y-0.5)*180:Math.sin(t*1.3)*90;
    ctx.save();ctx.translate(w/2,h/2);
    for(let i=0;i<12;i++){ctx.rotate(6.283/12);ctx.fillStyle=`hsl(${'$'}{(t*40+i*30)%360},90%,60%)`;ctx.beginPath();ctx.arc(rx,ry,5,0,6.28);ctx.fill();}
    ctx.restore();
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun touchRipplesHtml(c1: String, c2: String) = """
<canvas id="c"></canvas>
<script>
const c=document.getElementById('c'),ctx=c.getContext('2d');
let w,h;function r(){w=c.width=innerWidth;h=c.height=innerHeight}r();addEventListener('resize',r);
const rp=[];let last=0,was=false;
function loop(now){
  const fps=window.__codewallTargetFps||120;
  if(!window.__codewallPaused&&now-last>=1000/fps){
    last=now;ctx.fillStyle='rgba(8,12,20,0.25)';ctx.fillRect(0,0,w,h);
    const t=window.CODEWALL_TOUCH||{};
    if(t.active&&(!was||Math.random()>0.75))rp.push({x:t.px,y:t.py,r:6,a:1,col:Math.random()>0.5?'$c1':'$c2'});
    was=Boolean(t.active);
    if(Math.random()>0.95)rp.push({x:Math.random()*w,y:Math.random()*h,r:4,a:0.8,col:'$c1'});
    for(let i=rp.length-1;i>=0;i--){
      const k=rp[i];k.r+=4.5;k.a*=0.94;ctx.strokeStyle=k.col;ctx.globalAlpha=k.a;ctx.lineWidth=2.4;
      ctx.beginPath();ctx.arc(k.x,k.y,k.r,0,6.28);ctx.stroke();if(k.a<0.03)rp.splice(i,1);
    }
    ctx.globalAlpha=1;
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>""".trimIndent()

    private fun cssPulseRings(c1: String, c2: String) = """
.stage { background: #0B0E14; display:flex; align-items:center; justify-content:center; }
.canvas { width:240px; height:240px; border-radius:50%; border:4px solid $c1; box-shadow:0 0 40px $c2; animation:pulse 3s ease-in-out infinite; position:relative; inset:auto; }
@keyframes pulse { 0%,100%{transform:scale(0.85);opacity:0.7;} 50%{transform:scale(1.25);opacity:1;} }
""".trimIndent()

    private fun cssGradientShift(bg: String, c1: String, c2: String, c3: String) = """
.stage { background: linear-gradient(135deg, $bg, $c1, $c2, $c3); background-size: 350% 350%; animation: shift 12s ease infinite; }
@keyframes shift { 0%,100%{background-position:0% 50%;} 50%{background-position:100% 50%;} }
""".trimIndent()

    private fun pyDnaHelix() = """
import math
def animate(t):
    clear("#080B12")
    cx = width / 2
    for i in range(28):
        y = (i / 27) * (height * 0.72) + height * 0.14
        x1 = cx + math.sin(i * 0.4 + t * 2.2) * 85
        x2 = cx - math.sin(i * 0.4 + t * 2.2) * 85
        line(x1, y, x2, y, "rgba(255,255,255,0.2)", 1.5)
        circle(x1, y, 6, "#00E5FF")
        circle(x2, y, 6, "#7C4DFF")
""".trimIndent()

    private fun pyLissajous() = """
import math
def animate(t):
    clear("#070910")
    cx, cy = width / 2, height / 2
    px, py = None, None
    for i in range(140):
        a = (i / 140) * math.tau
        x = cx + math.sin(3 * a + t) * (width * 0.36)
        y = cy + math.sin(4 * a + t * 0.7) * (height * 0.28)
        col = hsv_to_rgb((i / 140 + t * 0.1) % 1.0, 0.9, 1.0)
        if px is not None:
            line(px, py, x, y, col, 2.2)
        px, py = x, y
""".trimIndent()

    private fun pyRadarSweep() = """
import math
def animate(t):
    clear("#040D0A")
    cx, cy = width / 2, height / 2
    for r in range(40, 180, 35):
        circle(cx, cy, r, "rgba(0,230,118,0.25)", False, 1.5)
    ang = t * 1.8
    line(cx, cy, cx + math.cos(ang) * 175, cy + math.sin(ang) * 175, "#00E676", 3)
    circle(cx + math.cos(ang - 0.5) * 95, cy + math.sin(ang - 0.5) * 95, 5, "#B9F6CA")
""".trimIndent()

    private fun pyBouncingOrbs() = """
import math
def animate(t):
    clear("#090C16")
    for i in range(14):
        x = width * (0.5 + 0.38 * math.sin(t * (0.7 + i * 0.08) + i))
        y = height * (0.5 + 0.38 * math.cos(t * (0.6 + i * 0.06) + i * 1.3))
        circle(x, y, 12 + (i % 4) * 4, hsv_to_rgb((i / 14 + t * 0.05) % 1.0, 0.85, 1.0))
""".trimIndent()

    private fun pyMandala() = """
import math
def animate(t):
    clear("#070812")
    cx, cy = width / 2, height / 2
    for k in range(16):
        a = (k / 16) * math.tau + t * 0.4
        r = 65 + 45 * math.sin(t * 1.5 + k)
        circle(cx + math.cos(a) * r, cy + math.sin(a) * r, 22, hsv_to_rgb((k / 16 + t * 0.08) % 1.0, 0.8, 1.0), False, 2)
""".trimIndent()

    private fun glslTunnel() = """
precision highp float;
uniform float u_time;
uniform vec2 u_resolution;
void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * u_resolution.xy) / min(u_resolution.x, u_resolution.y);
    float r = length(uv) + 0.001;
    float a = atan(uv.y, uv.x);
    float v = sin(1.0 / r * 3.0 - u_time * 3.0) * cos(a * 6.0 + u_time);
    gl_FragColor = vec4(0.3 + 0.4 * v, 0.2 + 0.5 * sin(v + 1.0), 0.7 + 0.3 * cos(v), 1.0);
}""".trimIndent()

    private fun glslLava() = """
precision highp float;
uniform float u_time;
uniform vec2 u_resolution;
void main() {
    vec2 uv = gl_FragCoord.xy / u_resolution.xy * 4.0;
    float v = sin(uv.x + u_time) + sin(uv.y - u_time) + sin(uv.x + uv.y + u_time * 0.5);
    gl_FragColor = vec4(0.7 + 0.3 * sin(v), 0.25 + 0.25 * cos(v), 0.05, 1.0);
}""".trimIndent()

    private fun glslCaustics() = """
precision highp float;
uniform float u_time;
uniform vec2 u_resolution;
void main() {
    vec2 uv = gl_FragCoord.xy / u_resolution.xy * 6.0;
    float v = abs(sin(uv.x + sin(uv.y + u_time)) + cos(uv.y + cos(uv.x - u_time)));
    gl_FragColor = vec4(0.0, 0.35 + 0.45 * (1.0 - v * 0.5), 0.65 + 0.35 * (1.0 - v * 0.5), 1.0);
}""".trimIndent()

    private fun glslQuantum() = """
precision highp float;
uniform float u_time;
uniform vec2 u_resolution;
void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * u_resolution.xy) / min(u_resolution.x, u_resolution.y);
    float d1 = length(uv - vec2(0.25 * sin(u_time), 0.2));
    float d2 = length(uv + vec2(0.25 * cos(u_time), 0.2));
    float v = sin(d1 * 24.0 - u_time * 4.0) + sin(d2 * 24.0 - u_time * 4.0);
    gl_FragColor = vec4(0.4 + 0.3 * v, 0.2 + 0.3 * cos(v), 0.8, 1.0);
}""".trimIndent()
}
