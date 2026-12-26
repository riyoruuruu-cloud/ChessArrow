package com.chess.arrows

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.*

class MainActivity : Activity() {
    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        web = WebView(this)
        setContentView(web)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            // Biar chess.com gak ngira ini WebView jadul
            userAgentString = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36"
        }

        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                if (url.contains("chess.com")) {
                    view.evaluateJavascript(SCRIPT, null)
                }
            }
        }
        web.loadUrl("https://www.chess.com/play/online")
    }

    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    companion object {
        // Script lo, dibersihin dari %20 dan %3E hasil copy bookmarklet
        val SCRIPT = """
        (function(){
          const old=document.getElementById('cb-arrow-btn'); if(old) old.remove();
          let mode=false,drag=false,moved=false,sx=0,sy=0,bx=0,by=0;
          const btn=document.createElement('button');
          btn.id='cb-arrow-btn'; btn.innerText='Mode: Gerak Bidak';
          Object.assign(btn.style,{position:'fixed',bottom:'80px',right:'15px',zIndex:'2147483647',padding:'12px 16px',background:'#2b2b2b',color:'#fff',border:'2px solid #81b64c',borderRadius:'10px',fontWeight:'bold',fontSize:'13px',boxShadow:'0 4px 12px rgba(0,0,0,0.6)',touchAction:'none',userSelect:'none'});
          btn.addEventListener('touchstart',e=>{e.stopPropagation();const t=e.touches[0],r=btn.getBoundingClientRect();drag=true;moved=false;sx=t.clientX;sy=t.clientY;bx=r.left;by=r.top;},{passive:false});
          btn.addEventListener('touchmove',e=>{if(!drag)return;e.preventDefault();e.stopPropagation();const t=e.touches[0],dx=t.clientX-sx,dy=t.clientY-sy;if(Math.abs(dx)>6||Math.abs(dy)>6)moved=true;if(moved){btn.style.left=Math.max(5,Math.min(window.innerWidth-btn.offsetWidth-5,bx+dx))+'px';btn.style.top=Math.max(5,Math.min(window.innerHeight-btn.offsetHeight-5,by+dy))+'px';btn.style.right='auto';btn.style.bottom='auto';}},{passive:false});
          btn.addEventListener('touchend',e=>{e.stopPropagation();if(drag&&!moved){mode=!mode;btn.innerText=mode?'Mode: Gambar Panah':'Mode: Gerak Bidak';btn.style.background=mode?'#81b64c':'#2b2b2b';}drag=false;});
          document.body.appendChild(btn);
          const fire=(type,t)=>{const el=document.elementFromPoint(t.clientX,t.clientY)||document.querySelector('wc-chess-board,chess-board');if(!el)return;const opts={bubbles:true,cancelable:true,view:window,button:2,buttons:type==='up'?0:2,clientX:t.clientX,clientY:t.clientY,pointerId:1,pointerType:'mouse',isPrimary:true};el.dispatchEvent(new PointerEvent('pointer'+type,opts));el.dispatchEvent(new MouseEvent('mouse'+type,opts));};
          const getBoard=e=>e.target&&e.target.closest&&e.target.closest('wc-chess-board,chess-board');
          const blockGhost=e=>{if(mode&&e.isTrusted&&getBoard(e)){e.preventDefault();e.stopImmediatePropagation();}};
          ['pointerdown','pointermove','pointerup','mousedown','mouseup','click','contextmenu'].forEach(ev=>document.addEventListener(ev,blockGhost,{passive:false,capture:true}));
          document.addEventListener('touchstart',e=>{if(!mode||!getBoard(e))return;e.preventDefault();e.stopImmediatePropagation();fire('down',e.touches[0]);},{passive:false,capture:true});
          document.addEventListener('touchmove',e=>{if(!mode||!getBoard(e))return;e.preventDefault();e.stopImmediatePropagation();fire('move',e.touches[0]);},{passive:false,capture:true});
          document.addEventListener('touchend',e=>{if(!mode||!getBoard(e))return;e.preventDefault();e.stopImmediatePropagation();fire('up',e.changedTouches[0]);},{passive:false,capture:true});
        })();
        """.trimIndent()
    }
}