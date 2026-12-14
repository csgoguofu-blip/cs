package com.cs2demoplayer

import android.app.Activity
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.ValueCallback
import android.net.Uri
import android.content.Intent
import android.view.ViewGroup

class MainActivity : Activity() {
    private lateinit var web: WebView
    private var fileCallback: ValueCallback<Array<Uri>>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                view: WebView?,
                callback: ValueCallback<Array<Uri>>?,
                params: FileChooserParams?
            ): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = callback
                val intent = params?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "*/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }
                return try {
                    startActivityForResult(intent, 42)
                    true
                } catch (_: Exception) {
                    fileCallback = null
                    false
                }
            }
        }
        setContentView(web)
        web.loadDataWithBaseURL(null, PAGE, "text/html", "UTF-8", null)
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 42) {
            val result = if (resultCode == Activity.RESULT_OK && data?.data != null)
                arrayOf(data.data!!) else null
            fileCallback?.onReceiveValue(result)
            fileCallback = null
        }
    }

    override fun onDestroy() {
        web.destroy()
        super.onDestroy()
    }

    private val PAGE = """
<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<style>
*{box-sizing:border-box}body{margin:0;background:#080d13;color:#eaf2f8;font:15px Arial,sans-serif}
header{height:54px;padding:16px 20px;background:#111b25;border-bottom:1px solid #263746;display:flex;justify-content:space-between}
.logo{font-weight:800;letter-spacing:1px;color:#9de5c2}.tag{color:#8295a6;font-size:12px}
main{padding:14px;display:grid;grid-template-columns:1fr 230px;gap:14px;height:calc(100vh - 54px)}
.scene{position:relative;border:1px solid #29404c;border-radius:14px;overflow:hidden;background:radial-gradient(ellipse at 50% 45%,#304b48 0,#172a2d 45%,#0b151d 100%)}
.grid{position:absolute;inset:0;background-image:linear-gradient(#ffffff0b 1px,transparent 1px),linear-gradient(90deg,#ffffff0b 1px,transparent 1px);background-size:36px 36px;transform:perspective(500px) rotateX(52deg) scale(1.5);transform-origin:center}
.map{position:absolute;inset:15%;border:3px solid #8aa49a55;border-radius:18px;transform:rotate(-12deg);box-shadow:0 0 50px #0008}
.zone{position:absolute;border:2px solid #a6d9bd88;background:#a6d9bd16;border-radius:12px}
.z1{left:12%;top:20%;width:26%;height:25%}.z2{right:12%;top:15%;width:30%;height:34%}.z3{left:35%;bottom:12%;width:36%;height:24%}
.player{position:absolute;width:12px;height:12px;border-radius:50%;background:#7ce4b1;box-shadow:0 0 16px #7ce4b1;left:48%;top:47%}
.player:after{content:'';position:absolute;left:4px;top:-10px;border-left:3px solid transparent;border-right:3px solid transparent;border-bottom:10px solid #7ce4b1}
.overlay{position:absolute;left:16px;top:14px;color:#b8c8d2;font-size:12px}.side{background:#111b25;border:1px solid #263746;border-radius:14px;padding:14px}
h3{margin:4px 0 12px;font-size:14px;color:#b6c9d4}.btn{width:100%;padding:12px;margin:5px 0;border:1px solid #355064;border-radius:9px;background:#1b2b38;color:#eaf2f8;font-weight:700}
.primary{background:#1c7654;border-color:#2eaa78}.muted{font-size:11px;color:#8295a6;line-height:1.5}
.controls{grid-column:1/3;display:flex;align-items:center;gap:10px;background:#111b25;border:1px solid #263746;border-radius:12px;padding:10px 14px}
input[type=range]{flex:1;accent-color:#7ce4b1}.time{font-variant-numeric:tabular-nums;color:#a8bac7;font-size:12px}
</style></head><body>
<header><div class="logo">CS2 / DEMO PLAYER</div><div class="tag">MOBILE TACTICAL VIEWER · PROTOTYPE</div></header>
<main><section class="scene"><div class="grid"></div><div class="map"><div class="zone z1"></div><div class="zone z2"></div><div class="zone z3"></div><div class="player"></div></div><div class="overlay" id="status">NO DEMO LOADED · TACTICAL PREVIEW</div></section>
<aside class="side"><h3>DEMO SESSION</h3><button class="btn primary" onclick="document.getElementById('file').click()">选择 .dem 文件</button><input id="file" type="file" accept=".dem" hidden onchange="pick(this)">
<p id="filename" class="muted">尚未选择 Demo 文件</p><h3>CAMERA</h3><button class="btn" onclick="cam('第一人称视角')">第一人称</button><button class="btn" onclick="cam('自由视角')">自由视角</button><button class="btn" onclick="cam('战术俯视')">战术俯视</button><p class="muted">当前版本为界面原型。尚未实现 CS2 .dem 文件解析、真实地图模型和游戏画面解码。</p></aside>
<div class="controls"><button class="btn primary" style="width:auto" onclick="toggle()" id="play">▶ 播放</button><span class="time" id="clock">00:00</span><input type="range" min="0" max="1000" value="0" id="seek" oninput="document.getElementById('clock').textContent=fmt(this.value/1000*120)"><span class="time">02:00</span></div></main>
<script>
let playing=false;function toggle(){playing=!playing;document.getElementById('play').textContent=playing?'❚❚ 暂停':'▶ 播放';document.getElementById('status').textContent=playing?'PREVIEW PLAYING · SIMULATED':'PREVIEW PAUSED'}
function cam(v){document.getElementById('status').textContent='CAMERA · '+v}
function pick(el){if(el.files.length){document.getElementById('filename').textContent=el.files[0].name;document.getElementById('status').textContent='FILE SELECTED · PARSER NOT IMPLEMENTED'}}
function fmt(s){let m=Math.floor(s/60),v=Math.floor(s%60);return String(m).padStart(2,'0')+':'+String(v).padStart(2,'0')}
</script></body></html>
""".trimIndent()
}
