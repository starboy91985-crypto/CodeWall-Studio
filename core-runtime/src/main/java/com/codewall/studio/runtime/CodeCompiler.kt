package com.codewall.studio.runtime

import org.json.JSONObject

object CodeCompiler {

    fun compile(
        config: WallpaperRenderConfig,
        initialState: DeviceBridgeState
    ): String {
        val bridgeScript = buildBridgeScript(config, initialState)
        val resetCss = """
            html, body {
                margin: 0;
                padding: 0;
                width: 100vw;
                height: 100vh;
                overflow: hidden;
                background: #05070B;
                touch-action: ${if (config.touchEnabled) "none" else "auto"};
                user-select: none;
                -webkit-user-select: none;
            }
        """.trimIndent()

        return when (config.codeType) {
            CodeType.SINGLE_HTML -> compileSingleHtml(config.htmlCode, resetCss, bridgeScript)
            CodeType.SPLIT_WEB -> compileSplitWeb(config.htmlCode, config.cssCode, config.jsCode, resetCss, bridgeScript)
            CodeType.PURE_CSS -> compilePureCss(config.cssCode, resetCss, bridgeScript)
            CodeType.PYTHON -> compilePython(config.pythonCode, resetCss, bridgeScript)
            CodeType.GLSL_SHADER -> compileGlsl(config.glslCode, resetCss, bridgeScript)
        }
    }

    private fun buildBridgeScript(
        config: WallpaperRenderConfig,
        state: DeviceBridgeState
    ): String {
        return """
        <script>
        (function() {
            window.__codewallTargetFps = ${config.targetFps.coerceIn(15, 120)};
            window.__codewallPaused = false;
            window.CODEWALL_BATTERY = ${state.batteryPercent};
            window.CODEWALL_CHARGING = ${state.isCharging};
            window.CODEWALL_TIME = ${JSONObject.quote(state.timeFormatted)};
            window.CODEWALL_DATE = ${JSONObject.quote(state.dateFormatted)};
            window.CODEWALL_WEATHER = {
                condition: ${JSONObject.quote(state.weatherCondition)},
                tempC: ${state.tempC},
                isDay: ${state.isDay}
            };
            window.CODEWALL_WIDTH = window.innerWidth || 360;
            window.CODEWALL_HEIGHT = window.innerHeight || 640;
            window.CODEWALL_TOUCH = { x: 0.5, y: 0.5, px: 0, py: 0, active: false };

            window.__codewallUpdateDeviceState = function(battery, charging, timeStr, dateStr, weatherCond, tempC, isDay) {
                window.CODEWALL_BATTERY = battery;
                window.CODEWALL_CHARGING = charging;
                window.CODEWALL_TIME = timeStr;
                window.CODEWALL_DATE = dateStr;
                if (weatherCond !== undefined) {
                    window.CODEWALL_WEATHER = {
                        condition: weatherCond,
                        tempC: tempC,
                        isDay: isDay
                    };
                }
            };

            window.__codewallSetPaused = function(paused) {
                window.__codewallPaused = Boolean(paused);
            };

            window.__codewallSetFps = function(fps) {
                window.__codewallTargetFps = fps;
            };

            window.addEventListener("resize", function() {
                window.CODEWALL_WIDTH = window.innerWidth || 360;
                window.CODEWALL_HEIGHT = window.innerHeight || 640;
            });

            if (${config.touchEnabled}) {
                function updateTouch(e, active) {
                    const t = e.touches && e.touches[0] ? e.touches[0] : e;
                    const w = window.innerWidth || 1;
                    const h = window.innerHeight || 1;
                    const px = t.clientX || 0;
                    const py = t.clientY || 0;
                    window.CODEWALL_TOUCH = {
                        x: px / w,
                        y: py / h,
                        px: px,
                        py: py,
                        active: active
                    };
                }
                window.addEventListener("touchstart", function(e) { updateTouch(e, true); }, { passive: true });
                window.addEventListener("touchmove", function(e) { updateTouch(e, true); }, { passive: true });
                window.addEventListener("touchend", function(e) { updateTouch(e, false); }, { passive: true });
                window.addEventListener("pointerdown", function(e) { updateTouch(e, true); }, { passive: true });
                window.addEventListener("pointermove", function(e) { if (e.buttons > 0) updateTouch(e, true); }, { passive: true });
                window.addEventListener("pointerup", function(e) { updateTouch(e, false); }, { passive: true });

                window.__codewallOnTap = function(px, py) {
                    const w = window.innerWidth || 1;
                    const h = window.innerHeight || 1;
                    window.CODEWALL_TOUCH = { x: px / w, y: py / h, px: px, py: py, active: true };
                    const target = document.elementFromPoint(px, py) || document.body || window;
                    try {
                        target.dispatchEvent(new PointerEvent("pointerdown", { clientX: px, clientY: py, buttons: 1, bubbles: true }));
                        setTimeout(function() {
                            target.dispatchEvent(new PointerEvent("pointerup", { clientX: px, clientY: py, buttons: 0, bubbles: true }));
                            window.CODEWALL_TOUCH.active = false;
                        }, 110);
                    } catch (_) {}
                };
            }

            window.onerror = function(msg, url, lineNo) {
                if (window.CodeWallBridge && window.CodeWallBridge.onRuntimeError) {
                    window.CodeWallBridge.onRuntimeError(String(msg), Number(lineNo || -1));
                }
                return false;
            };
            window.addEventListener("unhandledrejection", function(event) {
                if (window.CodeWallBridge && window.CodeWallBridge.onRuntimeError) {
                    window.CodeWallBridge.onRuntimeError("Promise rejection: " + String(event.reason), -1);
                }
            });

            if (typeof HTMLCanvasElement !== "undefined") {
                const origGetContext = HTMLCanvasElement.prototype.getContext;
                HTMLCanvasElement.prototype.getContext = function(type, attrs) {
                    if (type === "webgl" || type === "experimental-webgl" || type === "webgl2") {
                        const merged = Object.assign({}, attrs || {}, { preserveDrawingBuffer: true });
                        return origGetContext.call(this, type, merged);
                    }
                    return origGetContext.call(this, type, attrs);
                };
            }
        })();
        </script>
        """.trimIndent()
    }

    private fun compileSingleHtml(html: String, resetCss: String, bridgeScript: String): String {
        val trimmed = html.trim()
        val headInject = "<style>$resetCss</style>\n$bridgeScript"
        return when {
            trimmed.contains("<head>", ignoreCase = true) -> {
                trimmed.replaceFirst(Regex("<head>", RegexOption.IGNORE_CASE), "<head>\n$headInject")
            }
            trimmed.contains("<html>", ignoreCase = true) -> {
                trimmed.replaceFirst(Regex("<html>", RegexOption.IGNORE_CASE), "<html><head>$headInject</head>")
            }
            else -> {
                """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="utf-8" />
                    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                    $headInject
                </head>
                <body>
                    $trimmed
                </body>
                </html>
                """.trimIndent()
            }
        }
    }

    private fun compileSplitWeb(
        html: String,
        css: String,
        js: String,
        resetCss: String,
        bridgeScript: String
    ): String {
        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <style>
                $resetCss
                $css
            </style>
            $bridgeScript
        </head>
        <body>
            $html
            <script>
            try {
                $js
            } catch (err) {
                if (window.CodeWallBridge) {
                    window.CodeWallBridge.onRuntimeError("JS Error: " + err.message, -1);
                }
            }
            </script>
        </body>
        </html>
        """.trimIndent()
    }

    private fun compilePureCss(css: String, resetCss: String, bridgeScript: String): String {
        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <style>
                $resetCss
                .stage, .canvas {
                    position: fixed;
                    inset: 0;
                    width: 100vw;
                    height: 100vh;
                    overflow: hidden;
                }
                $css
            </style>
            $bridgeScript
        </head>
        <body>
            <div class="stage">
                <div class="canvas"></div>
            </div>
        </body>
        </html>
        """.trimIndent()
    }

    private fun compilePython(pythonCode: String, resetCss: String, bridgeScript: String): String {
        val quotedPython = JSONObject.quote(pythonCode)
        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <style>
                $resetCss
                #codewall-py-canvas {
                    display: block;
                    width: 100vw;
                    height: 100vh;
                }
            </style>
            $bridgeScript
        </head>
        <body>
            <canvas id="codewall-py-canvas"></canvas>
            <script>
                ${PythonRuntimeScript.ENGINE_JS}
                window.__codewallRunPython($quotedPython);
            </script>
        </body>
        </html>
        """.trimIndent()
    }

    private fun compileGlsl(glslCode: String, resetCss: String, bridgeScript: String): String {
        val quotedShader = JSONObject.quote(glslCode)
        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <style>
                $resetCss
                #codewall-gl-canvas {
                    display: block;
                    width: 100vw;
                    height: 100vh;
                }
            </style>
            $bridgeScript
        </head>
        <body>
            <canvas id="codewall-gl-canvas"></canvas>
            <script>
            (function() {
                const canvas = document.getElementById("codewall-gl-canvas");
                const gl = canvas.getContext("webgl", { preserveDrawingBuffer: true }) || canvas.getContext("experimental-webgl");
                if (!gl) {
                    if (window.CodeWallBridge) window.CodeWallBridge.onRuntimeError("WebGL not supported on this device", -1);
                    return;
                }
                function resize() {
                    const dpr = Math.min(window.devicePixelRatio || 1, 2);
                    canvas.width = Math.floor((window.innerWidth || 360) * dpr);
                    canvas.height = Math.floor((window.innerHeight || 640) * dpr);
                    gl.viewport(0, 0, canvas.width, canvas.height);
                }
                resize();
                window.addEventListener("resize", resize);

                const vsSource = "attribute vec2 a_pos; void main() { gl_Position = vec4(a_pos, 0.0, 1.0); }";
                const fsSource = $quotedShader;

                function compileShader(type, src) {
                    const s = gl.createShader(type);
                    gl.shaderSource(s, src);
                    gl.compileShader(s);
                    if (!gl.getShaderParameter(s, gl.COMPILE_STATUS)) {
                        const info = gl.getShaderInfoLog(s);
                        if (window.CodeWallBridge) window.CodeWallBridge.onRuntimeError("GLSL Error: " + info, -1);
                        return null;
                    }
                    return s;
                }

                const vs = compileShader(gl.VERTEX_SHADER, vsSource);
                const fs = compileShader(gl.FRAGMENT_SHADER, fsSource);
                if (!vs || !fs) return;

                const prog = gl.createProgram();
                gl.attachShader(prog, vs);
                gl.attachShader(prog, fs);
                gl.linkProgram(prog);
                if (!gl.getProgramParameter(prog, gl.LINK_STATUS)) {
                    if (window.CodeWallBridge) window.CodeWallBridge.onRuntimeError("GLSL Link Error: " + gl.getProgramInfoLog(prog), -1);
                    return;
                }
                gl.useProgram(prog);

                const buf = gl.createBuffer();
                gl.bindBuffer(gl.ARRAY_BUFFER, buf);
                gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1,-1, 1,-1, -1,1, -1,1, 1,-1, 1,1]), gl.STATIC_DRAW);
                const posLoc = gl.getAttribLocation(prog, "a_pos");
                gl.enableVertexAttribArray(posLoc);
                gl.vertexAttribPointer(posLoc, 2, gl.FLOAT, false, 0, 0);

                const uTime = gl.getUniformLocation(prog, "u_time");
                const uRes = gl.getUniformLocation(prog, "u_resolution");
                const uTouch = gl.getUniformLocation(prog, "u_touch");
                const uBattery = gl.getUniformLocation(prog, "u_battery");

                const start = performance.now();
                let lastFrame = 0;
                function render(now) {
                    if (window.__codewallPaused) {
                        requestAnimationFrame(render);
                        return;
                    }
                    const fps = window.__codewallTargetFps || 60;
                    const interval = 1000 / fps;
                    if (now - lastFrame >= interval - 1) {
                        lastFrame = now;
                        if (uTime) gl.uniform1f(uTime, (now - start) / 1000.0);
                        if (uRes) gl.uniform2f(uRes, canvas.width, canvas.height);
                        if (uTouch) gl.uniform2f(uTouch, window.CODEWALL_TOUCH.x, 1.0 - window.CODEWALL_TOUCH.y);
                        if (uBattery) gl.uniform1f(uBattery, (window.CODEWALL_BATTERY || 100) / 100.0);
                        gl.drawArrays(gl.TRIANGLES, 0, 6);
                    }
                    requestAnimationFrame(render);
                }
                requestAnimationFrame(render);
            })();
            </script>
        </body>
        </html>
        """.trimIndent()
    }
}
