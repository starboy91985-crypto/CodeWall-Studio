package com.codewall.studio.runtime

/**
 * 100% offline Python-to-Canvas runtime & transpiler for CodeWall Studio.
 * Zero network calls, zero external CDN dependencies.
 */
object PythonRuntimeScript {
    val ENGINE_JS: String = """
(function() {
  "use strict";

  const canvas = document.getElementById("codewall-py-canvas");
  const ctx = canvas.getContext("2d", { alpha: false });

  function resizeCanvas() {
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const w = window.innerWidth || 360;
    const h = window.innerHeight || 640;
    canvas.width = Math.floor(w * dpr);
    canvas.height = Math.floor(h * dpr);
    canvas.style.width = w + "px";
    canvas.style.height = h + "px";
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }
  resizeCanvas();
  window.addEventListener("resize", resizeCanvas);

  // --- Python Standard Library Shims ---
  const __py_math = {
    pi: Math.PI,
    tau: Math.PI * 2,
    e: Math.E,
    inf: Infinity,
    nan: NaN,
    sin: Math.sin,
    cos: Math.cos,
    tan: Math.tan,
    asin: Math.asin,
    acos: Math.acos,
    atan: Math.atan,
    atan2: Math.atan2,
    sinh: Math.sinh,
    cosh: Math.cosh,
    tanh: Math.tanh,
    sqrt: Math.sqrt,
    pow: Math.pow,
    exp: Math.exp,
    log: Math.log,
    log10: Math.log10,
    log2: Math.log2,
    floor: Math.floor,
    ceil: Math.ceil,
    fabs: Math.abs,
    hypot: Math.hypot,
    radians: function(deg) { return deg * Math.PI / 180; },
    degrees: function(rad) { return rad * 180 / Math.PI; }
  };

  const __py_random = {
    random: function() { return Math.random(); },
    uniform: function(a, b) { return a + Math.random() * (b - a); },
    randint: function(a, b) { return Math.floor(Math.random() * (b - a + 1)) + a; },
    randrange: function(start, stop, step) {
      if (stop === undefined) { stop = start; start = 0; }
      step = step || 1;
      const count = Math.max(0, Math.ceil((stop - start) / step));
      return start + Math.floor(Math.random() * count) * step;
    },
    choice: function(arr) { return arr[Math.floor(Math.random() * arr.length)]; },
    shuffle: function(arr) {
      for (let i = arr.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        const tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
      }
      return arr;
    },
    seed: function() {}
  };

  function range(start, stop, step) {
    if (stop === undefined) { stop = start; start = 0; }
    step = step === undefined ? 1 : step;
    const out = [];
    if (step > 0) {
      for (let i = start; i < stop; i += step) out.push(i);
    } else if (step < 0) {
      for (let i = start; i > stop; i += step) out.push(i);
    }
    return out;
  }

  function len(x) {
    if (x == null) return 0;
    if (typeof x.length === "number") return x.length;
    if (typeof x === "object") return Object.keys(x).length;
    return 0;
  }

  function enumerate(iterable, start) {
    const s = start || 0;
    return Array.from(iterable).map(function(v, i) { return [s + i, v]; });
  }

  function zip() {
    const arrays = Array.from(arguments);
    if (arrays.length === 0) return [];
    const minLen = Math.min.apply(null, arrays.map(function(a) { return a.length; }));
    const out = [];
    for (let i = 0; i < minLen; i++) {
      out.push(arrays.map(function(a) { return a[i]; }));
    }
    return out;
  }

  function sum(arr, start) {
    let acc = start || 0;
    for (let i = 0; i < arr.length; i++) acc += arr[i];
    return acc;
  }

  function min() {
    if (arguments.length === 1 && Array.isArray(arguments[0])) return Math.min.apply(null, arguments[0]);
    return Math.min.apply(null, arguments);
  }

  function max() {
    if (arguments.length === 1 && Array.isArray(arguments[0])) return Math.max.apply(null, arguments[0]);
    return Math.max.apply(null, arguments);
  }

  function abs(x) { return Math.abs(x); }
  function round(x, n) {
    if (!n) return Math.round(x);
    const f = Math.pow(10, n);
    return Math.round(x * f) / f;
  }
  function int(x) { return parseInt(x, 10) || 0; }
  function float(x) { return parseFloat(x) || 0; }
  function str(x) { return String(x); }
  function bool(x) { return Boolean(x); }
  function list(x) { return x ? Array.from(x) : []; }
  function print() {
    if (window.CodeWallBridge && window.CodeWallBridge.onConsoleLog) {
      window.CodeWallBridge.onConsoleLog(Array.from(arguments).join(" "));
    }
  }

  // --- CodeWall Graphics API ---
  function clear(color) {
    ctx.fillStyle = color || "#000000";
    ctx.fillRect(0, 0, window.innerWidth || 360, window.innerHeight || 640);
  }

  function circle(x, y, r, color, fill, strokeWidth) {
    if (color === undefined) color = "#ffffff";
    if (fill === undefined) fill = true;
    if (strokeWidth === undefined) strokeWidth = 2;
    ctx.beginPath();
    ctx.arc(x, y, Math.max(0, r), 0, Math.PI * 2);
    if (fill) {
      ctx.fillStyle = color;
      ctx.fill();
    } else {
      ctx.strokeStyle = color;
      ctx.lineWidth = strokeWidth;
      ctx.stroke();
    }
  }

  function rect(x, y, w, h, color, fill, strokeWidth, radius) {
    if (color === undefined) color = "#ffffff";
    if (fill === undefined) fill = true;
    if (strokeWidth === undefined) strokeWidth = 2;
    ctx.beginPath();
    if (radius && radius > 0 && ctx.roundRect) {
      ctx.roundRect(x, y, w, h, radius);
    } else {
      ctx.rect(x, y, w, h);
    }
    if (fill) {
      ctx.fillStyle = color;
      ctx.fill();
    } else {
      ctx.strokeStyle = color;
      ctx.lineWidth = strokeWidth;
      ctx.stroke();
    }
  }

  function line(x1, y1, x2, y2, color, width) {
    ctx.beginPath();
    ctx.moveTo(x1, y1);
    ctx.lineTo(x2, y2);
    ctx.strokeStyle = color || "#ffffff";
    ctx.lineWidth = width === undefined ? 2 : width;
    ctx.stroke();
  }

  function polygon(points, color, fill, strokeWidth) {
    if (!points || points.length < 2) return;
    if (color === undefined) color = "#ffffff";
    if (fill === undefined) fill = true;
    if (strokeWidth === undefined) strokeWidth = 2;
    ctx.beginPath();
    ctx.moveTo(points[0][0], points[0][1]);
    for (let i = 1; i < points.length; i++) {
      ctx.lineTo(points[i][0], points[i][1]);
    }
    ctx.closePath();
    if (fill) {
      ctx.fillStyle = color;
      ctx.fill();
    } else {
      ctx.strokeStyle = color;
      ctx.lineWidth = strokeWidth;
      ctx.stroke();
    }
  }

  function text(s, x, y, color, size, align) {
    ctx.fillStyle = color || "#ffffff";
    ctx.font = (size || 20) + "px sans-serif";
    ctx.textAlign = align || "left";
    ctx.textBaseline = "middle";
    ctx.fillText(String(s), x, y);
  }

  function pixel(x, y, color) {
    ctx.fillStyle = color || "#ffffff";
    ctx.fillRect(x, y, 1, 1);
  }

  function hsv_to_rgb(h, s, v) {
    h = ((h % 1) + 1) % 1;
    const i = Math.floor(h * 6);
    const f = h * 6 - i;
    const p = v * (1 - s);
    const q = v * (1 - f * s);
    const t = v * (1 - (1 - f) * s);
    let r = 0, g = 0, b = 0;
    switch (i % 6) {
      case 0: r = v; g = t; b = p; break;
      case 1: r = q; g = v; b = p; break;
      case 2: r = p; g = v; b = t; break;
      case 3: r = p; g = q; b = v; break;
      case 4: r = t; g = p; b = v; break;
      case 5: r = v; g = p; b = q; break;
    }
    return "rgb(" + Math.round(r * 255) + "," + Math.round(g * 255) + "," + Math.round(b * 255) + ")";
  }

  function rgb(r, g, b, a) {
    if (a === undefined) return "rgb(" + Math.round(r) + "," + Math.round(g) + "," + Math.round(b) + ")";
    return "rgba(" + Math.round(r) + "," + Math.round(g) + "," + Math.round(b) + "," + a + ")";
  }

  // --- Lightweight Python-to-JS Transpiler ---
  function transpilePython(src) {
    const rawLines = src.replace(/\r\n/g, "\n").split("\n");
    const indentStack = [0];
    const out = [];
    const declaredVars = new Set(["width", "height", "battery", "charging", "time_str", "date_str", "touch_x", "touch_y", "touch_active"]);

    function replaceStringsAndComments(line) {
      let res = "";
      let i = 0;
      while (i < line.length) {
        const ch = line[i];
        if (ch === "#") break;
        if ((ch === "f" || ch === "F") && (line[i + 1] === '"' || line[i + 1] === "'")) {
          const quote = line[i + 1];
          i += 2;
          let content = "";
          while (i < line.length && line[i] !== quote) {
            if (line[i] === "\\" && i + 1 < line.length) {
              content += line[i] + line[i + 1];
              i += 2;
            } else if (line[i] === "{") {
              content += "${'$'}{";
              i++;
            } else {
              content += line[i];
              i++;
            }
          }
          i++;
          res += "`" + content + "`";
          continue;
        }
        if (ch === '"' || ch === "'") {
          const quote = ch;
          res += ch;
          i++;
          while (i < line.length) {
            res += line[i];
            if (line[i] === "\\" && i + 1 < line.length) {
              i++;
              res += line[i];
            } else if (line[i] === quote) {
              break;
            }
            i++;
          }
          i++;
          continue;
        }
        res += ch;
        i++;
      }
      return res;
    }

    function convertExpr(expr) {
      // Preserve string literals while converting Python operators
      const tokens = [];
      let cur = "";
      let inQuote = null;
      for (let i = 0; i < expr.length; i++) {
        const c = expr[i];
        if (inQuote) {
          cur += c;
          if (c === "\\" && i + 1 < expr.length) {
            i++;
            cur += expr[i];
          } else if (c === inQuote) {
            tokens.push({ str: true, val: cur });
            cur = "";
            inQuote = null;
          }
        } else if (c === '"' || c === "'" || c === "`") {
          if (cur) { tokens.push({ str: false, val: cur }); cur = ""; }
          inQuote = c;
          cur = c;
        } else {
          cur += c;
        }
      }
      if (cur) tokens.push({ str: Boolean(inQuote), val: cur });

      return tokens.map(function(t) {
        if (t.str) return t.val;
        let s = t.val;
        s = s.replace(/\bTrue\b/g, "true");
        s = s.replace(/\bFalse\b/g, "false");
        s = s.replace(/\bNone\b/g, "null");
        s = s.replace(/\band\b/g, "&&");
        s = s.replace(/\bor\b/g, "||");
        s = s.replace(/\bnot\s+in\b/g, "/*not_in*/");
        s = s.replace(/\bnot\b/g, "!");
        s = s.replace(/\/\//g, "/");
        s = s.replace(/([A-Za-z0-9_)\]]+)\s*\*\*\s*([A-Za-z0-9_(\-+]+)/g, "Math.pow($1,$2)");
        s = s.replace(/\.append\(/g, ".push(");
        return s;
      }).join("");
    }

    for (let idx = 0; idx < rawLines.length; idx++) {
      const cleaned = replaceStringsAndComments(rawLines[idx]);
      const trimmed = cleaned.trim();
      if (!trimmed) continue;

      const indent = cleaned.search(/\S/);
      while (indent < indentStack[indentStack.length - 1]) {
        indentStack.pop();
        out.push(" ".repeat(indentStack[indentStack.length - 1]) + "}");
      }

      // Imports
      if (/^import\s+math\b/.test(trimmed) || /^from\s+math\s+import\b/.test(trimmed)) {
        if (/^from\s+math\s+import\s+\*/.test(trimmed)) {
          out.push("const {sin,cos,tan,asin,acos,atan,atan2,sqrt,pow,exp,log,floor,ceil,pi,tau,e,hypot,radians,degrees} = math;");
        } else if (/^from\s+math\s+import\s+(.+)/.test(trimmed)) {
          const names = trimmed.replace(/^from\s+math\s+import\s+/, "");
          out.push("const {" + names + "} = math;");
        }
        continue;
      }
      if (/^import\s+random\b/.test(trimmed) || /^from\s+random\s+import\b/.test(trimmed)) {
        if (/^from\s+random\s+import\s+\*/.test(trimmed)) {
          out.push("const {uniform,randint,randrange,choice,shuffle,seed} = random;");
        } else if (/^from\s+random\s+import\s+(.+)/.test(trimmed)) {
          const names = trimmed.replace(/^from\s+random\s+import\s+/, "");
          out.push("const {" + names + "} = random;");
        }
        continue;
      }

      if (trimmed === "pass") continue;
      if (trimmed.startsWith("global ")) continue;

      // def func(args):
      const defMatch = trimmed.match(/^def\s+([A-Za-z_][A-Za-z0-9_]*)\s*\(([^)]*)\)\s*:/);
      if (defMatch) {
        const fnName = defMatch[1];
        const args = defMatch[2].split(",").map(function(a) {
          return a.trim();
        }).filter(Boolean).map(function(a) {
          if (a.includes("=")) {
            const parts = a.split("=");
            return parts[0].trim() + " = " + convertExpr(parts.slice(1).join("=").trim());
          }
          return a;
        }).join(", ");
        out.push(" ".repeat(indent) + "function " + fnName + "(" + args + ") {");
        if (fnName === "animate") {
          out.push(" ".repeat(indent + 2) + "__hasAnimate = true;");
        }
        indentStack.push(indent + 2);
        continue;
      }

      // if / elif / else
      if (/^if\s+(.+):$/.test(trimmed)) {
        const cond = convertExpr(trimmed.slice(2, -1).trim());
        out.push(" ".repeat(indent) + "if (" + cond + ") {");
        indentStack.push(indent + 2);
        continue;
      }
      if (/^elif\s+(.+):$/.test(trimmed)) {
        const cond = convertExpr(trimmed.slice(4, -1).trim());
        out.push(" ".repeat(indent) + "else if (" + cond + ") {");
        indentStack.push(indent + 2);
        continue;
      }
      if (/^else\s*:$/.test(trimmed)) {
        out.push(" ".repeat(indent) + "else {");
        indentStack.push(indent + 2);
        continue;
      }

      // while
      if (/^while\s+(.+):$/.test(trimmed)) {
        const cond = convertExpr(trimmed.slice(5, -1).trim());
        out.push(" ".repeat(indent) + "while (" + cond + ") {");
        indentStack.push(indent + 2);
        continue;
      }

      // for x in iter:
      const forMatch = trimmed.match(/^for\s+([A-Za-z0-9_,\s\(\)]+)\s+in\s+(.+):$/);
      if (forMatch) {
        let target = forMatch[1].trim();
        const iter = convertExpr(forMatch[2].trim());
        if (target.includes(",")) {
          target = "[" + target.replace(/[()]/g, "") + "]";
        }
        out.push(" ".repeat(indent) + "for (let " + target + " of " + iter + ") {");
        indentStack.push(indent + 2);
        continue;
      }

      // return
      if (trimmed === "return") {
        out.push(" ".repeat(indent) + "return;");
        continue;
      }
      if (trimmed.startsWith("return ")) {
        out.push(" ".repeat(indent) + "return " + convertExpr(trimmed.slice(7)) + ";");
        continue;
      }

      // Simple assignment: x = expr (not ==, !=, <=, >=)
      const assignMatch = trimmed.match(/^([A-Za-z_][A-Za-z0-9_]*)\s*=\s*([^=].*)$/);
      if (assignMatch && !trimmed.startsWith("if ") && !trimmed.startsWith("elif ")) {
        const varName = assignMatch[1];
        const rhs = convertExpr(assignMatch[2]);
        if (!declaredVars.has(varName) && indent === 0) {
          declaredVars.add(varName);
          out.push(" ".repeat(indent) + "let " + varName + " = " + rhs + ";");
        } else if (!declaredVars.has(varName)) {
          out.push(" ".repeat(indent) + "var " + varName + " = " + rhs + ";");
        } else {
          out.push(" ".repeat(indent) + varName + " = " + rhs + ";");
        }
        continue;
      }

      out.push(" ".repeat(indent) + convertExpr(trimmed) + ";");
    }

    while (indentStack.length > 1) {
      indentStack.pop();
      out.push("}");
    }
    return out.join("\n");
  }

  window.__codewallRunPython = function(pythonSource) {
    try {
      const jsBody = transpilePython(pythonSource);
      const wrapped = `
        const math = __py_math;
        const random = __py_random;
        let __hasAnimate = false;
        let width = window.innerWidth || 360;
        let height = window.innerHeight || 640;
        let battery = window.CODEWALL_BATTERY || 100;
        let charging = window.CODEWALL_CHARGING || false;
        let time_str = window.CODEWALL_TIME || "00:00:00";
        let date_str = window.CODEWALL_DATE || "";
        let touch_x = (window.CODEWALL_TOUCH && window.CODEWALL_TOUCH.x) || 0;
        let touch_y = (window.CODEWALL_TOUCH && window.CODEWALL_TOUCH.y) || 0;
        let touch_active = (window.CODEWALL_TOUCH && window.CODEWALL_TOUCH.active) || false;

        ${'$'}{jsBody}

        if (typeof animate === "function") {
          let start = performance.now();
          let lastFrame = 0;
          function tick(now) {
            if (window.__codewallPaused) {
              requestAnimationFrame(tick);
              return;
            }
            const fps = window.__codewallTargetFps || 60;
            const interval = 1000 / fps;
            if (now - lastFrame >= interval - 1) {
              lastFrame = now;
              width = window.innerWidth || 360;
              height = window.innerHeight || 640;
              battery = window.CODEWALL_BATTERY || 100;
              charging = window.CODEWALL_CHARGING || false;
              time_str = window.CODEWALL_TIME || "00:00:00";
              date_str = window.CODEWALL_DATE || "";
              touch_x = (window.CODEWALL_TOUCH && window.CODEWALL_TOUCH.x) || 0;
              touch_y = (window.CODEWALL_TOUCH && window.CODEWALL_TOUCH.y) || 0;
              touch_active = (window.CODEWALL_TOUCH && window.CODEWALL_TOUCH.active) || false;
              try {
                animate((now - start) / 1000.0);
              } catch (err) {
                if (window.CodeWallBridge) {
                  window.CodeWallBridge.onRuntimeError("Python animate() error: " + err.message, -1);
                }
                return;
              }
            }
            requestAnimationFrame(tick);
          }
          requestAnimationFrame(tick);
        }
      `;
      const runner = new Function(
        "__py_math", "__py_random", "range", "len", "enumerate", "zip",
        "sum", "min", "max", "abs", "round", "int", "float", "str", "bool", "list", "print",
        "clear", "circle", "rect", "line", "polygon", "text", "pixel", "hsv_to_rgb", "rgb",
        wrapped
      );
      runner(
        __py_math, __py_random, range, len, enumerate, zip,
        sum, min, max, abs, round, int, float, str, bool, list, print,
        clear, circle, rect, line, polygon, text, pixel, hsv_to_rgb, rgb
      );
    } catch (e) {
      if (window.CodeWallBridge) {
        window.CodeWallBridge.onRuntimeError("Python Error: " + e.message, -1);
      }
    }
  };
})();
""".trimIndent()
}
