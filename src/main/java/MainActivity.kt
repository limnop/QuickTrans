package dev.limnop.quicktrans

import android.app.*
import android.os.*
import android.content.*
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.text.*
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.*
import java.util.concurrent.*

class MainActivity: Activity() {
    private val prefs by lazy { getSharedPreferences("settings",0) }
    private fun setting(name:String, fallback:String="") = prefs.getString(name,fallback)!!
    private fun t(zh:String,en:String) = when(setting("ui")) {
        "中文" -> zh
        "English" -> en
        else -> if(resources.configuration.locales[0].language=="zh") zh else en
    }
    private val languages by lazy { listOf(t("自动检测","Detect"),"简体中文","English","日本語","한국어","繁體中文","Français","Deutsch","Español","Русский","Português","Italiano","العربية","ไทย","Tiếng Việt") }
    private var from=0
    private var to=1
    private var style=0
    private lateinit var source:EditText
    private lateinit var result:TextView
    private lateinit var top:TextView
    private lateinit var bottom:TextView
    private val chips=mutableListOf<TextView>()
    private val seed by lazy { prefs.getInt("seed",0xff7454cd.toInt()) }
    private val colors by lazy { ThemeColors(seed) }
    private val primary get()=colors.primary
    private val paper get()=colors.surface
    private val ink get()=colors.ink
    private val mint get()=colors.soft
    private fun pill(color:Int,r:Int=30)=android.graphics.drawable.RippleDrawable(
        android.content.res.ColorStateList.valueOf(0x26000000),box(color,r),box(Color.WHITE,r))
    private fun icon(id:Int,desc:String,bg:Int=Color.TRANSPARENT,fg:Int=primary,action:()->Unit)=ImageButton(this).apply {
        setImageResource(id)
        contentDescription=desc
        setColorFilter(fg)
        background=pill(bg)
        onTap { action() }
    }
    private fun dp(i:Int)=(resources.displayMetrics.density*i).toInt()
    private fun box(color:Int,r:Int=20)=GradientDrawable().apply { setColor(color); cornerRadius=dp(r).toFloat() }
    private fun row(vertical:Boolean=false)=LinearLayout(this).apply {
        orientation=if(vertical) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        gravity=Gravity.CENTER_VERTICAL
    }
    private fun LinearLayout.put(v:View,w:Int,h:Int,weight:Float=0f) {
        addView(v,LinearLayout.LayoutParams(if(w>0) dp(w) else w,if(h>0) dp(h) else h,weight))
    }
    private fun label(value:String,size:Int=15,action:(()->Unit)?=null)=TextView(this).apply {
        text=value; textSize=size.toFloat(); gravity=Gravity.CENTER
        setTextColor(primary); typeface=Typeface.create("sans-serif-medium",Typeface.NORMAL)
        if(action!=null) { background=pill(mint); onTap { action() } }
    }
    private lateinit var tapSound:TapSound
    fun playTap() {
        if(prefs.getBoolean("sounds",true)) tapSound.play()
    }
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        tapSound=TapSound(this)
        if(Build.VERSION.SDK_INT>=30) window.setDecorFitsSystemWindows(false)
        from=prefs.getInt("from",0); to=prefs.getInt("to",1); style=prefs.getInt("style",0)
        val root=row(true)
        root.setBackgroundColor(paper)
        window.statusBarColor=paper
        window.navigationBarColor=paper
        window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        root.setPadding(dp(14),0,dp(14),dp(10))
        val header=row()
        header.put(label("QuickTrans",24).apply {
            gravity=Gravity.START or Gravity.CENTER_VERTICAL
            setPadding(dp(6),0,0,0)
            letterSpacing=-0.035f
            setTextColor(ink)
        },0,-1,1f)
        header.put(icon(R.drawable.palette,t("主题配色","Colors"),mint){ themePicker() },44,44)
        header.put(View(this),8,1)
        header.put(icon(R.drawable.tune,t("设置","Settings"),mint){ settings() },44,44)
        root.put(header,-1,64)
        val styles=row()
        listOf(t("信达雅","Elegant"),t("直译","Literal"),t("口语","Casual"),t("商务","Business")).forEachIndexed { i,s ->
            val chip=label(s,14){ style=i; refresh(); schedule() }
            chips.add(chip)
            if(i>0) styles.put(View(this),4,1)
            styles.put(chip,0,40,1f)
        }
        root.put(styles,-1,48)
        root.put(View(this),-1,8)
        source=EditText(this).apply {
            tintField()
            inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            hint=t("输入或粘贴原文…","Type or paste text…")
        }
        result=TextView(this).apply {
            hint=t("译文","Translation")
            setTextIsSelectable(true)
        }
        fun card(first:Boolean):View {
            val panel=row(true)
            panel.background=box(if(first) Color.WHITE else mint,28)
            panel.setPadding(dp(12),dp(8),dp(10),dp(8))
            val bar=row()
            val lang=label("") { choose(first) }.apply {
                background=pill(if(first) mint else colors.accent)
                setPadding(dp(14),0,dp(8),0)
                setCompoundDrawablesWithIntrinsicBounds(null,null,getDrawable(R.drawable.down)!!.mutate().apply { setTint(primary) },null)
                compoundDrawablePadding=dp(4)
                setSingleLine()
                maxWidth=dp(170)
            }
            if(first) top=lang else bottom=lang
            bar.put(lang,-2,40)
            bar.put(View(this),0,1,1f)
            if(first) {
                bar.put(icon(R.drawable.paste,t("粘贴","Paste"),paper){
                    val clip=getSystemService(android.content.ClipboardManager::class.java).primaryClip
                    clip?.getItemAt(0)?.text?.let { source.setText(it); source.setSelection(it.length) }
                },42,42)
                bar.put(icon(R.drawable.clear,t("清空","Clear")){ source.text.clear() },42,42)
            } else {
                bar.put(icon(R.drawable.retry,t("重译","Retry")){ schedule(0) },42,42)
                bar.put(icon(R.drawable.copy,t("复制","Copy"),primary,Color.WHITE){
                    if(result.length()>0) getSystemService(android.content.ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("QuickTrans",result.text))
                },42,42)
            }
            panel.put(bar,-1,44)
            val field=if(first) source else result
            field.background=null
            field.gravity=Gravity.TOP or Gravity.START
            field.setPadding(dp(7),dp(8),dp(8),0)
            field.textSize=19f; field.setTextColor(ink); field.setHintTextColor(colors.muted)
            field.setLineSpacing(dp(3).toFloat(),1f)
            panel.put(if(first) field else ScrollView(this).apply { addView(field) },-1,0,1f)
            return panel
        }
        val stack=FrameLayout(this)
        val panels=row(true)
        panels.put(card(true),-1,0,1f)
        panels.put(View(this),-1,14)
        panels.put(card(false),-1,0,1f)
        stack.addView(panels)
        stack.addView(icon(R.drawable.swap,t("交换","Swap"),primary,Color.WHITE){ swap() }.apply {
            background=pill(primary,18)
            elevation=dp(4).toFloat()
        },FrameLayout.LayoutParams(dp(54),dp(50),Gravity.CENTER))
        root.put(stack,-1,0,1f)
        setContentView(root)
        refresh()
        if(state!=null) {
            source.setText(state.getString("input",""))
            source.setSelection(source.length())
            val saved=state.getString("output","")
            if(saved.isNotEmpty()) result.text=saved
            else if(source.length()>0) result.hint=t("点击重译继续","Tap retry to translate")
        }
        source.isSaveEnabled=false
        source.addTextChangedListener(object:TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}
            override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}
            override fun afterTextChanged(s:Editable?) { schedule() }
        })
        if(Build.VERSION.SDK_INT>=30) root.setOnApplyWindowInsetsListener { _,insets ->
            val safe=insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
            root.setPadding(dp(14)+safe.left,safe.top,dp(14)+safe.right,dp(10)+safe.bottom)
            if(!insets.isVisible(WindowInsets.Type.ime())) keyboard()
            insets
        }
        if(Build.VERSION.SDK_INT<30) {
            var previousHeight=0
            root.viewTreeObserver.addOnGlobalLayoutListener {
                if(root.height > previousHeight + dp(90)) keyboard()
                previousHeight=root.height
            }
        }
        source.requestFocus()
    }

    override fun onSaveInstanceState(out:Bundle) {
        super.onSaveInstanceState(out)
        out.putString("input",source.text.toString())
        out.putString("output",result.text.toString())
    }
    private var attempts=0
    private val show=object:Runnable {
        override fun run() {
        if(hasWindowFocus() && !isFinishing && !isDestroyed) {
            if(Build.VERSION.SDK_INT>=30 && source.rootWindowInsets?.isVisible(WindowInsets.Type.ime())==true) return
            source.requestFocus()
            if(Build.VERSION.SDK_INT>=30) source.windowInsetsController?.show(WindowInsets.Type.ime())
            getSystemService(InputMethodManager::class.java).showSoftInput(source,0)
            if(Build.VERSION.SDK_INT>=30 && ++attempts<3) source.postDelayed(this,260)
        }
        }
    }
    private fun keyboard() {
        attempts=0
        source.removeCallbacks(show)
        source.postDelayed(show,65)
    }
    override fun onResume() {
        super.onResume()
        keyboard()
    }
    override fun onWindowFocusChanged(focus:Boolean) {
        super.onWindowFocusChanged(focus)
        if(focus && ::source.isInitialized) keyboard()
    }
    private fun refresh() {
        top.text=languages[from]; bottom.text=languages[to]
        chips.forEachIndexed { i,v ->
            val radius=dp(22).toFloat()
            val l=if(i==0 || i==style) radius else dp(6).toFloat()
            val r=if(i==3 || i==style) radius else dp(6).toFloat()
            val shape=box(if(i==style) primary else colors.accent).apply {
                cornerRadii=floatArrayOf(l,l,r,r,r,r,l,l)
            }
            v.background=android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x22000000),shape,null)
            v.isSelected=i==style
            v.setTextColor(if(i==style) Color.WHITE else ink)
        }
        prefs.edit().putInt("from",from).putInt("to",to).putInt("style",style).apply()
    }
    private fun choose(first:Boolean) {
        val offset=if(first) 0 else 1
        val anchor=if(first) top else bottom
        val list=ListView(this)
        val popup=PopupWindow(list,dp(190),dp(200),false)
        popup.setBackgroundDrawable(box(Color.WHITE,18))
        popup.elevation=dp(8).toFloat()
        popup.isOutsideTouchable=true
        popup.inputMethodMode=PopupWindow.INPUT_METHOD_NEEDED
        popup.height=minOf(dp(280),popup.getMaxAvailableHeight(anchor))
        list.adapter=ArrayAdapter(this,android.R.layout.simple_list_item_1,languages.drop(offset))
        list.isSoundEffectsEnabled=false
        list.setOnItemClickListener { _,_,i,_ ->
            popup.dismiss()
            playTap()
            source.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            if(first) from=i else to=i+1
            if(from==to) { if(first) to=if(from==1) 2 else 1 else from=0 }
            refresh(); schedule()
        }
        popup.showAsDropDown(anchor)
    }
    private fun swap() {
        val old=source.text.toString()
        val translated=result.text.toString()
        val previous=from
        from=to
        val inferred=when {
            old.any { it in 'ぁ'..'ヿ' } -> 3
            old.any { it in '가'..'힣' } -> 4
            old.any { it in '一'..'鿿' } -> 1
            old.any { it in 'А'..'я' } -> 9
            old.any { it in 'ء'..'ي' } -> 12
            old.any { it in 'ก'..'๛' } -> 13
            else -> 2
        }
        to=when {
            previous!=0 -> previous
            inferred!=from -> inferred
            from==1 -> 2
            else -> 1
        }
        refresh()
        if(translated.isEmpty()) schedule() else {
            source.setText(translated); source.setSelection(translated.length)
            cancel(); result.text=old
        }
    }

    private val pool=Executors.newCachedThreadPool()
    private var job:Future<*>?=null
    private var active:Request?=null
    private var pending:Runnable?=null
    private fun cancel() {
        pending?.let { source.removeCallbacks(it) }
        job?.cancel(true)
        active?.connection?.let { pool.execute { it.disconnect() } }
        active=null
    }
    private fun schedule(delay:Long=550) {
        cancel()
        result.text=""
        val input=source.text.toString().trim()
        val secret=setting("key")
        result.hint=when {
            input.isEmpty() -> t("译文","Translation")
            secret.isEmpty() -> t("请先点右上角设置，配置翻译服务","Open Settings to configure translation")
            else -> t("翻译中…","Translating…")
        }
        if(input.isEmpty() || secret.isEmpty()) return
        val request=Request()
        active=request
        val tone=listOf("Faithful, fluent and elegant","Literal, close to original syntax","Casual spoken language","Professional business language")[style]
        val instruction="Translate from "+(if(from==0) "the detected language" else languages[from])+
            " into "+languages[to]+". Style: "+tone+". Preserve formatting."
        pending=Runnable {
            job=pool.submit {
                val response=runCatching { request.translate(setting("base"),setting("model"),secret,instruction,input) }
                runOnUiThread {
                    if(active===request) response.fold({ result.text=it },{
                        result.hint=if(it is UnexpectedTranslation) t("返回格式异常，请重译或更换模型","Unexpected response. Retry or change model.") else (it.message?.takeIf { m -> m.startsWith("HTTP ") } ?: t("翻译失败","Translation failed"))+
                            t(" · 请检查网络和设置"," · Check network and settings")
                    })
                }
            }
        }.also { source.postDelayed(it,delay) }
    }
    override fun onDestroy() {
        cancel(); source.removeCallbacks(show); pool.shutdown(); tapSound.release(); super.onDestroy()
    }

    private fun AlertDialog.decorate() {
        window?.setBackgroundDrawable(android.graphics.drawable.InsetDrawable(box(Color.WHITE,28),dp(12)))
        getButton(-2).apply { onTap { dismiss() };  setTextColor(primary); background=pill(Color.TRANSPARENT) }
        getButton(-1).apply { setTextColor(Color.WHITE); background=pill(primary) }
    }
    private fun EditText.tintField() {
        backgroundTintList=android.content.res.ColorStateList.valueOf(primary)
        highlightColor=colors.accent
        textCursorDrawable?.setTint(primary)
        setTextColor(ink)
    }
    private fun settings() {
        val form=row(true)
        form.setPadding(dp(22),dp(8),dp(22),0)
        fun field(title:String,value:String):EditText {
            form.put(label(title,13).apply { gravity=Gravity.START or Gravity.CENTER_VERTICAL },-1,28)
            return EditText(this).apply { tintField(); setSingleLine(); textSize=16f; setText(value); form.put(this,-1,46) }
        }
        val options=listOf(t("跟随系统","System"),"中文","English")
        var ui=options.indexOf(setting("ui")).coerceAtLeast(0)
        val language=label("") {}
        fun update() { language.text=t("界面语言","Interface")+"  ·  "+options[ui]+" ▾" }
        update()
        language.onTap {
            AlertDialog.Builder(this).setItems(options.toTypedArray()){ _,i -> playTap(); language.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); ui=i; update() }.show().listView.isSoundEffectsEnabled=false
        }
        form.put(language,-1,44)
        var sounds=prefs.getBoolean("sounds",true)
        val sound=label("").apply { background=pill(mint) }
        fun showSound() {
            sound.text=t("按键音","Button sounds")+"  ·  "+if(sounds) t("开","On") else t("关","Off")
        }
        showSound()
        sound.onTap {
            sounds=!sounds
            if(sounds && !prefs.getBoolean("sounds",true)) tapSound.play()
            showSound()
        }
        form.put(View(this),1,6)
        form.put(sound,-1,44)
        form.put(View(this),1,6)
        val provider=label("").apply { background=pill(colors.accent) }
        form.put(provider,-1,44)
        val base=field("Base URL",setting("base",providers.first().base))
        val model=field(t("模型","Model"),setting("model",providers.first().model))
        val actions=row()
        val pickModel=label(t("选择模型","Choose model")).apply { background=pill(mint) }
        val fetch=label(t("从服务获取","Fetch models")).apply { background=pill(mint) }
        actions.put(pickModel,0,40,1f)
        actions.put(View(this),6,1)
        actions.put(fetch,0,40,1f)
        form.put(actions,-1,48)
        val key=field("API Key","")
        key.inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        fun saved(url:String)=if(url==setting("base")) setting("key") else setting("key:$url")
        fun currentBase()=base.text.toString().trim().trimEnd('/')
        fun displayModels(ids:List<String>) {
            val items=ids.filter { it.isNotBlank() }.distinct()
            if(items.isEmpty()) {
                model.error=t("请手填或从服务获取","Type or fetch a model")
                return
            }
            AlertDialog.Builder(this).setTitle(t("选择模型","Choose model"))
                .setSingleChoiceItems(items.toTypedArray(),items.indexOf(model.text.toString())) { d,i ->
                    playTap()
                    model.setText(items[i])
                    d.dismiss()
                }.show().listView.isSoundEffectsEnabled=false
        }
        val fetched=mutableMapOf<String,List<String>>()
        pickModel.onTap {
            val url=currentBase()
            displayModels(fetched[url] ?: (suggestions(url)+model.text.toString()))
        }
        fetch.onTap {
            val url=currentBase()
            if(runCatching { endpoint(url) }.isFailure) { base.error="HTTPS Base URL"; return@onTap }
            val token=key.text.toString().trim()
            val encrypted=saved(url)
            fetch.isEnabled=false
            fetch.text=t("获取中…","Loading…")
            pool.execute {
                val response=runCatching { listModels(url,token.ifEmpty { Vault.decrypt(encrypted) }) }
                runOnUiThread {
                    if(!isDestroyed && !isFinishing && fetch.isAttachedToWindow) {
                        fetch.isEnabled=true
                        fetch.text=t("从服务获取","Fetch models")
                        if(currentBase()==url) response.fold({
                            fetched[url]=it
                            displayModels(it)
                        },{
                            Toast.makeText(this,t("获取失败，请检查 Key 或手填模型","Check key or enter a model manually"),Toast.LENGTH_SHORT).show()
                        })
                    }
                }
            }
        }
        val custom=t("自定义","Custom")
        fun updateProvider() {
            val url=base.text.toString().trim().trimEnd('/')
            provider.text=(providers.find { it.base==url }?.name ?: custom)+"  ▾"
            key.hint=if(saved(url).isEmpty()) "API Key" else t("已保存，留空保留","Saved · leave blank to keep")
        }
        updateProvider()
        base.addTextChangedListener(object:TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}
            override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}
            override fun afterTextChanged(s:Editable?) {
                key.text.clear()
                updateProvider()
            }
        })
        provider.onTap {
            AlertDialog.Builder(this).setTitle(t("模型供应商","Provider"))
                .setItems((providers.map { it.name }+custom).toTypedArray()){ _,i ->
                    playTap()
                    val selected=providers.getOrNull(i)
                    base.setText(selected?.base.orEmpty())
                    model.setText(selected?.let { setting("model:"+it.base,it.model) }.orEmpty())
                    if(selected==null) base.requestFocus()
                }.show().listView.isSoundEffectsEnabled=false
        }
        form.put(label(t("停顿后自动发送原文至所选服务，可能产生费用。","Text is sent automatically after a pause. Charges may apply."),13),-1,-2)
        val dialog=AlertDialog.Builder(this).setTitle(t("设置","Settings")).setView(ScrollView(this).apply { addView(form) })
            .setNegativeButton(t("取消","Cancel"),null).setPositiveButton(t("保存","Save"),null).show()
        dialog.decorate()
        dialog.getButton(-1).onTap {
            val url=base.text.toString().trim().trimEnd('/')
            val id=model.text.toString().trim()
            val token=key.text.toString().trim()
            if(runCatching { endpoint(url) }.isFailure) { base.error="HTTPS Base URL"; return@onTap }
            if(id.isEmpty()) { model.error="Model"; return@onTap }
            if(token.isEmpty() && saved(url).isEmpty() && setting("key").isNotEmpty()) {
                key.error=t("请为该地址输入 Key","Enter a key for this URL"); return@onTap
            }
            val secret=if(token.isEmpty()) saved(url) else runCatching { Vault.encrypt(token) }.getOrElse {
                key.error="Android Keystore"; return@onTap
            }
            val choice=if(ui==0) "" else options[ui]
            val changed=choice!=setting("ui")
            val old=setting("base")
            val modelChanged=id!=setting("model")
            val editor=prefs.edit()
            if(old.isNotEmpty()) editor.putString("key:$old",setting("key")).putString("model:$old",setting("model"))
            editor.putBoolean("sounds",sounds).putString("key:$url",secret).putString("model:$url",id)
                .putString("base",url).putString("key",secret).putString("model",id).putString("ui",choice).apply()
            dialog.dismiss()
            if(changed) recreate() else if(old!=url) {
                cancel()
                result.text=""
                result.hint=if(source.length()>0) t("已切换服务，点击重译","Provider changed. Tap retry.") else t("译文","Translation")
            } else if(token.isNotEmpty() || modelChanged) schedule()
        }
    }
    private var picker:AlertDialog?=null
    private fun themePicker(samples:List<Int> = emptyList()) {
        picker?.dismiss()
        val form=row(true)
        form.setPadding(dp(20),dp(8),dp(20),0)
        val hex=EditText(this).apply { tintField(); setSingleLine(); hint="#RRGGBB" }
        val preview=label(t("信达雅","Elegant")).apply { setTextColor(Color.WHITE) }
        val sample=row()
        sample.put(hex,0,48,1f)
        sample.put(preview,110,42)
        fun select(color:Int) {
            hex.setText("#%06X".format(color and 0xffffff))
        }
        fun swatches(list:List<Int>) {
            val band=row()
            for(color in list) {
                val holder=FrameLayout(this)
                holder.addView(View(this).apply {
                    background=pill(color)
                    contentDescription="#%06X".format(color and 0xffffff)
                    onTap { select(color) }
                },FrameLayout.LayoutParams(dp(38),dp(38),Gravity.CENTER))
                band.put(holder,0,48,1f)
            }
            form.put(band,-1,52)
        }
        swatches(listOf("#7454CD","#326DDC","#008778","#B04A78","#D76B24","#536373").map(Color::parseColor))
        form.put(label(t("从图片提取配色","Pick colors from image")) {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type="image/*"; addCategory(Intent.CATEGORY_OPENABLE)
            },81)
        },-1,46)
        if(samples.isNotEmpty()) swatches(samples)
        form.put(sample,-1,64)
        fun parsed()=hex.text.toString().trim().removePrefix("#").takeIf { it.matches(Regex("[a-fA-F0-9]{6}")) }?.let { Color.parseColor("#"+it) }
        hex.addTextChangedListener(object:TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}
            override fun onTextChanged(s:CharSequence?,a:Int,b:Int,c:Int){}
            override fun afterTextChanged(s:Editable?) {
                parsed()?.let { preview.background=box(ThemeColors(it).primary) }
            }
        })
        select(samples.firstOrNull() ?: seed)
        val dialog=AlertDialog.Builder(this).setTitle(t("主题配色","Theme colors")).setView(form)
            .setNegativeButton(t("取消","Cancel"),null).setPositiveButton(t("应用","Apply"),null).show()
        picker=dialog
        dialog.decorate()
        dialog.getButton(-1).onTap {
            val color=parsed() ?: run { hex.error="#RRGGBB"; return@onTap }
            prefs.edit().putInt("seed",color).apply()
            dialog.dismiss()
            recreate()
        }
    }
    override fun onActivityResult(code:Int,status:Int,data:Intent?) {
        super.onActivityResult(code,status,data)
        if(code!=81 || status!=RESULT_OK) return
        val uri=data?.data ?: return
        pool.execute {
            val samples=runCatching { imageColors(contentResolver,uri) }
            runOnUiThread {
                if(!isDestroyed && !isFinishing && picker?.isShowing==true)
                    samples.fold(::themePicker) { Toast.makeText(this,t("无法读取图片","Cannot read image"),Toast.LENGTH_SHORT).show() }
            }
        }
    }
}
