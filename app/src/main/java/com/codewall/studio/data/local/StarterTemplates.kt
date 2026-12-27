package com.codewall.studio.data.local

import com.codewall.studio.runtime.CodeType

object StarterTemplates {

    fun getAll(): List<WallpaperProjectEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            WallpaperProjectEntity(
                title = "starboyzind Touch Reactor",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = STARBOYZIND_TOUCH_HTML,
                targetFps = 60,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                updatedAt = now
            ),
            WallpaperProjectEntity(
                title = "Neon Matrix Digital Rain",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = MATRIX_RAIN_HTML,
                targetFps = 60,
                touchEnabled = true,
                isStarter = true,
                updatedAt = now - 1000
            ),
            WallpaperProjectEntity(
                title = "Aurora Liquid Mesh Gradient",
                codeType = CodeType.PURE_CSS.name,
                cssCode = AURORA_CSS,
                targetFps = 60,
                touchEnabled = false,
                isStarter = true,
                updatedAt = now - 2000
            ),
            WallpaperProjectEntity(
                title = "Cyber Live Clock & Battery Ring",
                codeType = CodeType.SPLIT_WEB.name,
                htmlCode = CYBER_CLOCK_HTML,
                cssCode = CYBER_CLOCK_CSS,
                jsCode = CYBER_CLOCK_JS,
                targetFps = 30,
                touchEnabled = false,
                isStarter = true,
                updatedAt = now - 3000
            ),
            WallpaperProjectEntity(
                title = "Deep Space Warp Starfield",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = STARFIELD_HTML,
                targetFps = 60,
                touchEnabled = true,
                isStarter = true,
                updatedAt = now - 4000
            ),
            WallpaperProjectEntity(
                title = "Python Neon Spirograph & Geometry",
                codeType = CodeType.PYTHON.name,
                pythonCode = PYTHON_SPIROGRAPH,
                targetFps = 60,
                touchEnabled = true,
                isStarter = true,
                updatedAt = now - 5000
            ),
            WallpaperProjectEntity(
                title = "Interactive Touch Particles",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = TOUCH_PARTICLES_HTML,
                targetFps = 60,
                touchEnabled = true,
                isStarter = true,
                updatedAt = now - 6000
            ),
            WallpaperProjectEntity(
                title = "Plasma Nebula GLSL Shader",
                codeType = CodeType.GLSL_SHADER.name,
                glslCode = PLASMA_GLSL,
                targetFps = 60,
                touchEnabled = true,
                isStarter = true,
                updatedAt = now - 7000
            ),
            WallpaperProjectEntity(
                title = "Cyberpunk Neon Grid Pulse",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = CYBERPUNK_GRID_HTML,
                targetFps = 60,
                touchEnabled = true,
                isStarter = true,
                updatedAt = now - 8000
            ),
            WallpaperProjectEntity(
                title = "Python Galaxy Vortex",
                codeType = CodeType.PYTHON.name,
                pythonCode = PYTHON_GALAXY_VORTEX,
                targetFps = 60,
                touchEnabled = true,
                isStarter = true,
                updatedAt = now - 9000
            )
        )
    }

    private val MATRIX_RAIN_HTML = """
<canvas id="matrix"></canvas>
<script>
const canvas = document.getElementById("matrix");
const ctx = canvas.getContext("2d");
const chars = "01アイウエオカキクケコサシスセソタチツテトCODEWALL";
const fontSize = 16;
let drops = [];

function resize() {
  canvas.width = window.innerWidth;
  canvas.height = window.innerHeight;
  const cols = Math.floor(canvas.width / fontSize);
  drops = Array.from({ length: cols }, () => Math.random() * -40);
}
resize();
window.addEventListener("resize", resize);

let last = 0;
function draw(now) {
  const fps = window.__codewallTargetFps || 60;
  if (!window.__codewallPaused && now - last >= 1000 / fps) {
    last = now;
    ctx.fillStyle = "rgba(8, 12, 18, 0.08)";
    ctx.fillRect(0, 0, canvas.width, canvas.height);
    ctx.font = fontSize + "px monospace";
    for (let i = 0; i < drops.length; i++) {
      const ch = chars[Math.floor(Math.random() * chars.length)];
      const x = i * fontSize;
      const y = drops[i] * fontSize;
      ctx.fillStyle = Math.random() > 0.94 ? "#FFFFFF" : (i % 3 === 0 ? "#00E5FF" : "#7C4DFF");
      ctx.fillText(ch, x, y);
      if (y > canvas.height && Math.random() > 0.975) drops[i] = 0;
      drops[i] += 0.65;
    }
  }
  requestAnimationFrame(draw);
}
requestAnimationFrame(draw);
</script>
    """.trimIndent()

    private val AURORA_CSS = """
.stage {
  background: radial-gradient(circle at 20% 20%, #190d3a 0%, #0b0e14 55%, #061b24 100%);
  position: relative;
}

.stage::before,
.stage::after,
.canvas {
  content: "";
  position: absolute;
  inset: -30%;
  border-radius: 45%;
  filter: blur(72px);
  opacity: 0.65;
  mix-blend-mode: screen;
}

.stage::before {
  background: radial-gradient(circle at 35% 40%, #7c4dff, transparent 60%);
  animation: driftA 14s ease-in-out infinite alternate;
}

.stage::after {
  background: radial-gradient(circle at 70% 60%, #00e5ff, transparent 58%);
  animation: driftB 18s ease-in-out infinite alternate;
}

.canvas {
  background: radial-gradient(circle at 50% 80%, #ff4081, transparent 52%);
  opacity: 0.4;
  animation: driftC 22s ease-in-out infinite alternate;
}

@keyframes driftA {
  0% { transform: translate(-12%, -8%) scale(1) rotate(0deg); }
  100% { transform: translate(14%, 12%) scale(1.18) rotate(35deg); }
}

@keyframes driftB {
  0% { transform: translate(10%, -10%) scale(1.1) rotate(0deg); }
  100% { transform: translate(-15%, 14%) scale(0.95) rotate(-40deg); }
}

@keyframes driftC {
  0% { transform: translate(-8%, 10%) scale(0.95); }
  100% { transform: translate(12%, -14%) scale(1.2); }
}
    """.trimIndent()

    private val CYBER_CLOCK_HTML = """
<div class="hud">
  <svg class="ring" viewBox="0 0 220 220">
    <circle class="bg" cx="110" cy="110" r="94" />
    <circle id="bat-arc" class="fg" cx="110" cy="110" r="94" />
  </svg>
  <div class="center">
    <div id="clock" class="time">00:00:00</div>
    <div id="date" class="date">CODEWALL HUD</div>
    <div id="bat" class="bat">BAT 100%</div>
  </div>
</div>
    """.trimIndent()

    private val CYBER_CLOCK_CSS = """
body {
  background: radial-gradient(circle at 50% 45%, #161b2e 0%, #0b0e14 75%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: 'Courier New', monospace;
  color: #e8eefc;
}
.hud {
  position: relative;
  width: 260px;
  height: 260px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.ring {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}
circle {
  fill: none;
  stroke-width: 10;
  stroke-linecap: round;
}
circle.bg {
  stroke: rgba(124, 77, 255, 0.18);
}
circle.fg {
  stroke: #00e5ff;
  stroke-dasharray: 590;
  stroke-dashoffset: 0;
  filter: drop-shadow(0 0 10px rgba(0, 229, 255, 0.7));
  transition: stroke-dashoffset 0.6s ease;
}
.center { text-align: center; }
.time {
  font-size: 32px;
  font-weight: 700;
  letter-spacing: 2px;
  color: #ffffff;
}
.date {
  margin-top: 6px;
  font-size: 12px;
  letter-spacing: 2px;
  color: #9aa7c7;
}
.bat {
  margin-top: 10px;
  font-size: 13px;
  color: #00e5ff;
  font-weight: 700;
}
    """.trimIndent()

    private val CYBER_CLOCK_JS = """
const clockEl = document.getElementById("clock");
const dateEl = document.getElementById("date");
const batEl = document.getElementById("bat");
const arcEl = document.getElementById("bat-arc");
const CIRC = 2 * Math.PI * 94;

function updateHud() {
  const now = new Date();
  const timeStr = window.CODEWALL_TIME || now.toTimeString().slice(0, 8);
  const dateStr = window.CODEWALL_DATE || now.toDateString();
  const bat = typeof window.CODEWALL_BATTERY === "number" ? window.CODEWALL_BATTERY : 100;
  const chg = window.CODEWALL_CHARGING ? " ⚡" : "";

  clockEl.textContent = timeStr;
  dateEl.textContent = dateStr.toUpperCase();
  batEl.textContent = "BAT " + bat + "%" + chg;
  arcEl.style.strokeDasharray = CIRC;
  arcEl.style.strokeDashoffset = CIRC * (1 - Math.max(0, Math.min(100, bat)) / 100);
}
updateHud();
setInterval(updateHud, 500);
    """.trimIndent()

    private val STARFIELD_HTML = """
<canvas id="stars"></canvas>
<script>
const canvas = document.getElementById("stars");
const ctx = canvas.getContext("2d");
let w, h, stars = [];
const COUNT = 260;

function init() {
  w = canvas.width = window.innerWidth;
  h = canvas.height = window.innerHeight;
  stars = Array.from({ length: COUNT }, () => ({
    x: (Math.random() - 0.5) * w,
    y: (Math.random() - 0.5) * h,
    z: Math.random() * w
  }));
}
init();
window.addEventListener("resize", init);

let last = 0;
function loop(now) {
  const fps = window.__codewallTargetFps || 60;
  if (!window.__codewallPaused && now - last >= 1000 / fps) {
    last = now;
    ctx.fillStyle = "rgba(6, 8, 15, 0.35)";
    ctx.fillRect(0, 0, w, h);
    const cx = w * (window.CODEWALL_TOUCH && window.CODEWALL_TOUCH.active ? window.CODEWALL_TOUCH.x : 0.5);
    const cy = h * (window.CODEWALL_TOUCH && window.CODEWALL_TOUCH.active ? window.CODEWALL_TOUCH.y : 0.5);

    for (let s of stars) {
      s.z -= 6;
      if (s.z <= 1) {
        s.x = (Math.random() - 0.5) * w;
        s.y = (Math.random() - 0.5) * h;
        s.z = w;
      }
      const k = 180 / s.z;
      const px = s.x * k + cx;
      const py = s.y * k + cy;
      if (px >= 0 && px < w && py >= 0 && py < h) {
        const size = (1 - s.z / w) * 3.2;
        ctx.fillStyle = s.z % 2 < 1 ? "#00E5FF" : "#FFFFFF";
        ctx.beginPath();
        ctx.arc(px, py, Math.max(0.5, size), 0, Math.PI * 2);
        ctx.fill();
      }
    }
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>
    """.trimIndent()

    private val PYTHON_SPIROGRAPH = """
import math

def animate(t):
    clear("#070910")
    cx = width / 2
    cy = height / 2
    base_r = min(width, height) * 0.28
    petals = 7
    prev_x = None
    prev_y = None

    steps = 160
    for i in range(steps + 1):
        a = (i / steps) * math.tau * 2
        r = base_r * (0.65 + 0.35 * math.sin(petals * a + t * 1.4))
        x = cx + r * math.cos(a + t * 0.35)
        y = cy + r * math.sin(a + t * 0.35)
        hue = (i / steps + t * 0.08) % 1.0
        col = hsv_to_rgb(hue, 0.85, 1.0)
        if prev_x is not None:
            line(prev_x, prev_y, x, y, col, 2.5)
        prev_x = x
        prev_y = y

    for k in range(12):
        ang = (k / 12) * math.tau + t * 0.8
        ox = cx + math.cos(ang) * base_r * 1.15
        oy = cy + math.sin(ang) * base_r * 1.15
        circle(ox, oy, 4.5, hsv_to_rgb((k / 12 + t * 0.1) % 1.0, 0.9, 1.0))
    """.trimIndent()

    private val TOUCH_PARTICLES_HTML = """
<canvas id="p"></canvas>
<script>
const c = document.getElementById("p");
const ctx = c.getContext("2d");
let w, h;
function resize() { w = c.width = innerWidth; h = c.height = innerHeight; }
resize(); addEventListener("resize", resize);

const particles = Array.from({ length: 90 }, () => ({
  x: Math.random() * innerWidth,
  y: Math.random() * innerHeight,
  vx: (Math.random() - 0.5) * 1.6,
  vy: (Math.random() - 0.5) * 1.6,
  r: 2 + Math.random() * 2.5,
  col: Math.random() > 0.5 ? "#7C4DFF" : "#00E5FF"
}));

let last = 0;
function loop(now) {
  const fps = window.__codewallTargetFps || 60;
  if (!window.__codewallPaused && now - last >= 1000 / fps) {
    last = now;
    ctx.fillStyle = "rgba(11, 14, 20, 0.25)";
    ctx.fillRect(0, 0, w, h);

    const touch = window.CODEWALL_TOUCH || {};
    for (let i = 0; i < particles.length; i++) {
      const p = particles[i];
      if (touch.active) {
        const dx = touch.px - p.x;
        const dy = touch.py - p.y;
        const d = Math.hypot(dx, dy) || 1;
        if (d < 220) {
          p.vx += (dx / d) * 0.28;
          p.vy += (dy / d) * 0.28;
        }
      }
      p.vx *= 0.985;
      p.vy *= 0.985;
      p.x += p.vx;
      p.y += p.vy;
      if (p.x < 0 || p.x > w) p.vx *= -1;
      if (p.y < 0 || p.y > h) p.vy *= -1;

      ctx.fillStyle = p.col;
      ctx.beginPath();
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
      ctx.fill();

      for (let j = i + 1; j < particles.length; j++) {
        const q = particles[j];
        const dist = Math.hypot(p.x - q.x, p.y - q.y);
        if (dist < 105) {
          ctx.strokeStyle = "rgba(0, 229, 255, " + (1 - dist / 105) * 0.28 + ")";
          ctx.lineWidth = 1;
          ctx.beginPath();
          ctx.moveTo(p.x, p.y);
          ctx.lineTo(q.x, q.y);
          ctx.stroke();
        }
      }
    }
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>
    """.trimIndent()

    private val PLASMA_GLSL = """
precision highp float;
uniform float u_time;
uniform vec2 u_resolution;
uniform vec2 u_touch;

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * u_resolution.xy) / min(u_resolution.x, u_resolution.y);
    float t = u_time * 0.6;
    float v = sin(uv.x * 4.0 + t) + sin(uv.y * 4.0 - t);
    v += sin((uv.x + uv.y) * 3.5 + t * 0.8);
    float d = length(uv - (u_touch - 0.5));
    v += sin(d * 8.0 - t * 2.0);
    vec3 col = vec3(
        0.38 + 0.35 * sin(v + 0.5),
        0.22 + 0.35 * sin(v + 2.2),
        0.65 + 0.35 * cos(v + 1.0)
    );
    gl_FragColor = vec4(col, 1.0);
}
    """.trimIndent()

    private val STARBOYZIND_TOUCH_HTML = """
<canvas id="sb"></canvas>
<script>
const canvas = document.getElementById("sb");
const ctx = canvas.getContext("2d");
let w, h;
function resize() { w = canvas.width = innerWidth; h = canvas.height = innerHeight; }
resize(); addEventListener("resize", resize);

const ripples = [];
const sparks = Array.from({ length: 110 }, (_, i) => ({
  x: Math.random() * innerWidth,
  y: Math.random() * innerHeight,
  vx: (Math.random() - 0.5) * 1.4,
  vy: (Math.random() - 0.5) * 1.4,
  size: 1.5 + Math.random() * 2.5,
  hue: i % 2 === 0 ? 190 : 268
}));

let wasActive = false;
let t = 0;
let last = 0;

function spawnRipple(x, y) {
  ripples.push({ x, y, r: 6, alpha: 1.0, hue: Math.random() > 0.5 ? "#00E5FF" : "#7C4DFF" });
}

function loop(now) {
  const fps = window.__codewallTargetFps || 60;
  if (!window.__codewallPaused && now - last >= 1000 / fps) {
    last = now;
    t += 0.02;

    ctx.fillStyle = "rgba(8, 10, 18, 0.22)";
    ctx.fillRect(0, 0, w, h);

    const touch = window.CODEWALL_TOUCH || {};
    const tx = touch.active ? touch.px : w * 0.5;
    const ty = touch.active ? touch.py : h * 0.5;

    if (touch.active && (!wasActive || Math.random() > 0.72)) {
      spawnRipple(tx, ty);
    }
    wasActive = Boolean(touch.active);

    // Touch-reactive radial aura
    const auraRadius = touch.active ? 220 : 140;
    const aura = ctx.createRadialGradient(tx, ty, 0, tx, ty, auraRadius);
    aura.addColorStop(0, touch.active ? "rgba(0, 229, 255, 0.30)" : "rgba(124, 77, 255, 0.16)");
    aura.addColorStop(0.5, "rgba(124, 77, 255, 0.08)");
    aura.addColorStop(1, "rgba(0, 0, 0, 0)");
    ctx.fillStyle = aura;
    ctx.beginPath();
    ctx.arc(tx, ty, auraRadius, 0, Math.PI * 2);
    ctx.fill();

    // Expanding touch shockwave ripples
    for (let i = ripples.length - 1; i >= 0; i--) {
      const rp = ripples[i];
      rp.r += 5.5;
      rp.alpha *= 0.94;
      ctx.strokeStyle = rp.hue;
      ctx.globalAlpha = rp.alpha;
      ctx.lineWidth = 2.4;
      ctx.beginPath();
      ctx.arc(rp.x, rp.y, rp.r, 0, Math.PI * 2);
      ctx.stroke();
      ctx.globalAlpha = 1;
      if (rp.alpha < 0.03) ripples.splice(i, 1);
    }

    // Magnetic particles responding to hand touch
    for (const s of sparks) {
      if (touch.active) {
        const dx = tx - s.x;
        const dy = ty - s.y;
        const dist = Math.hypot(dx, dy) || 1;
        if (dist < 280) {
          s.vx += (dx / dist) * 0.45 - (dy / dist) * 0.18;
          s.vy += (dy / dist) * 0.45 + (dx / dist) * 0.18;
        }
      }
      s.vx *= 0.96;
      s.vy *= 0.96;
      s.x += s.vx;
      s.y += s.vy;
      if (s.x < 0) s.x = w; if (s.x > w) s.x = 0;
      if (s.y < 0) s.y = h; if (s.y > h) s.y = 0;

      ctx.fillStyle = `hsl(${'$'}{s.hue + Math.sin(t) * 20}, 95%, 65%)`;
      ctx.beginPath();
      ctx.arc(s.x, s.y, s.size, 0, Math.PI * 2);
      ctx.fill();
    }

    // Center glowing starboyzind emblem
    const cx = w / 2;
    const cy = h / 2;
    const pulse = 1 + 0.06 * Math.sin(t * 2.2) + (touch.active ? 0.08 : 0);
    ctx.save();
    ctx.translate(cx, cy);
    ctx.scale(pulse, pulse);
    ctx.font = "bold 28px monospace";
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    ctx.shadowColor = touch.active ? "#00E5FF" : "#7C4DFF";
    ctx.shadowBlur = touch.active ? 26 : 16;
    ctx.fillStyle = "#FFFFFF";
    ctx.fillText("starboyzind", 0, 0);
    ctx.font = "11px monospace";
    ctx.fillStyle = "#00E5FF";
    ctx.shadowBlur = 8;
    ctx.fillText(touch.active ? "TOUCH SYNC ACTIVE" : "TOUCH SCREEN TO REACT", 0, 28);
    ctx.restore();
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>
    """.trimIndent()

    private val CYBERPUNK_GRID_HTML = """
<canvas id="grid"></canvas>
<script>
const c = document.getElementById("grid");
const ctx = c.getContext("2d");
let w, h, offset = 0, last = 0;
function resize() { w = c.width = innerWidth; h = c.height = innerHeight; }
resize(); addEventListener("resize", resize);

function loop(now) {
  const fps = window.__codewallTargetFps || 60;
  if (!window.__codewallPaused && now - last >= 1000 / fps) {
    last = now;
    offset = (offset + 2.2) % 48;
    ctx.fillStyle = "#090414";
    ctx.fillRect(0, 0, w, h);

    const horizon = h * 0.45;
    const sunGrad = ctx.createLinearGradient(0, horizon - 110, 0, horizon);
    sunGrad.addColorStop(0, "#FF4081");
    sunGrad.addColorStop(1, "#7C4DFF");
    ctx.fillStyle = sunGrad;
    ctx.beginPath();
    ctx.arc(w / 2, horizon, 95, Math.PI, 0);
    ctx.fill();

    ctx.strokeStyle = "rgba(0, 229, 255, 0.35)";
    ctx.lineWidth = 1.2;
    for (let i = -10; i <= 10; i++) {
      ctx.beginPath();
      ctx.moveTo(w / 2 + i * 18, horizon);
      ctx.lineTo(w / 2 + i * 95, h);
      ctx.stroke();
    }
    for (let y = horizon; y < h; y += 26) {
      const yy = y + (offset * (y - horizon) / h);
      ctx.beginPath();
      ctx.moveTo(0, yy);
      ctx.lineTo(w, yy);
      ctx.stroke();
    }
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>
    """.trimIndent()

    private val PYTHON_GALAXY_VORTEX = """
import math

def animate(t):
    clear("#060810")
    cx = width / 2
    cy = height / 2
    arms = 4
    points = 120
    for i in range(points):
        frac = i / points
        angle = frac * math.tau * 3 + t * 0.7 + (i % arms) * (math.tau / arms)
        rad = frac * min(width, height) * 0.44
        x = cx + math.cos(angle) * rad
        y = cy + math.sin(angle) * rad
        col = hsv_to_rgb((frac * 0.6 + t * 0.05) % 1.0, 0.85, 1.0)
        circle(x, y, 2.0 + (1.0 - frac) * 3.5, col)
    """.trimIndent()
}

