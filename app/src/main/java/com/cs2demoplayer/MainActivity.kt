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
        web.settings.allowFileAccess = true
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
        fileCallback?.onReceiveValue(null)
        web.destroy()
        super.onDestroy()
    }

    private val PAGE = """
<!doctype html>
<html lang="zh-CN"><head>
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<meta charset="utf-8">
<style>
:root{color-scheme:dark}*{box-sizing:border-box}
body{margin:0;background:#080d13;color:#edf4f8;font:14px system-ui,Arial,sans-serif;padding-bottom:24px}
header{height:58px;padding:0 18px;background:#101923;border-bottom:1px solid #263746;display:flex;align-items:center;justify-content:space-between;position:sticky;top:0;z-index:5}
.logo{font-weight:900;letter-spacing:1px;color:#9de5c2;font-size:15px}.tag{font-size:10px;color:#8295a6}
main{padding:14px;max-width:560px;margin:auto;display:flex;flex-direction:column;gap:13px}
.panel{background:#111b25;border:1px solid #263746;border-radius:15px;padding:14px}
.screen{position:relative;aspect-ratio:9/12;min-height:280px;max-height:48vh;background:radial-gradient(ellipse at 50% 45%,#304b48 0,#172a2d 48%,#0b151d 100%);border:1px solid #29404c;border-radius:14px;overflow:hidden}
.grid{position:absolute;inset:0;background-image:linear-gradient(#ffffff0b 1px,transparent 1px),linear-gradient(90deg,#ffffff0b 1px,transparent 1px);background-size:28px 28px;transform:perspective(500px) rotateX(48deg) scale(1.5)}
.map{position:absolute;inset:17%;border:3px solid #8aa49a55;border-radius:18px;transform:rotate(-12deg)}
.zone{position:absolute;border:2px solid #a6d9bd88;background:#a6d9bd16;border-radius:12px}
.z1{left:12%;top:20%;width:26%;height:25%}.z2{right:12%;top:15%;width:30%;height:34%}.z3{left:35%;bottom:12%;width:36%;height:24%}
.player{position:absolute;width:12px;height:12px;border-radius:50%;background:#7ce4b1;box-shadow:0 0 16px #7ce4b1;left:48%;top:47%}
.player:after{content:'';position:absolute;left:4px;top:-10px;border-left:3px solid transparent;border-right:3px solid transparent;border-bottom:10px solid #7ce4b1}
.overlay{position:absolute;left:13px;top:13px;color:#b8c8d2;font-size:11px;letter-spacing:.4px}
h3{font-size:13px;color:#b6c9d4;margin:0 0 10px}
.btn{width:100%;padding:13px 12px;margin:4px 0;border:1px solid #355064;border-radius:10px;background:#1b2b38;color:#edf4f8;font-weight:750;font-size:14px}
.primary{background:#1c7654;border-color:#2eaa78}.muted{font-size:11px;color:#91a3b0;line-height:1.55}
.row{display:flex;gap:8px}.row .btn{flex:1}
.fileName{color:#c7d6df;overflow-wrap:anywhere;margin:9px 0}
video{display:none;width:100%;max-height:48vh;background:#000;border-radius:12px}
#videoPanel{display:none}
.controls{display:flex;align-items:center;gap:8px;margin-top:10px}
input[type=range]{flex:1;min-width:0;accent-color:#7ce4b1}.time{font-variant-numeric:tabular-nums;color:#a8bac7;font-size:11px;white-space:nowrap}
.pill{display:inline-block;border:1px solid #355064;border-radius:20px;padding:5px 9px;color:#9de5c2;font-size:10px;margin-bottom:10px}
.notice{border-left:3px solid #d4a85a;padding:9px 11px;background:#211d15;border-radius:5px;color:#d9c69e;font-size:11px;line-height:1.6}
</style></head><body>
<header><div class="logo">CS2 / DEMO PLAYER</div><div class="tag">VERTICAL MOBILE</div></header>
<main>
<section class="panel">
<div class="pill">手机竖屏 · 播放工作台</div>
<div class="screen" id="scene"><div class="grid"></div><div class="map"><div class="zone z1"></div><div class="zone z2"></div><div class="zone z3"></div><div class="player"></div></div><div class="overlay" id="status">等待导入文件</div></div>
<div id="videoPanel" style="margin-top:10px"><video id="video" controls playsinline></video><div class="controls"><span class="time" id="videoTime">00:00</span><input id="videoSeek" type="range" min="0" max="1000" value="0"><span class="time" id="videoDuration">00:00</span></div></div>
</section>
<section class="panel">
<h3>导入比赛文件</h3>
<button class="btn primary" onclick="document.getElementById('file').click()">＋ 选择 CS2 Demo / MP4</button>
<input id="file" type="file" accept=".dem,.mp4,video/mp4" hidden onchange="pick(this)">
<div id="filename" class="fileName muted">尚未选择文件</div>
<div id="demoInfo" class="muted" style="margin-top:8px;line-height:1.8;overflow-wrap:anywhere"></div>
<div class="row"><button class="btn" onclick="document.getElementById('file').click()">重新选择</button><button class="btn" onclick="clearFile()">清除文件</button></div>
</section>
<section class="panel">
<h3>视频播放</h3>
<p class="muted">导入 MP4 后可直接在应用内播放、暂停和拖动进度。选择 .dem 时会识别文件并显示信息；当前版本还不能把 Demo 数据渲染成真实比赛视频。</p>
<div class="notice">注意：.dem 不是压缩包。转换成 MP4 需要解析比赛数据并重建游戏画面，不能通过改扩展名或简单解压完成。</div>
</section>
<section class="panel">
<h3>视角面板（界面预览）</h3>
<div class="row"><button class="btn" onclick="cam('第一人称')">第一人称</button><button class="btn" onclick="cam('自由视角')">自由视角</button><button class="btn" onclick="cam('战术俯视')">战术俯视</button></div>
<p class="muted">视角按钮目前只切换界面状态，尚未连接真实 Demo 摄像机数据。</p>
</section>
</main>
<script>
let currentUrl=null;
const video=document.getElementById('video');
function fmt(s){if(!isFinite(s))s=0;let m=Math.floor(s/60),v=Math.floor(s%60);return String(m).padStart(2,'0')+':'+String(v).padStart(2,'0')}
function readVarint(b,s){let v=0n,shift=0n;for(let i=0;i<10&&s.i<b.length;i++){const x=b[s.i++];v|=BigInt(x&127)<<shift;if(!(x&128))return Number(v);shift+=7n}throw Error('Varint 无效或数据不完整')}
function snappyUncompress(src){
 let p=0,expected=0,shift=0;
 while(p<src.length){const x=src[p++];expected+=(x&127)*Math.pow(2,shift);if(!(x&128))break;shift+=7;if(shift>28)throw Error('Snappy 长度字段无效')}
 const out=new Uint8Array(expected);let o=0;
 while(p<src.length&&o<expected){
  const tag=src[p++],type=tag&3;
  if(type===0){
   let len=tag>>>2;
   if(len<60)len++;
   else{const count=len-59;if(count<1||count>4||p+count>src.length)throw Error('Snappy literal 长度无效');len=0;for(let j=0;j<count;j++)len+=src[p++]*(256**j);len++}
   if(p+len>src.length||o+len>expected)throw Error('Snappy literal 超出范围');
   out.set(src.subarray(p,p+len),o);p+=len;o+=len;
  }else{
   let len,offset;
   if(type===1){len=4+((tag>>>2)&7);if(p>=src.length)throw Error('Snappy copy 数据不完整');offset=((tag&224)<<3)|src[p++]}
   else if(type===2){len=1+(tag>>>2);if(p+2>src.length)throw Error('Snappy copy 数据不完整');offset=src[p]|(src[p+1]<<8);p+=2}
   else{len=1+(tag>>>2);if(p+4>src.length)throw Error('Snappy copy 数据不完整');offset=(src[p]|(src[p+1]<<8)|(src[p+2]<<16)|(src[p+3]<<24))>>>0;p+=4}
   if(offset<1||offset>o||o+len>expected)throw Error('Snappy copy offset 无效');
   for(let j=0;j<len;j++)out[o+j]=out[o-offset+j];
   o+=len;
  }
 }
 if(o!==expected)throw Error('Snappy 解压长度不匹配');
 return out;
}
function parseProtoHeader(b){
 let i=0, out={};
 while(i<b.length){
  const key=readVarint(b,{get i(){return i},set i(v){i=v}});
  const field=Math.floor(key/8),wire=key%8;
  if(!field)throw Error('Protobuf 字段编号无效');
  if(wire===0){const v=readVarint(b,{get i(){return i},set i(v){i=v}});out[field]=v}
  else if(wire===2){const n=readVarint(b,{get i(){return i},set i(v){i=v}});if(n<0||i+n>b.length)throw Error('Header 字段长度超出范围');out[field]=new TextDecoder().decode(b.slice(i,i+n));i+=n}
  else if(wire===1)i+=8;
  else if(wire===5)i+=4;
  else throw Error('暂不支持的 Protobuf wire type: '+wire);
  if(i>b.length)throw Error('Header 数据不完整');
 }
 return out;
}
async function inspectDemo(f){
 const b=new Uint8Array(await f.slice(0,262144).arrayBuffer());
 const magic=new TextDecoder().decode(b.slice(0,8));
 if(magic.startsWith('HL2DEMO'))return {error:'这是旧版 CS:GO / Source 1 Demo（HL2DEMO），不是 CS2 Source 2 格式。'};
 if(magic!=='PBDEMS2\0')return {error:'文件头不匹配：不是可识别的 CS2 PBDEMS2 Demo。'};
 if(b.length<16)return {error:'文件太短，缺少 Source 2 固定文件头。'};
 const view=new DataView(b.buffer,b.byteOffset,b.byteLength);
 const fileInfo=view.getUint32(8,true),spawn=view.getUint32(12,true);
 let i=16,header=null,frameCount=0;
 while(i<b.length&&frameCount++<2000){
  const state={i};let cmd,tick,size;
  try{cmd=readVarint(b,state);tick=readVarint(b,state);size=readVarint(b,state);i=state.i}catch(e){return {error:'读取 Demo 命令头失败：'+e.message}}
  if(size<0||i+size>b.length)return {error:'Demo 命令数据不完整或超出文件范围。'};
  const id=cmd&~64,compressed=(cmd&64)!==0;let payload=b.slice(i,i+size);i+=size;
  if(id===1){
   if(compressed){try{payload=snappyUncompress(payload)}catch(e){return {error:'Demo 文件头 Snappy 解压失败：'+e.message}}}
   try{header=parseProtoHeader(payload)}catch(e){return {error:'读取 CS2 Demo 元数据失败：'+e.message}}
   break;
  }
  if(id===0)break;
 }
 if(!header)return {error:'在文件前 256 KB 中没有找到 Demo 文件头。'};
 const text=(v)=>typeof v==='string'&&v.length?v:'未知';
 return {info:[
  '格式：Counter-Strike 2 / Source 2',
  '地图：'+text(header[5]),
  '服务器：'+text(header[3]),
  '录制客户端：'+text(header[4]),
  '游戏目录：'+text(header[6]),
  'Demo 版本：'+text(header[11]),
  'Build：'+(header[13]??'未知'),
  '网络协议：'+(header[2]??'未知'),
  '文件大小：'+(f.size/1048576).toFixed(2)+' MB',
  '索引：FileInfo '+(fileInfo||'未写入')+' · SpawnGroups '+(spawn||'未写入')
 ].join('\n')};
}
async function pick(el){
 const f=el.files&&el.files[0];if(!f)return;
 document.getElementById('filename').textContent=f.name+' · '+(f.size/1048576).toFixed(2)+' MB';
 const isMp4=f.type==='video/mp4'||f.name.toLowerCase().endsWith('.mp4');
 if(currentUrl){URL.revokeObjectURL(currentUrl);currentUrl=null}
 const info=document.getElementById('demoInfo');info.textContent='';
 if(isMp4){
   currentUrl=URL.createObjectURL(f);video.src=currentUrl;video.style.display='block';
   document.getElementById('videoPanel').style.display='block';document.getElementById('scene').style.display='none';
   document.getElementById('status').textContent='MP4 VIDEO READY';
 }else{
   video.pause();video.removeAttribute('src');video.load();video.style.display='none';
   document.getElementById('videoPanel').style.display='none';document.getElementById('scene').style.display='block';
   document.getElementById('status').textContent='正在读取 CS2 Demo 文件头…';
   const result=await inspectDemo(f);
   if(result.error){info.textContent=result.error;document.getElementById('status').textContent='DEMO READ FAILED'}
   else{info.style.whiteSpace='pre-line';info.textContent=result.info;document.getElementById('status').textContent='CS2 DEMO HEADER READ · GAMEPLAY NOT DECODED'}
 }
}
function clearFile(){
 document.getElementById('file').value='';document.getElementById('filename').textContent='尚未选择文件';document.getElementById('demoInfo').textContent='';
 if(currentUrl){URL.revokeObjectURL(currentUrl);currentUrl=null}
 video.pause();video.removeAttribute('src');video.load();
 document.getElementById('videoPanel').style.display='none';document.getElementById('scene').style.display='block';
 document.getElementById('status').textContent='等待导入文件';
}
function cam(v){document.getElementById('status').textContent='视角预览 · '+v}
video.addEventListener('loadedmetadata',()=>document.getElementById('videoDuration').textContent=fmt(video.duration));
video.addEventListener('timeupdate',()=>{
 document.getElementById('videoTime').textContent=fmt(video.currentTime);
 if(video.duration)document.getElementById('videoSeek').value=video.currentTime/video.duration*1000;
});
document.getElementById('videoSeek').addEventListener('input',e=>{if(video.duration)video.currentTime=e.target.value/1000*video.duration});
</script></body></html>
""".trimIndent()
}
