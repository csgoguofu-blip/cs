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
                // Always open Android's system document picker without inheriting
                // the WebView's video-only MIME filters. CS2 .dem files are often
                // reported as application/octet-stream or have no MIME type.
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    putExtra(Intent.EXTRA_TITLE, "选择 CS2 Demo 或 MP4 文件")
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
#radar{display:none;width:100%;height:260px;background:#0a141b;border:1px solid #2c4350;border-radius:12px}#parseProgress{height:6px;background:#243744;border-radius:8px;overflow:hidden;margin:8px 0}#parseBar{height:100%;width:0;background:#7ce4b1}#players,#events{font-size:12px;line-height:1.7;color:#c6d5df;max-height:180px;overflow:auto}.stat{display:flex;justify-content:space-between;color:#9de5c2;font-size:11px;margin:6px 0}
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
<div class="screen" id="scene"><canvas id="radar" width="720" height="520"></canvas><div class="grid"></div><div class="map"><div class="zone z1"></div><div class="zone z2"></div><div class="zone z3"></div><div class="player"></div></div><div class="overlay" id="status">等待导入文件</div></div>
<div id="videoPanel" style="margin-top:10px"><video id="video" controls playsinline></video><div class="controls"><span class="time" id="videoTime">00:00</span><input id="videoSeek" type="range" min="0" max="1000" value="0"><span class="time" id="videoDuration">00:00</span></div></div>
</section>
<section class="panel">
<h3>导入比赛文件</h3>
<button class="btn primary" onclick="document.getElementById('file').click()">＋ 选择 CS2 Demo / MP4</button>
<input id="file" type="file" hidden onchange="pick(this)">
<div id="filename" class="fileName muted">尚未选择文件</div>
<div id="demoInfo" class="muted" style="margin-top:8px;line-height:1.8;overflow-wrap:anywhere"></div>
<div class="row"><button class="btn" onclick="document.getElementById('file').click()">重新选择</button><button class="btn" onclick="clearFile()">清除文件</button></div>
</section>
<section class="panel" id="threePanel" style="display:none">
<h3>3D 选手回放 · 实时位置驱动</h3>
<div class="row" style="align-items:center"><select id="playerSelect" class="btn" style="flex:1"><option value="">全部选手</option></select><span class="pill" id="threeStatus">等待数据</span></div>
<div id="threeViewport" style="height:300px;background:#071018;border:1px solid #29404c;border-radius:12px;overflow:hidden;position:relative"></div>
<p class="muted">3D 人物位置来自 Demo 解析出的世界坐标；当前为简易人物代理模型，不是 CS2 原版人物皮肤。</p>
</section>
<section class="panel" id="replayPanel" style="display:none">
<h3>完整 Demo 解析 / 战术回放</h3>
<div class="stat"><span id="parseStatus">等待解析</span><span id="tickLabel">Tick 0</span></div>
<div id="parseProgress"><div id="parseBar"></div></div>
<div class="controls"><button class="btn" style="width:auto" onclick="replayStep(-1)">−</button><button class="btn" style="width:auto" onclick="toggleReplay()" id="playReplay">▶ 播放</button><button class="btn" style="width:auto" onclick="replayStep(1)">＋</button><span class="time" id="replayClock">00:00</span></div>
<input id="replaySeek" type="range" min="0" max="1000" value="0" style="width:100%">
<div class="stat"><span>玩家状态</span><span id="playerCount">0 人</span></div><div id="players"></div>
<div class="stat"><span>比赛事件</span><span id="eventCount">0</span></div><div id="events"></div>
<p class="muted">此版本会解析 Demo 的玩家、位置、队伍、击杀和回合事件，并生成战术俯视回放。它不是 CS2 原版 3D 场景渲染。</p>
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
   else{info.style.whiteSpace='pre-line';info.textContent=result.info;document.getElementById('status').textContent='CS2 DEMO HEADER READ · STARTING FULL PARSER';if(window.startFullDemo)await window.startFullDemo(f)}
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
</script>
<script type="module">
import { DemoReader, EntityMode } from 'https://esm.sh/cs2parser@3.1.1/browser';
import * as THREE from 'https://esm.sh/three@0.170.0';
let demoParser=null, frames=[], gameEvents=[], replayIndex=0, replayTimer=null, totalTicks=0;
let threeRenderer=null, threeScene=null, threeCamera=null, threeActors=new Map(), threeReady=false, worldBounds=null;
function initThree(){
 const host=$('threeViewport'); if(threeReady||!host)return;
 try{
  threeScene=new THREE.Scene();threeScene.background=new THREE.Color(0x08131c);
  threeCamera=new THREE.PerspectiveCamera(48,host.clientWidth/300,.1,2000);
  threeCamera.position.set(0,85,95);threeCamera.lookAt(0,0,0);
  threeRenderer=new THREE.WebGLRenderer({antialias:true,alpha:false});
  threeRenderer.setPixelRatio(Math.min(window.devicePixelRatio||1,2));
  threeRenderer.setSize(host.clientWidth,300);host.appendChild(threeRenderer.domElement);
  threeScene.add(new THREE.HemisphereLight(0xcceeff,0x26313a,2));
  const light=new THREE.DirectionalLight(0xffffff,2);light.position.set(30,70,40);threeScene.add(light);
  const floor=new THREE.Mesh(new THREE.PlaneGeometry(180,180),new THREE.MeshStandardMaterial({color:0x263b3d,roughness:1}));
  floor.rotation.x=-Math.PI/2;floor.position.y=-.15;threeScene.add(floor);
  const grid=new THREE.GridHelper(180,36,0x54706b,0x31464a);grid.position.y=-.1;threeScene.add(grid);
  for(const [x,z,w,d,h] of [[-24,10,18,8,5],[22,-12,15,10,4],[0,34,12,9,5],[-45,-28,10,15,4],[48,30,12,12,5]]){
   const m=new THREE.Mesh(new THREE.BoxGeometry(w,h,d),new THREE.MeshStandardMaterial({color:0x68777c,roughness:.9}));
   m.position.set(x,h/2,z);threeScene.add(m);
  }
  threeReady=true;
  window.addEventListener('resize',()=>{if(!threeReady)return;threeCamera.aspect=host.clientWidth/300;threeCamera.updateProjectionMatrix();threeRenderer.setSize(host.clientWidth,300)});
  animateThree();
 }catch(e){$('threeStatus').textContent='3D 初始化失败';console.error(e)}
}
function animateThree(){if(!threeReady)return;requestAnimationFrame(animateThree);threeRenderer.render(threeScene,threeCamera)}
function actorFor(name,team){
 if(threeActors.has(name))return threeActors.get(name);
 const g=new THREE.Group();
 const color=team===3?0xe7b75b:team===2?0x54aee8:0xb6c3ca;
 const mat=new THREE.MeshStandardMaterial({color,roughness:.72});
 const torso=new THREE.Mesh(new THREE.BoxGeometry(1.05,1.45,.62),mat);torso.position.y=1.55;g.add(torso);
 const head=new THREE.Mesh(new THREE.SphereGeometry(.34,12,10),new THREE.MeshStandardMaterial({color:0xc9a27f}));head.position.y=2.55;g.add(head);
 const limbMat=new THREE.MeshStandardMaterial({color:0x293641});
 for(const side of [-1,1]){
  const leg=new THREE.Mesh(new THREE.BoxGeometry(.32,1.05,.36),limbMat);leg.position.set(side*.28,.55,0);g.add(leg);
  const arm=new THREE.Mesh(new THREE.BoxGeometry(.28,1.0,.3),mat);arm.position.set(side*.68,1.55,0);arm.rotation.z=side*.12;g.add(arm);
 }
 const gun=new THREE.Mesh(new THREE.BoxGeometry(.95,.12,.12),new THREE.MeshStandardMaterial({color:0x20262b}));gun.position.set(.55,1.55,-.42);g.add(gun);
 threeScene.add(g);threeActors.set(name,g);return g;
}
function renderThree(frame){
 if(!frame||!frame.players?.length)return;
 initThree();if(!threeReady)return;
 const all=frames.flatMap(f=>f.players);
 const minX=Math.min(...all.map(p=>p.x)),maxX=Math.max(...all.map(p=>p.x));
 const minY=Math.min(...all.map(p=>p.y)),maxY=Math.max(...all.map(p=>p.y));
 const span=Math.max(maxX-minX,maxY-minY,100),scale=110/span;
 worldBounds={minX,minY,scale};
 const selected=$('playerSelect').value;
 const visible=new Set();
 for(const p of frame.players){
  const g=actorFor(p.name,p.team);visible.add(p.name);
  g.visible=(!selected||selected===p.name);
  g.position.set((p.x-(minX+maxX)/2)*scale,0,-(p.y-(minY+maxY)/2)*scale);
  g.rotation.y=-(p.yaw||0)*Math.PI/180;
  g.traverse(o=>{if(o.isMesh)o.material.transparent=!p.alive,o.material.opacity=p.alive?1:.35});
 }
 $('threeStatus').textContent='Tick '+frame.tick+' · '+frame.players.length+' 名选手';
}
function populatePlayerSelect(){
 const sel=$('playerSelect'),names=[...new Set(frames.flatMap(f=>f.players.map(p=>p.name)))].sort();
 const old=sel.value;sel.innerHTML='<option value="">全部选手</option>'+names.map(n=>'<option value="'+safe(n)+'">'+safe(n)+'</option>').join('');
 if(names.includes(old))sel.value=old;
}
$('playerSelect').addEventListener('change',()=>{if(frames.length)renderThree(frames[Math.max(0,Math.min(replayIndex,frames.length-1))])});

const $=id=>document.getElementById(id);
const safe=(v)=>String(v??'').replace(/[&<>"']/g,ch=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[ch]));
function snapshot(tick){
 const ps=[];
 for(const p of (demoParser?.playerControllers||[])){
  const pos=p.position;
  if(!p.name||!pos||!Number.isFinite(pos.x)||!Number.isFinite(pos.y))continue;
  ps.push({name:p.name,team:p.teamNumber||0,x:pos.x,y:pos.y,z:pos.z||0,alive:!!p.isAlive,hp:p.health||0,yaw:p.eyeAngles?.yaw||0,k:p.kills||0,d:p.deaths||0});
 }
 return {tick, time:demoParser?.currentTime||0, players:ps};
}
function addEvent(name,e){
 const row={tick:demoParser?.currentTick||0,name,detail:''};
 if(name==='player_death')row.detail=(e.attackerPlayer?.name||'未知')+' → '+(e.player?.name||'未知')+' · '+(e.weapon||'未知武器')+(e.headshot?' · 爆头':'');
 else if(name==='round_end')row.detail='回合结束 · 获胜队伍 '+(e.winner??'?');
 else if(name==='bomb_planted'||name==='bomb_defused')row.detail=e.player?.name||'炸弹事件';
 else row.detail=e.player?.name||'';
 gameEvents.push(row);if(gameEvents.length>500)gameEvents.shift();
}
function draw(frame){
 const canvas=$('radar'),ctx=canvas.getContext('2d');if(!ctx)return;
 const w=canvas.width,h=canvas.height;ctx.clearRect(0,0,w,h);ctx.fillStyle='#0a141b';ctx.fillRect(0,0,w,h);
 ctx.strokeStyle='#ffffff12';ctx.lineWidth=1;
 for(let x=30;x<w;x+=36){ctx.beginPath();ctx.moveTo(x,0);ctx.lineTo(x,h);ctx.stroke()}
 for(let y=20;y<h;y+=36){ctx.beginPath();ctx.moveTo(0,y);ctx.lineTo(w,y);ctx.stroke()}
 ctx.fillStyle='#91a3b0';ctx.font='18px system-ui';ctx.fillText('TACTICAL REPLAY · '+(frame?.tick??0),20,28);
 renderThree(frame);
 const all=frames.flatMap(f=>f.players);if(!all.length){ctx.fillText('等待玩家位置数据…',20,60);return}
 let minX=Math.min(...all.map(p=>p.x)),maxX=Math.max(...all.map(p=>p.x)),minY=Math.min(...all.map(p=>p.y)),maxY=Math.max(...all.map(p=>p.y));
 if(maxX-minX<1){maxX=minX+1}if(maxY-minY<1){maxY=minY+1}
 const pad=55,sx=(w-pad*2)/(maxX-minX),sy=(h-pad*2)/(maxY-minY),scale=Math.min(sx,sy);
 const ox=(w-(maxX-minX)*scale)/2,oy=(h-(maxY-minY)*scale)/2;
 for(const p of (frame?.players||[])){
  const x=ox+(p.x-minX)*scale,y=h-(oy+(p.y-minY)*scale);
  ctx.beginPath();ctx.arc(x,y,9,0,Math.PI*2);ctx.fillStyle=p.team===3?'#e8b65d':p.team===2?'#64b7e8':'#b4c1ca';ctx.fill();
  ctx.strokeStyle=p.alive?'#eaf5f0':'#e36b6b';ctx.lineWidth=2;ctx.stroke();
  ctx.fillStyle='#edf4f8';ctx.font='13px system-ui';ctx.fillText(p.name.slice(0,16),x+12,y+4);
 }
}
function showFrame(){
 if(!frames.length)return;const f=frames[Math.max(0,Math.min(replayIndex,frames.length-1))];
 $('tickLabel').textContent='Tick '+f.tick;$('replayClock').textContent=(f.time/60|0).toString().padStart(2,'0')+':'+(f.time%60|0).toString().padStart(2,'0');
 $('replaySeek').value=frames.length>1?replayIndex/(frames.length-1)*1000:0;
 $('players').innerHTML=f.players.map(p=>'<div>'+safe(p.name)+' · '+(p.team===3?'CT':p.team===2?'T':'?')+' · '+(p.alive?'存活':'阵亡')+' · HP '+p.hp+' · K/D '+p.k+'/'+p.d+'</div>').join('')||'当前帧没有存活玩家位置';
 $('playerCount').textContent=f.players.length+' 人';draw(f);
}
window.replayStep=(n)=>{replayIndex=Math.max(0,Math.min(frames.length-1,replayIndex+n));showFrame()};
window.toggleReplay=()=>{if(replayTimer){clearInterval(replayTimer);replayTimer=null;$('playReplay').textContent='▶ 播放'}else{if(!frames.length)return;if(replayIndex>=frames.length-1)replayIndex=0;$('playReplay').textContent='Ⅱ 暂停';replayTimer=setInterval(()=>{if(replayIndex>=frames.length-1){clearInterval(replayTimer);replayTimer=null;$('playReplay').textContent='▶ 播放';return}replayIndex++;showFrame()},100)}};
$('replaySeek').addEventListener('input',e=>{replayIndex=Math.round(Number(e.target.value)/1000*(frames.length-1));showFrame()});
window.startFullDemo=async(file)=>{
 $('replayPanel').style.display='block';$('parseStatus').textContent='正在载入完整解析器…';$('parseBar').style.width='0%';$('players').textContent='正在读取…';frames=[];gameEvents=[];replayIndex=0;
 if(replayTimer){clearInterval(replayTimer);replayTimer=null}
 try{
  demoParser=new DemoReader({entities:EntityMode.GAMEPLAY});
  demoParser.on('progress',bytes=>{$('parseBar').style.width=Math.min(100,bytes/file.size*100).toFixed(1)+'%';$('parseStatus').textContent='解析中 '+(bytes/1048576).toFixed(1)+' / '+(file.size/1048576).toFixed(1)+' MB'});
  demoParser.on('tickend',tick=>{
   totalTicks=Math.max(totalTicks,tick);
   if(tick%8===0||tick===0){const s=snapshot(tick);if(s.players.length)frames.push(s)}
  });
  demoParser.gameEvents.on('gameEvent',(name,e)=>addEvent(name,e));
  const outcome=await demoParser.parseDemo(file);
  const last=snapshot(demoParser.currentTick);if(last.players.length)frames.push(last);
  $('parseBar').style.width='100%';
  $('parseStatus').textContent=outcome.status==='complete'?'解析完成':('解析状态：'+outcome.status);
  $('eventCount').textContent=gameEvents.length;
  $('events').innerHTML=gameEvents.slice(-80).reverse().map(e=>'<div>Tick '+e.tick+' · '+safe(e.name)+' · '+safe(e.detail)+'</div>').join('')||'没有捕获到游戏事件';
  if(frames.length){replayIndex=0;populatePlayerSelect();$('threePanel').style.display='block';showFrame();$('scene').style.display='none';$('radar').style.display='block';}
  else $('players').textContent='解析完成，但没有提取到玩家位置。请确认 Demo 是否为完整 CS2 比赛录像。';
 }catch(err){$('parseStatus').textContent='解析失败';$('players').textContent=String(err?.message||err);$('demoInfo').textContent+='\\n完整解析失败：'+String(err?.message||err)}
};
</script></body></html>
""".trimIndent()
}
