package com.codewall.studio.data.local

import android.content.Context
import com.codewall.studio.runtime.CodeType

object StarterTemplates {

    fun getAll(context: Context): List<WallpaperProjectEntity> {
        val now = System.currentTimeMillis()
        val assetStarters = loadAssetWallpapers(context, now)
        return assetStarters + listOf(
            WallpaperProjectEntity(
                title = "starboyzind Touch Reactor",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = STARBOYZIND_TOUCH_HTML,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                category = "Interactive",
                updatedAt = now
            ),
            WallpaperProjectEntity(
                title = "Live Weather Village",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = WEATHER_VILLAGE_HTML,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                isPremium = true,
                category = "Nature & Weather",
                updatedAt = now - 200
            ),
            WallpaperProjectEntity(
                title = "Interactive Living Snake",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = LIVING_SNAKE_HTML,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                isPremium = true,
                category = "Interactive",
                updatedAt = now - 400
            ),
            WallpaperProjectEntity(
                title = "Random Message Rain",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = MESSAGE_RAIN_HTML,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                category = "Neon & Cyber",
                updatedAt = now - 600
            ),
            WallpaperProjectEntity(
                title = "Neon Matrix Digital Rain",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = MATRIX_RAIN_HTML,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                category = "Neon & Cyber",
                updatedAt = now - 1000
            ),
            WallpaperProjectEntity(
                title = "Aurora Liquid Mesh Gradient",
                codeType = CodeType.PURE_CSS.name,
                cssCode = AURORA_CSS,
                targetFps = 120,
                touchEnabled = false,
                isStarter = true,
                isLocked = true,
                category = "Nature & Weather",
                updatedAt = now - 2000
            ),
            WallpaperProjectEntity(
                title = "Cyber Live Clock & Battery Ring",
                codeType = CodeType.SPLIT_WEB.name,
                htmlCode = CYBER_CLOCK_HTML,
                cssCode = CYBER_CLOCK_CSS,
                jsCode = CYBER_CLOCK_JS,
                targetFps = 120,
                touchEnabled = false,
                isStarter = true,
                isLocked = true,
                category = "Neon & Cyber",
                updatedAt = now - 3000
            ),
            WallpaperProjectEntity(
                title = "Deep Space Warp Starfield",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = STARFIELD_HTML,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                category = "Space",
                updatedAt = now - 4000
            ),
            WallpaperProjectEntity(
                title = "Python Neon Spirograph & Geometry",
                codeType = CodeType.PYTHON.name,
                pythonCode = PYTHON_SPIROGRAPH,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                category = "Python Art",
                updatedAt = now - 5000
            ),
            WallpaperProjectEntity(
                title = "Interactive Touch Particles",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = TOUCH_PARTICLES_HTML,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                category = "Interactive",
                updatedAt = now - 6000
            ),
            WallpaperProjectEntity(
                title = "Plasma Nebula GLSL Shader",
                codeType = CodeType.GLSL_SHADER.name,
                glslCode = PLASMA_GLSL,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                category = "Shaders",
                updatedAt = now - 7000
            ),
            WallpaperProjectEntity(
                title = "Cyberpunk Neon Grid Pulse",
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = CYBERPUNK_GRID_HTML,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                category = "Neon & Cyber",
                updatedAt = now - 8000
            ),
            WallpaperProjectEntity(
                title = "Python Galaxy Vortex",
                codeType = CodeType.PYTHON.name,
                pythonCode = PYTHON_GALAXY_VORTEX,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                category = "Python Art",
                updatedAt = now - 9000
            )
        )
    }

    private data class AssetWallpaperSpec(
        val fileName: String,
        val title: String,
        val category: String,
        val isPremium: Boolean = false
    )

    private fun loadAssetWallpapers(context: Context, baseTime: Long): List<WallpaperProjectEntity> {
        val specs = listOf(
            AssetWallpaperSpec("01-raymarched-cyber-city-rain.html", "8K Cyber City Rain", "Neon & Cyber", isPremium = true),
            AssetWallpaperSpec("02-gargantua-black-hole-8k.html", "8K Gargantua Black Hole", "Space", isPremium = true),
            AssetWallpaperSpec("03-curl-noise-galaxy-vortex.html", "8K Galaxy Curl Vortex", "Space"),
            AssetWallpaperSpec("04-volumetric-fbm-aurora-mountains.html", "8K Aurora Mountains", "Nature & Weather"),
            AssetWallpaperSpec("05-mandelbulb-3d-fractal.html", "8K Mandelbulb 3D Fractal", "Shaders", isPremium = true),
            AssetWallpaperSpec("06-liquid-ferrofluid-chrome.html", "8K Liquid Ferrofluid Chrome", "Shaders"),
            AssetWallpaperSpec("07-bioluminescent-jelly-abyss.html", "8K Bioluminescent Jelly Abyss", "Nature & Weather"),
            AssetWallpaperSpec("08-matrix-3d-code-rain-8k.html", "8K Matrix 3D Code Rain", "Neon & Cyber"),
            AssetWallpaperSpec("09-solar-plasma-inferno.html", "8K Solar Plasma Inferno", "Space"),
            AssetWallpaperSpec("10-sacred-kaleidoscope-8k.html", "8K Sacred Kaleidoscope", "Shaders"),
            AssetWallpaperSpec("11-ethereal-sakura-moon-8k.html", "8K Ethereal Sakura Moon", "Nature & Weather"),
            AssetWallpaperSpec("12-quantum-tunnel-warp-8k.html", "8K Quantum Tunnel Warp", "Space"),
            AssetWallpaperSpec("13-8k-interactive-fluid-ripples.html", "8K Neon Fluid Ripples", "Interactive"),
            AssetWallpaperSpec("14-8k-interactive-gravity-orbs.html", "8K Touch Gravity Orbs", "Interactive"),
            AssetWallpaperSpec("15-8k-python-lorenz-attractor.html", "8K Python Lorenz Attractor", "Python Art"),
            AssetWallpaperSpec("16-8k-python-neural-lattice.html", "8K Python Neural Lattice", "Python Art"),
            AssetWallpaperSpec("17-8k-daily-horizon-prism.html", "8K Daily Horizon Prism", "Daily"),
            AssetWallpaperSpec("18-8k-daily-cosmic-clock.html", "8K Daily Cosmic Clock", "Daily"),
            AssetWallpaperSpec("19-8k-white-obsidian-crystal-sculpture.html", "8K White Porcelain & Gold 3D", "Shaders"),
            AssetWallpaperSpec("20-8k-white-cyber-mech-kinetic-fluid.html", "8K White Ferrofluid & Prism", "Interactive"),
            AssetWallpaperSpec("aurora-matrix-wallpaper.html", "Aurora Matrix Stream", "Neon & Cyber"),
            AssetWallpaperSpec("Cherry Blossom Micro-Dot Live Wallpaper.html", "Cherry Blossom Micro-Dot", "Nature & Weather"),
            AssetWallpaperSpec("creepy-spider-wallpaper.html", "Creepy Spider Interactive", "Interactive"),
            AssetWallpaperSpec("crimson-pixel-eyes-wallpaper.html", "Crimson Pixel Eyes", "Interactive"),
            AssetWallpaperSpec("Global Live Weather & Location Micro-Dot Wallpaper.html", "Global Live Weather Micro-Dot", "Nature & Weather", isPremium = true),
            AssetWallpaperSpec("number-rain-touch-color.html", "Number Rain Touch Color", "Interactive"),
            AssetWallpaperSpec("particle-flowers-code-wallpaper.html", "Particle Flowers Bloom", "Nature & Weather"),
            AssetWallpaperSpec("Python Code Snake Live Wallpaper.html", "Python Code Snake Live", "Python Art")
        )

        return specs.mapIndexedNotNull { idx, spec ->
            val html = runCatching {
                context.assets.open("wallpapers/${spec.fileName}").bufferedReader().use { it.readText() }
            }.getOrNull() ?: return@mapIndexedNotNull null

            WallpaperProjectEntity(
                title = spec.title,
                codeType = CodeType.SINGLE_HTML.name,
                htmlCode = html,
                targetFps = 120,
                touchEnabled = true,
                isStarter = true,
                isLocked = true,
                isPremium = spec.isPremium,
                category = spec.category,
                updatedAt = baseTime + (specs.size - idx) * 100L
            )
        }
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

    private val WEATHER_VILLAGE_HTML = """
<canvas id="v"></canvas>
<script>
const c = document.getElementById("v");
const ctx = c.getContext("2d");
let w, h;
function resize() { w = c.width = innerWidth; h = c.height = innerHeight; }
resize(); addEventListener("resize", resize);

const clouds = Array.from({ length: 6 }, (_, i) => ({
  x: Math.random() * innerWidth,
  y: 60 + i * 28,
  s: 0.35 + Math.random() * 0.5,
  r: 34 + Math.random() * 24
}));
const stars = Array.from({ length: 70 }, () => ({
  x: Math.random(),
  y: Math.random() * 0.45,
  p: Math.random() * Math.PI * 2
}));
const raindrops = Array.from({ length: 120 }, () => ({
  x: Math.random() * innerWidth,
  y: Math.random() * innerHeight,
  sp: 8 + Math.random() * 6
}));
const cars = [
  { x: 40, dir: 1, sp: 1.7, col: "#FF5252" },
  { x: 260, dir: -1, sp: 1.35, col: "#00E5FF" },
  { x: 140, dir: 1, sp: 1.1, col: "#FFD740" }
];

let t = 0, last = 0, flash = 0;
function loop(now) {
  const fps = window.__codewallTargetFps || 60;
  if (!window.__codewallPaused && now - last >= 1000 / fps) {
    last = now;
    t += 0.02;

    const weather = window.CODEWALL_WEATHER || { condition: "CLEAR", tempC: 27, isDay: true };
    const isDay = weather.isDay !== false;
    const cond = (weather.condition || "CLEAR").toUpperCase();

    // Sky gradient based on day/night & weather
    const sky = ctx.createLinearGradient(0, 0, 0, h * 0.72);
    if (isDay) {
      if (cond === "RAIN" || cond === "STORM") {
        sky.addColorStop(0, "#2C3E50"); sky.addColorStop(1, "#5D6D7E");
      } else {
        sky.addColorStop(0, "#1A73E8"); sky.addColorStop(1, "#81D4FA");
      }
    } else {
      sky.addColorStop(0, "#050711"); sky.addColorStop(1, "#161B33");
    }
    ctx.fillStyle = sky;
    ctx.fillRect(0, 0, w, h);

    // Lightning flash for storms
    if (cond === "STORM" && Math.random() > 0.992) flash = 0.75;
    if (flash > 0.01) {
      ctx.fillStyle = `rgba(255,255,255,${'$'}{flash})`;
      ctx.fillRect(0, 0, w, h);
      flash *= 0.85;
    }

    // Stars at night
    if (!isDay) {
      for (const s of stars) {
        const a = 0.4 + 0.6 * Math.abs(Math.sin(t * 1.5 + s.p));
        ctx.fillStyle = `rgba(255,255,255,${'$'}{a})`;
        ctx.fillRect(s.x * w, s.y * h, 2, 2);
      }
    }

    // Sun or Moon
    const orbX = w * 0.78, orbY = h * 0.18;
    ctx.save();
    ctx.fillStyle = isDay ? "#FFD54F" : "#F5F3CE";
    ctx.shadowColor = isDay ? "#FFB300" : "#FFF9C4";
    ctx.shadowBlur = 28;
    ctx.beginPath();
    ctx.arc(orbX, orbY, isDay ? 34 : 26, 0, Math.PI * 2);
    ctx.fill();
    ctx.restore();

    // Clouds
    const cloudAlpha = (cond === "CLEAR") ? 0.45 : 0.85;
    for (const cl of clouds) {
      cl.x += cl.s;
      if (cl.x - 80 > w) cl.x = -80;
      ctx.fillStyle = isDay ? `rgba(255,255,255,${'$'}{cloudAlpha})` : `rgba(120,135,165,${'$'}{cloudAlpha * 0.55})`;
      ctx.beginPath();
      ctx.arc(cl.x, cl.y, cl.r, 0, Math.PI * 2);
      ctx.arc(cl.x + cl.r * 0.8, cl.y - 8, cl.r * 0.8, 0, Math.PI * 2);
      ctx.arc(cl.x - cl.r * 0.8, cl.y + 2, cl.r * 0.7, 0, Math.PI * 2);
      ctx.fill();
    }

    // Rolling hills
    const roadY = h * 0.78;
    ctx.fillStyle = isDay ? "#2E7D32" : "#112A1C";
    ctx.beginPath();
    ctx.moveTo(0, roadY);
    for (let x = 0; x <= w; x += 20) {
      ctx.lineTo(x, roadY - 55 - Math.sin(x * 0.01) * 28);
    }
    ctx.lineTo(w, h); ctx.lineTo(0, h); ctx.closePath(); ctx.fill();

    // Village houses
    const houses = [
      { x: w * 0.12, bw: 62, bh: 46, roof: "#C62828" },
      { x: w * 0.40, bw: 76, bh: 54, roof: "#6A1B9A" },
      { x: w * 0.68, bw: 58, bh: 42, roof: "#EF6C00" }
    ];
    for (const hs of houses) {
      const hy = roadY - hs.bh - 8;
      ctx.fillStyle = isDay ? "#EDE7F6" : "#262B3D";
      ctx.fillRect(hs.x, hy, hs.bw, hs.bh);
      ctx.fillStyle = hs.roof;
      ctx.beginPath();
      ctx.moveTo(hs.x - 6, hy);
      ctx.lineTo(hs.x + hs.bw / 2, hy - 26);
      ctx.lineTo(hs.x + hs.bw + 6, hy);
      ctx.closePath(); ctx.fill();
      // Windows glow warm at night
      ctx.fillStyle = isDay ? "#64B5F6" : "#FFD54F";
      ctx.fillRect(hs.x + 10, hy + 12, 14, 14);
      ctx.fillRect(hs.x + hs.bw - 24, hy + 12, 14, 14);
    }

    // Village road
    ctx.fillStyle = "#263238";
    ctx.fillRect(0, roadY - 8, w, 52);
    ctx.strokeStyle = "#FFD54F";
    ctx.setLineDash([18, 16]);
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.moveTo(0, roadY + 18);
    ctx.lineTo(w, roadY + 18);
    ctx.stroke();
    ctx.setLineDash([]);

    // Moving cars with headlights at night
    for (const car of cars) {
      car.x += car.dir * car.sp;
      if (car.dir > 0 && car.x > w + 60) car.x = -60;
      if (car.dir < 0 && car.x < -60) car.x = w + 60;
      const cy = car.dir > 0 ? roadY + 2 : roadY + 22;
      if (!isDay) {
        const beamX = car.dir > 0 ? car.x + 36 : car.x;
        const grad = ctx.createLinearGradient(beamX, cy + 8, beamX + car.dir * 70, cy + 8);
        grad.addColorStop(0, "rgba(255, 245, 157, 0.55)");
        grad.addColorStop(1, "rgba(255, 245, 157, 0)");
        ctx.fillStyle = grad;
        ctx.beginPath();
        ctx.moveTo(beamX, cy + 4);
        ctx.lineTo(beamX + car.dir * 70, cy - 10);
        ctx.lineTo(beamX + car.dir * 70, cy + 22);
        ctx.closePath(); ctx.fill();
      }
      ctx.fillStyle = car.col;
      ctx.fillRect(car.x, cy, 36, 15);
      ctx.fillStyle = "#B3E5FC";
      ctx.fillRect(car.x + 7, cy - 7, 22, 8);
      ctx.fillStyle = "#111";
      ctx.beginPath();
      ctx.arc(car.x + 8, cy + 16, 4.5, 0, Math.PI * 2);
      ctx.arc(car.x + 28, cy + 16, 4.5, 0, Math.PI * 2);
      ctx.fill();
    }

    // Rain / Snow / Fog overlay
    if (cond === "RAIN" || cond === "STORM") {
      ctx.strokeStyle = "rgba(179, 229, 252, 0.55)";
      ctx.lineWidth = 1.4;
      for (const d of raindrops) {
        d.y += d.sp; d.x -= 1.2;
        if (d.y > h) { d.y = -10; d.x = Math.random() * w; }
        ctx.beginPath();
        ctx.moveTo(d.x, d.y);
        ctx.lineTo(d.x - 2, d.y + 12);
        ctx.stroke();
      }
    } else if (cond === "FOG") {
      ctx.fillStyle = "rgba(210, 225, 240, 0.25)";
      ctx.fillRect(0, roadY - 120, w, 160);
    }

    // Live Weather HUD badge
    ctx.fillStyle = "rgba(0,0,0,0.45)";
    ctx.fillRect(14, 42, 168, 30);
    ctx.fillStyle = "#FFFFFF";
    ctx.font = "bold 12px monospace";
    ctx.fillText(`${'$'}{weather.tempC}°C • ${'$'}{cond} • ${'$'}{isDay ? "DAY" : "NIGHT"}`, 24, 61);
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>
    """.trimIndent()

    private val LIVING_SNAKE_HTML = """
<canvas id="snk"></canvas>
<script>
const c = document.getElementById("snk");
const ctx = c.getContext("2d");
let w, h;
function resize() { w = c.width = innerWidth; h = c.height = innerHeight; }
resize(); addEventListener("resize", resize);

let segCount = 26;
const maxSegs = 95;
const segs = Array.from({ length: segCount }, (_, i) => ({ x: 180 - i * 8, y: 300 }));
let angle = 0.4;
let panicTimer = 0;
let hitFlash = 0;
const hitRipples = [];
let frameTick = 0;
let last = 0;

function loop(now) {
  const fps = window.__codewallTargetFps || 60;
  if (!window.__codewallPaused && now - last >= 1000 / fps) {
    last = now;
    frameTick++;

    ctx.fillStyle = "rgba(8, 12, 18, 0.26)";
    ctx.fillRect(0, 0, w, h);

    const touch = window.CODEWALL_TOUCH || {};
    const head = segs[0];

    // If user touches near the snake, it recoils and flees rapidly!
    if (touch.active) {
      const dx = head.x - touch.px;
      const dy = head.y - touch.py;
      const dist = Math.hypot(dx, dy);
      if (dist < 170) {
        angle = Math.atan2(dy, dx);
        if (panicTimer <= 5) {
          hitFlash = 1.0;
          hitRipples.push({ x: touch.px, y: touch.py, r: 8, a: 1.0 });
        }
        panicTimer = 75;
      }
    }

    // Grow longer over time as it keeps slithering
    if (frameTick % 120 === 0 && segs.length < maxSegs) {
      const tail = segs[segs.length - 1];
      segs.push({ x: tail.x, y: tail.y });
    }

    if (panicTimer > 0) {
      panicTimer--;
      angle += Math.sin(frameTick * 0.45) * 0.14;
    } else {
      angle += Math.sin(frameTick * 0.05) * 0.06 + (Math.random() - 0.5) * 0.04;
    }

    const speed = panicTimer > 0 ? 7.8 : 2.9;
    head.x += Math.cos(angle) * speed;
    head.y += Math.sin(angle) * speed;

    // Bounce off screen edges smoothly
    const margin = 28;
    if (head.x < margin || head.x > w - margin) {
      angle = Math.PI - angle;
      head.x = Math.max(margin, Math.min(w - margin, head.x));
    }
    if (head.y < margin || head.y > h - margin) {
      angle = -angle;
      head.y = Math.max(margin, Math.min(h - margin, head.y));
    }

    // Follow-the-leader body kinematics
    const segSpacing = 9;
    for (let i = 1; i < segs.length; i++) {
      const prev = segs[i - 1];
      const cur = segs[i];
      const dx = prev.x - cur.x;
      const dy = prev.y - cur.y;
      const d = Math.hypot(dx, dy) || 1;
      if (d > segSpacing) {
        cur.x = prev.x - (dx / d) * segSpacing;
        cur.y = prev.y - (dy / d) * segSpacing;
      }
    }

    // Draw hit ripples
    for (let i = hitRipples.length - 1; i >= 0; i--) {
      const rp = hitRipples[i];
      rp.r += 5; rp.a *= 0.92;
      ctx.strokeStyle = `rgba(255, 82, 82, ${'$'}{rp.a})`;
      ctx.lineWidth = 2.5;
      ctx.beginPath();
      ctx.arc(rp.x, rp.y, rp.r, 0, Math.PI * 2);
      ctx.stroke();
      if (rp.a < 0.04) hitRipples.splice(i, 1);
    }

    // Draw snake body from tail to head
    for (let i = segs.length - 1; i >= 0; i--) {
      const s = segs[i];
      const tFrac = i / segs.length;
      const radius = 13 * (1 - tFrac * 0.72);
      ctx.fillStyle = hitFlash > 0.1
        ? `rgba(255, 82, 82, ${'$'}{0.5 + 0.5 * (1 - tFrac)})`
        : `hsl(${'$'}{150 + i * 2.5}, 85%, ${'$'}{55 - tFrac * 20}%)`;
      ctx.beginPath();
      ctx.arc(s.x, s.y, Math.max(2.5, radius), 0, Math.PI * 2);
      ctx.fill();
    }
    hitFlash *= 0.9;

    // Snake eyes + flicking forked tongue
    const hx = head.x, hy = head.y;
    const ex1 = hx + Math.cos(angle + 0.55) * 7;
    const ey1 = hy + Math.sin(angle + 0.55) * 7;
    const ex2 = hx + Math.cos(angle - 0.55) * 7;
    const ey2 = hy + Math.sin(angle - 0.55) * 7;
    ctx.fillStyle = "#FFFFFF";
    ctx.beginPath(); ctx.arc(ex1, ey1, 2.6, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.arc(ex2, ey2, 2.6, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#000000";
    ctx.beginPath(); ctx.arc(ex1, ey1, 1.3, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.arc(ex2, ey2, 1.3, 0, Math.PI * 2); ctx.fill();

    if (panicTimer > 0 || frameTick % 50 < 15) {
      const tx = hx + Math.cos(angle) * 20;
      const ty = hy + Math.sin(angle) * 20;
      ctx.strokeStyle = "#FF4081";
      ctx.lineWidth = 1.6;
      ctx.beginPath();
      ctx.moveTo(hx + Math.cos(angle) * 11, hy + Math.sin(angle) * 11);
      ctx.lineTo(tx, ty);
      ctx.lineTo(tx + Math.cos(angle + 0.4) * 5, ty + Math.sin(angle + 0.4) * 5);
      ctx.moveTo(tx, ty);
      ctx.lineTo(tx + Math.cos(angle - 0.4) * 5, ty + Math.sin(angle - 0.4) * 5);
      ctx.stroke();
    }

    ctx.fillStyle = "rgba(255,255,255,0.65)";
    ctx.font = "11px monospace";
    ctx.fillText(`LENGTH: ${'$'}{segs.length} • ${'$'}{panicTimer > 0 ? "FLEEING!" : "TAP SNAKE TO SCARE"}`, 16, 56);
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>
    """.trimIndent()

    private val MESSAGE_RAIN_HTML = """
<canvas id="mr"></canvas>
<script>
const c = document.getElementById("mr");
const ctx = c.getContext("2d");
let w, h;
function resize() { w = c.width = innerWidth; h = c.height = innerHeight; }
resize(); addEventListener("resize", resize);

const msgs = [
  "Keep Coding", "starboyzind", "Stay Focused", "Dream Big",
  "0 Errors", "Night Owl", "Create Magic", "Pure Logic",
  "Flow State", "Never Quit", "Build Future", "Code Is Art"
];

const drops = Array.from({ length: 28 }, () => ({
  x: Math.random() * innerWidth,
  y: Math.random() * innerHeight,
  sp: 1.8 + Math.random() * 2.6,
  msg: msgs[Math.floor(Math.random() * msgs.length)],
  col: Math.random() > 0.5 ? "#00E5FF" : "#B388FF",
  sz: 12 + Math.floor(Math.random() * 5)
}));

let last = 0;
function loop(now) {
  const fps = window.__codewallTargetFps || 60;
  if (!window.__codewallPaused && now - last >= 1000 / fps) {
    last = now;
    ctx.fillStyle = "rgba(9, 12, 18, 0.25)";
    ctx.fillRect(0, 0, w, h);

    for (const d of drops) {
      d.y += d.sp;
      if (d.y > h + 40) {
        d.y = -30;
        d.x = Math.random() * Math.max(100, w - 90);
        d.msg = msgs[Math.floor(Math.random() * msgs.length)];
      }
      ctx.strokeStyle = "rgba(0, 229, 255, 0.22)";
      ctx.lineWidth = 1;
      ctx.beginPath();
      ctx.moveTo(d.x, d.y - 24);
      ctx.lineTo(d.x, d.y - 8);
      ctx.stroke();

      ctx.fillStyle = d.col;
      ctx.font = `bold ${'$'}{d.sz}px monospace`;
      ctx.fillText(d.msg, d.x, d.y);
    }
  }
  requestAnimationFrame(loop);
}
requestAnimationFrame(loop);
</script>
    """.trimIndent()
}

