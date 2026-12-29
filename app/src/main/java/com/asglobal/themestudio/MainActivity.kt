package com.asglobal.themestudio

import android.app.Activity
import android.app.WallpaperManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(7, 17, 39)
    private val card = Color.rgb(18, 33, 61)
    private val gold = Color.rgb(239, 198, 111)
    private val pale = Color.rgb(177, 192, 215)
    private val prefs by lazy { getSharedPreferences("as_theme_studio_fresh", MODE_PRIVATE) }
    private var tab = "Home"
    private var category = "All"
    private var wallpaperQuery = ""
    private var favouritesOnly = false
    private val categories = listOf("All","Girls","Boys","Couple","Luxury Cars","Super Bikes","Flowers","Butterflies","Anime","Gaming","Nature","Ocean","Mountains","Space","Fantasy","Cute","Mini Icons","Joker","Ghost","Weapon","Army")
    private data class Pack(val name:String,val group:String,val colors:IntArray,val note:String)
    private val packs = listOf(
        Pack("Aurora Dreams","Nature",intArrayOf(0xFF07152E.toInt(),0xFF147B91.toInt(),0xFF8BD8C7.toInt()),"Northern lights"),
        Pack("Pink Blossom","Girls",intArrayOf(0xFF40152F.toInt(),0xFFB94E83.toInt(),0xFFFFC6DA.toInt()),"Soft floral elegance"),
        Pack("Midnight Racer","Cars",intArrayOf(0xFF080D19.toInt(),0xFF173B67.toInt(),0xFF27A4C8.toInt()),"Neon city drive"),
        Pack("Golden Hour","Couple",intArrayOf(0xFF321B26.toInt(),0xFFB66D43.toInt(),0xFFFFD18A.toInt()),"Warm sunset moments"),
        Pack("Lavender Sky","Girls",intArrayOf(0xFF211638.toInt(),0xFF7654A8.toInt(),0xFFE0C7FF.toInt()),"Dreamy purple clouds"),
        Pack("Street Legend","Bikes",intArrayOf(0xFF111827.toInt(),0xFF394B62.toInt(),0xFFE0A45D.toInt()),"Premium motorcycle"),
        Pack("Anime Pulse","Anime",intArrayOf(0xFF170D30.toInt(),0xFF6C1D83.toInt(),0xFFFF4B85.toInt()),"Electric anime mood"),
        Pack("Forest Calm","Nature",intArrayOf(0xFF0C2827.toInt(),0xFF28664D.toInt(),0xFFB0D69A.toInt()),"Quiet green escape"),
        Pack("Blue Geometry","Minimal",intArrayOf(0xFF0A1C39.toInt(),0xFF315D91.toInt(),0xFFB7D9F5.toInt()),"Clean modern shapes"),
        Pack("Cute Clouds","Cute",intArrayOf(0xFF4B2B66.toInt(),0xFFB27DCB.toInt(),0xFFFFD8EE.toInt()),"Pastel cloud dream"),
        Pack("Crimson Speed","Boys",intArrayOf(0xFF1D0A17.toInt(),0xFF8F1838.toInt(),0xFFFF6B6B.toInt()),"Bold red energy"),
        Pack("Ocean Blue","Boys",intArrayOf(0xFF061C35.toInt(),0xFF087E9B.toInt(),0xFF9BE7F1.toInt()),"Deep ocean glow")
    )
    private val wallpaperLibrary: List<Pack> by lazy {
        val groups = listOf(
            "Girls" to intArrayOf(0xFF40152F.toInt(),0xFFB94E83.toInt(),0xFFFFC6DA.toInt()),
            "Boys" to intArrayOf(0xFF07152E.toInt(),0xFF174B85.toInt(),0xFF4BA3D9.toInt()),
            "Couple" to intArrayOf(0xFF321B26.toInt(),0xFFB66D43.toInt(),0xFFFFD18A.toInt()),
            "Luxury Cars" to intArrayOf(0xFF080D19.toInt(),0xFF173B67.toInt(),0xFF27A4C8.toInt()),
            "Super Bikes" to intArrayOf(0xFF111827.toInt(),0xFF394B62.toInt(),0xFFE0A45D.toInt()),
            "Flowers" to intArrayOf(0xFF3B1736.toInt(),0xFFB84F85.toInt(),0xFFFFD2E6.toInt()),
            "Butterflies" to intArrayOf(0xFF172B56.toInt(),0xFF5B62B8.toInt(),0xFFFFB7D5.toInt()),
            "Anime" to intArrayOf(0xFF170D30.toInt(),0xFF6C1D83.toInt(),0xFFFF4B85.toInt()),
            "Gaming" to intArrayOf(0xFF10152F.toInt(),0xFF2854A1.toInt(),0xFF38D5D0.toInt()),
            "Nature" to intArrayOf(0xFF0C2827.toInt(),0xFF28664D.toInt(),0xFFB0D69A.toInt()),
            "Ocean" to intArrayOf(0xFF061C35.toInt(),0xFF087E9B.toInt(),0xFF9BE7F1.toInt()),
            "Mountains" to intArrayOf(0xFF182A43.toInt(),0xFF617D9D.toInt(),0xFFE0D9C8.toInt()),
            "Space" to intArrayOf(0xFF090B28.toInt(),0xFF342A83.toInt(),0xFF9A72E8.toInt()),
            "Fantasy" to intArrayOf(0xFF24143C.toInt(),0xFF68438E.toInt(),0xFFE5B6FF.toInt()),
            "Cute" to intArrayOf(0xFF4B2B66.toInt(),0xFFB27DCB.toInt(),0xFFFFD8EE.toInt()),
            "Mini Icons" to intArrayOf(0xFF12233E.toInt(),0xFF42658E.toInt(),0xFFD5E8FF.toInt()),
            "Joker" to intArrayOf(0xFF210B35.toInt(),0xFF7527A8.toInt(),0xFFFF4FCB.toInt()),
            "Ghost" to intArrayOf(0xFF071A32.toInt(),0xFF245B83.toInt(),0xFFB6E5F2.toInt()),
            "Weapon" to intArrayOf(0xFF1B202B.toInt(),0xFF59616C.toInt(),0xFFC4CCD4.toInt()),
            "Army" to intArrayOf(0xFF18251B.toInt(),0xFF526A3B.toInt(),0xFFC5B77A.toInt())
        )
        groups.flatMap { (group, base) ->
            (1..50).map { n ->
                val hueShift = (n * 7) % 28 - 14
                val colors = base.map { color ->
                    val hsv = FloatArray(3)
                    Color.colorToHSV(color, hsv)
                    hsv[0] = (hsv[0] + hueShift + 360f) % 360f
                    hsv[1] = (hsv[1] * (0.82f + (n % 5) * 0.045f)).coerceIn(0.35f, 1f)
                    hsv[2] = (hsv[2] * (0.88f + (n % 4) * 0.04f)).coerceIn(0.35f, 1f)
                    Color.HSVToColor(hsv)
                }.toIntArray()
                Pack("$group • Design %02d".format(n), group, colors, "Unique $group wallpaper design")
            }
        }
    }
    private fun d(n:Int)=(n*resources.displayMetrics.density).toInt()
    private fun col()=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
    private fun txt(s:String,z:Float,c:Int=Color.WHITE,b:Boolean=false)=TextView(this).apply{text=s;textSize=z;setTextColor(c);if(b)setTypeface(null,android.graphics.Typeface.BOLD)}
    private fun shape(c:Int,r:Int=18)=GradientDrawable().apply{setColor(c);cornerRadius=d(r).toFloat()}
    private fun grad(colors:IntArray,r:Int=18)=GradientDrawable(GradientDrawable.Orientation.TL_BR,colors).apply{cornerRadius=d(r).toFloat()}
    private fun gap(h:Int)=View(this).apply{layoutParams=LinearLayout.LayoutParams(1,d(h))}
    private fun btn(s:String,action:()->Unit)=Button(this).apply{text=s;textSize=12f;isAllCaps=false;setTextColor(bg);background=shape(gold,14);setOnClickListener{action()}}
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=bg;window.navigationBarColor=bg;render()}
    private fun render(){
        val root=col().apply{setBackgroundColor(bg)}
        val scroll=ScrollView(this).apply{isFillViewport=true}
        val body=col().apply{setPadding(d(18),d(16),d(18),d(18))}
        body.addView(LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL
            addView(col().apply{addView(txt("AS THEME STUDIO",20f,gold,true));addView(txt("Make your phone feel like yours",11f,pale))},LinearLayout.LayoutParams(0,-2,1f))
            addView(txt("✦",30f,gold,true))})
        body.addView(gap(16))
        when(tab){"Home"->home(body);"Wallpapers"->wallpapers(body);"Widgets"->widgets(body);"Icons"->icons(body);else->themePacks(body)}
        scroll.addView(body);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));root.addView(nav());setContentView(root)
    }
    private fun heading(p:LinearLayout,s:String){p.addView(txt(s,18f,Color.WHITE,true));p.addView(gap(9))}
    private fun home(p:LinearLayout){
        val hero=col().apply{setPadding(d(18),d(18),d(18),d(18));background=grad(intArrayOf(0xFF162F58.toInt(),0xFF07152E.toInt(),0xFF4B285F.toInt()),24)}
        hero.addView(txt("YOUR PHONE,\nYOUR STYLE.",26f,Color.WHITE,true));hero.addView(gap(7));hero.addView(txt("Wallpapers, widgets and matching icons in one place.",12f,Color.WHITE));hero.addView(gap(12));hero.addView(btn("Explore theme packs  →"){tab="Themes";render()})
        p.addView(hero);p.addView(gap(18));heading(p,"Explore")
        val shortcuts=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
        listOf("Wallpapers" to "▧","Widgets" to "▦","Icons" to "◈","Themes" to "✦").forEach{(name,glyph)->
            val tile=col().apply{gravity=Gravity.CENTER;setPadding(d(5),d(12),d(5),d(12));background=shape(card,15);addView(txt(glyph,25f,gold,true));addView(txt(name,10f,Color.WHITE,true));setOnClickListener{tab=name;render()}}
            shortcuts.addView(tile,LinearLayout.LayoutParams(0,d(78),1f).apply{marginEnd=d(5)})
        };p.addView(shortcuts);p.addView(gap(18));heading(p,"Featured wallpapers");strip(p,packs.take(5))
    }
    private fun wallpapers(p:LinearLayout){
        p.addView(txt("Wallpapers",24f,Color.WHITE,true))
        p.addView(txt("One gallery • Search • Categories • Favourites",12f,pale))
        p.addView(gap(12))
        val search=EditText(this).apply {
            hint="Search wallpapers or categories"
            setHintTextColor(pale);setTextColor(Color.WHITE);textSize=14f
            setSingleLine(true);setPadding(d(14),d(11),d(14),d(11))
            background=shape(card,14);setText(wallpaperQuery)
            setOnEditorActionListener { _, _, _ -> wallpaperQuery=text.toString();render();true }
        }
        p.addView(search,LinearLayout.LayoutParams(-1,d(48)))
        p.addView(gap(10))
        val filters=HorizontalScrollView(this).apply{isHorizontalScrollBarEnabled=false}
        val chipRow=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
        categories.forEach { c ->
            val chip=txt(c,11f,if(c==category)bg else Color.WHITE,true).apply{
                setPadding(d(13),d(9),d(13),d(9));background=shape(if(c==category)gold else card,20)
                setOnClickListener{category=c;render()}
            }
            chipRow.addView(chip,LinearLayout.LayoutParams(-2,-2).apply{marginEnd=d(7)})
        }
        filters.addView(chipRow);p.addView(filters);p.addView(gap(8))
        p.addView(btn(if(favouritesOnly)"♥ Showing favourites" else "♡ Show favourites"){favouritesOnly=!favouritesOnly;render()},LinearLayout.LayoutParams(-1,d(40)))
        p.addView(gap(10))
        val grid=GridLayout(this).apply{columnCount=2}
        val favourites=prefs.getStringSet("favourites",emptySet())?:emptySet()
        val results=wallpaperLibrary.filter { pack ->
            (category=="All"||pack.group==category||(category=="Luxury Cars"&&pack.group=="Cars")||(category=="Super Bikes"&&pack.group=="Bikes")) &&
            (wallpaperQuery.isBlank()||pack.name.contains(wallpaperQuery,true)||pack.group.contains(wallpaperQuery,true)) &&
            (!favouritesOnly||favourites.contains(pack.name))
        }
        results.forEach { pack ->
            val item=col().apply{setPadding(d(6),d(6),d(6),d(9));background=shape(card,15)}
            item.addView(FrameLayout(this).apply{
                background=if(pack.group=="Joker") BitmapDrawable(resources,BitmapFactory.decodeResource(resources,R.drawable.joker_wallpaper)) else grad(pack.colors,13)
                addView(txt("✦",24f,Color.WHITE,true).apply{gravity=Gravity.TOP or Gravity.END;setPadding(d(9),d(7),d(9),d(7))})
            },LinearLayout.LayoutParams(-1,d(185)))
            item.addView(gap(6));item.addView(txt(pack.name,12f,Color.WHITE,true));item.addView(txt(pack.group,10f,pale));item.addView(gap(5))
            item.addView(btn("Preview"){preview(pack)},LinearLayout.LayoutParams(-1,d(39)))
            grid.addView(item,GridLayout.LayoutParams().apply{width=0;height=ViewGroup.LayoutParams.WRAP_CONTENT;columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);setMargins(d(4),d(4),d(4),d(8))})
        }
        p.addView(txt(results.size.toString()+" wallpapers",10f,pale))
        if(results.isEmpty())p.addView(txt("No wallpapers found. Try another search or category.",12f,pale))
        p.addView(grid)
        p.addView(gap(10))
        p.addView(btn("Choose photo from phone"){pickPhoto()},LinearLayout.LayoutParams(-1,d(46)))
    }
    private fun widgets(p:LinearLayout){
        p.addView(txt("Widgets",24f,Color.WHITE,true));p.addView(txt("Preview styles for your home screen.",12f,pale));p.addView(gap(13))
        listOf(Triple("Digital Clock","10:08","MON • DEC 29"),Triple("Battery","77%","POWER REMAINING"),Triple("Calendar","29","MONDAY"),Triple("Weather","28°","PARTLY CLOUDY"),Triple("Photo Frame","♡","YOUR PHOTO")).forEach{w->
            val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(d(12),d(12),d(12),d(12));background=shape(card,17)}
            r.addView(col().apply{gravity=Gravity.CENTER;setPadding(d(14),d(10),d(14),d(10));background=grad(intArrayOf(0xFF203C68.toInt(),0xFF101D39.toInt()),13);addView(txt(w.second,24f,gold,true));addView(txt(w.third,8f,Color.WHITE))},LinearLayout.LayoutParams(d(120),d(75)))
            r.addView(col().apply{setPadding(d(10),0,0,0);addView(txt(w.first,14f,Color.WHITE,true));addView(txt("Widget preview",10f,pale));addView(btn("Select"){prefs.edit().putString("widget_style",w.first).apply();Toast.makeText(this@MainActivity,"Saved widget preview style",Toast.LENGTH_SHORT).show()},LinearLayout.LayoutParams(-1,d(37)))},LinearLayout.LayoutParams(0,-2,1f))
            p.addView(r);p.addView(gap(9))
        }
        p.addView(txt("To add a widget: long-press an empty area on your phone Home screen, choose Widgets, then find AS Theme Studio.",11f,pale))
    }
    private fun icons(p:LinearLayout){
        p.addView(txt("Icon Studio",24f,Color.WHITE,true))
        p.addView(txt("Choose icon styles that match your wallpaper.",12f,pale))
        p.addView(gap(13))
        val styles=listOf(
            "Midnight Gold" to gold,"Neon Purple" to 0xFFFF4FCB.toInt(),
            "Blue Shadow" to 0xFF7DCBFF.toInt(),"Metallic Steel" to 0xFFC4CCD4.toInt(),
            "Tactical Green" to 0xFFC5D49A.toInt(),"Soft Pastel" to 0xFFFFB8D9.toInt(),
            "Glass Blue" to 0xFFD7EEFF.toInt(),"Rose Blossom" to 0xFFFFC6DA.toInt(),
            "Ocean Glow" to 0xFF9BE7F1.toInt(),"Forest Nature" to 0xFFB0D69A.toInt(),
            "Anime Pulse" to 0xFFFF8AC8.toInt(),"Gaming RGB" to 0xFF38D5D0.toInt(),
            "Luxury Gold" to 0xFFFFD875.toInt(),"Ghost Frost" to 0xFFB6E5F2.toInt(),
            "Joker Neon" to 0xFFFF4FCB.toInt(),"Clean Minimal" to 0xFFB9CBE4.toInt()
        )
        styles.forEach{(name,accent)->
            val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(d(12),d(12),d(12),d(12));background=shape(card,16)}
            listOf("☎","✉","◎","♫").forEach{glyph->
                r.addView(TextView(this).apply{text=glyph;textSize=19f;gravity=Gravity.CENTER;setTextColor(accent);background=shape(0xFF263D62.toInt(),12)},LinearLayout.LayoutParams(d(39),d(42)).apply{marginEnd=d(4)})
            }
            r.addView(col().apply{
                setPadding(d(8),0,0,0)
                addView(txt(name,12f,Color.WHITE,true))
                addView(txt("Matching wallpaper icon look",9f,pale))
                addView(btn(if(prefs.getString("icon_style","")==name)"Selected" else "Choose"){
                    prefs.edit().putString("icon_style",name).apply()
                    Toast.makeText(this@MainActivity,"$name selected",Toast.LENGTH_SHORT).show()
                    render()
                },LinearLayout.LayoutParams(-1,d(35)))
            },LinearLayout.LayoutParams(0,-2,1f))
            p.addView(r);p.addView(gap(8))
        }
        p.addView(txt("Note: these styles are currently in-app previews. Applying replacement icons to every installed app requires compatible launcher/icon-pack support and is a separate integration step.",11f,pale))
    }
    private fun themePacks(p:LinearLayout){
        p.addView(txt("Complete Theme Packs",24f,Color.WHITE,true));p.addView(txt("Wallpaper + widget style + matching icon look.",12f,pale));p.addView(gap(13))
        packs.forEach{pack->
            val cardView=col().apply{setPadding(d(10),d(10),d(10),d(10));background=shape(card,17)}
            val previewBox=col().apply{gravity=Gravity.CENTER;background=grad(pack.colors,13)}
            previewBox.addView(txt("10:08",31f,Color.WHITE,true));previewBox.addView(txt("MONDAY • 29 DEC",9f,Color.WHITE));previewBox.addView(gap(15));previewBox.addView(txt("☎     ✉     ◎     ♫",22f,gold,true))
            cardView.addView(previewBox,LinearLayout.LayoutParams(-1,d(145)));cardView.addView(gap(8))
            cardView.addView(txt(pack.name,14f,Color.WHITE,true));cardView.addView(txt(pack.group+" • Wallpaper + matching icons",10f,pale));cardView.addView(gap(6))
            cardView.addView(iconSampleRow(pack));cardView.addView(gap(7))
            cardView.addView(LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;addView(btn("Select full pack"){selectCompletePack(pack);preview(pack)},LinearLayout.LayoutParams(0,d(40),1f));addView(btn("Preview"){preview(pack)},LinearLayout.LayoutParams(0,d(40),1f).apply{marginStart=d(7)})})
            p.addView(cardView);p.addView(gap(10))
        }
    }
    private fun strip(p:LinearLayout,items:List<Pack>){
        val hs=HorizontalScrollView(this);val line=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
        items.forEach{pack->val v=col().apply{setPadding(d(6),d(6),d(6),d(7));background=shape(card,14);addView(View(this@MainActivity).apply{background=grad(pack.colors,12)},LinearLayout.LayoutParams(d(130),d(145)));addView(gap(5));addView(txt(pack.name,11f,Color.WHITE,true));setOnClickListener{preview(pack)}};line.addView(v,LinearLayout.LayoutParams(-2,-2).apply{marginEnd=d(8)})}
        hs.addView(line);p.addView(hs)
    }
    private fun matchingIconStyle(pack:Pack):Pair<String,Int>{
        return when(pack.group){
            "Girls","Flowers","Butterflies","Cute" -> "Soft Pastel" to 0xFFFFB8D9.toInt()
            "Boys","Gaming","Cars","Luxury Cars","Bikes","Super Bikes" -> "Neon Blue" to 0xFF5BD9F2.toInt()
            "Couple" -> "Rose Gold" to 0xFFFFC6A5.toInt()
            "Anime","Joker" -> "Anime Neon" to 0xFFFF4FCB.toInt()
            "Nature","Forest" -> "Nature Green" to 0xFFB0D69A.toInt()
            "Ocean" -> "Ocean Glass" to 0xFF9BE7F1.toInt()
            "Space","Fantasy" -> "Cosmic Violet" to 0xFFD2A7FF.toInt()
            "Ghost" -> "Frost Glass" to 0xFFB6E5F2.toInt()
            "Army","Weapon" -> "Metallic Steel" to 0xFFC4CCD4.toInt()
            else -> "Midnight Gold" to gold
        }
    }
    private fun iconSampleRow(pack:Pack):View{
        val accent=matchingIconStyle(pack).second
        return LinearLayout(this).apply{
            orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL
            listOf("☎","✉","◎","♫","▣").forEach{glyph->
                addView(TextView(this@MainActivity).apply{
                    text=glyph;textSize=19f;gravity=Gravity.CENTER;setTextColor(accent)
                    background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xFF263D62.toInt(),0xFF101D39.toInt())).apply{
                        cornerRadius=d(12).toFloat();setStroke(d(1),accent)
                    }
                },LinearLayout.LayoutParams(d(42),d(42)).apply{marginEnd=d(7)})
            }
        }
    }
    private fun selectCompletePack(pack:Pack){
        val style=matchingIconStyle(pack).first
        prefs.edit().putString("selected_theme_pack",pack.name).putString("icon_style",style).putString("widget_style",pack.name+" Clock").apply()
        Toast.makeText(this,pack.name+" theme and matching "+style+" icon style selected",Toast.LENGTH_LONG).show()
    }
    private fun nav():View{
        val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;setPadding(d(4),d(7),d(4),d(7));setBackgroundColor(card)}
        listOf("Home" to "⌂","Wallpapers" to "▧","Widgets" to "▦","Icons" to "◈","Themes" to "✦").forEach{(name,glyph)->
            val active=tab==name;val item=col().apply{gravity=Gravity.CENTER;addView(txt(glyph,20f,if(active)gold else pale,true));addView(txt(name,9f,if(active)gold else pale,active));setOnClickListener{tab=name;render()}}
            bar.addView(item,LinearLayout.LayoutParams(0,d(48),1f))
        };return bar
    }
    private fun preview(pack:Pack){
        val root=col().apply{setPadding(d(16),d(16),d(16),d(16));setBackgroundColor(bg)}
        root.addView(txt("Complete Theme Preview",23f,Color.WHITE,true));root.addView(gap(8))
        val screen=col().apply{gravity=Gravity.CENTER;background=if(pack.group=="Joker") BitmapDrawable(resources,BitmapFactory.decodeResource(resources,R.drawable.joker_wallpaper)) else grad(pack.colors,24);setPadding(d(14),d(12),d(14),d(12))}
        val status=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
        status.addView(txt("11:36",11f,Color.WHITE,true),LinearLayout.LayoutParams(0,-2,1f))
        status.addView(txt("◆  ▮▮  4G  ▰ 88%",10f,Color.WHITE,true))
        screen.addView(status,LinearLayout.LayoutParams(-1,-2))
        val center=col().apply{gravity=Gravity.CENTER}
        center.addView(txt("10:08",43f,Color.WHITE,true));center.addView(txt("MONDAY • 29 DEC",10f,Color.WHITE));center.addView(gap(28))
        center.addView(txt(pack.name.uppercase(),17f,Color.WHITE,true));center.addView(gap(18))
        center.addView(iconSampleRow(pack));center.addView(gap(12))
        center.addView(txt("Phone  •  Messages  •  Camera  •  Gallery",9f,Color.WHITE,true))
        screen.addView(center,LinearLayout.LayoutParams(-1,0,1f))
        val bottom=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER}
        bottom.addView(txt("●  ●  ●  ●",11f,Color.WHITE))
        screen.addView(bottom)
        root.addView(screen,LinearLayout.LayoutParams(-1,0,1f));root.addView(gap(10))
        root.addView(txt(pack.name,19f,gold,true));root.addView(txt(pack.group+" • "+pack.note,12f,pale))
        val iconStyle=matchingIconStyle(pack)
        root.addView(gap(9));root.addView(txt("MATCHING APP ICON STYLE",11f,gold,true))
        root.addView(txt(iconStyle.first,15f,Color.WHITE,true));root.addView(gap(6));root.addView(iconSampleRow(pack));root.addView(gap(10))
        root.addView(txt("SYSTEM-STYLE PREVIEW",11f,gold,true))
        root.addView(txt("Status bar • Battery • Signal • Wi-Fi • Clock • Date",10f,pale))
        root.addView(txt("These are visual previews. Android controls the real status bar icons and system UI; availability to theme them depends on your phone brand and launcher.",10f,pale));root.addView(gap(10))
        root.addView(btn("Select complete theme pack"){selectCompletePack(pack);Toast.makeText(this,"Theme, icon style and widget style saved",Toast.LENGTH_SHORT).show()},LinearLayout.LayoutParams(-1,d(45)));root.addView(gap(7))
        root.addView(btn("Apply wallpaper to Home screen"){apply(pack,WallpaperManager.FLAG_SYSTEM)},LinearLayout.LayoutParams(-1,d(45)));root.addView(gap(7))
        root.addView(btn("Apply wallpaper to Lock screen"){apply(pack,WallpaperManager.FLAG_LOCK)},LinearLayout.LayoutParams(-1,d(45)));root.addView(gap(7))
        root.addView(btn("Apply wallpaper to Both screens"){apply(pack,WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)},LinearLayout.LayoutParams(-1,d(45)));root.addView(gap(7))
        root.addView(btn(if((prefs.getStringSet("favourites",emptySet())?:emptySet()).contains(pack.name))"♥ Remove favourite" else "♡ Save favourite"){
            val saved=(prefs.getStringSet("favourites",emptySet())?:emptySet()).toMutableSet()
            if(!saved.add(pack.name))saved.remove(pack.name)
            prefs.edit().putStringSet("favourites",saved).apply()
            Toast.makeText(this,if(saved.contains(pack.name))"Saved favourite" else "Removed favourite",Toast.LENGTH_SHORT).show()
        },LinearLayout.LayoutParams(-1,d(45)));root.addView(gap(7));root.addView(btn("Back"){tab="Wallpapers";render()},LinearLayout.LayoutParams(-1,d(45)));setContentView(root)
    }
    private fun apply(pack:Pack,flag:Int){
        try{
            selectCompletePack(pack)
            val source=if(pack.group=="Joker") BitmapFactory.decodeResource(resources,R.drawable.joker_wallpaper) else {
                val generated=Bitmap.createBitmap(1080,1920,Bitmap.Config.ARGB_8888);val c=Canvas(generated);val paint=Paint(Paint.ANTI_ALIAS_FLAG)
                paint.shader=LinearGradient(0f,0f,1080f,1920f,pack.colors,null,Shader.TileMode.CLAMP);c.drawRect(0f,0f,1080f,1920f,paint);paint.shader=null;paint.color=0x55FFFFFF
                for(i in 0..56)c.drawCircle(((i*137)%1060+10).toFloat(),((i*239)%1900+10).toFloat(),if(i%4==0)4f else 2f,paint)
                generated
            }
            val manager=WallpaperManager.getInstance(this)
            val screenW=resources.displayMetrics.widthPixels.coerceAtLeast(720)
            val screenH=resources.displayMetrics.heightPixels.coerceAtLeast(1280)
            val targetW=maxOf(screenW,manager.desiredMinimumWidth.coerceAtLeast(screenW))
            val targetH=maxOf(screenH,manager.desiredMinimumHeight.coerceAtLeast(screenH))
            val targetRatio=targetW.toFloat()/targetH.toFloat()
            val sourceRatio=source.width.toFloat()/source.height.toFloat()
            val scaledW:Float
            val scaledH:Float
            if(sourceRatio>targetRatio){scaledH=targetH.toFloat();scaledW=scaledH*sourceRatio}
            else{scaledW=targetW.toFloat();scaledH=scaledW/sourceRatio}
            val scaled=Bitmap.createScaledBitmap(source,scaledW.toInt().coerceAtLeast(1),scaledH.toInt().coerceAtLeast(1),true)
            val output=Bitmap.createBitmap(targetW,targetH,Bitmap.Config.ARGB_8888)
            val canvas=Canvas(output)
            val left=(targetW-scaled.width)/2f
            val top=(targetH-scaled.height)/2f
            canvas.drawBitmap(scaled,left,top,Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG))
            manager.setBitmap(output,null,true,flag)
            if(scaled!==source)scaled.recycle()
            source.recycle()
            output.recycle()
            Toast.makeText(this,"Wallpaper fitted to your screen",Toast.LENGTH_SHORT).show()
        }catch(e:Exception){Toast.makeText(this,"Could not apply wallpaper: "+(e.localizedMessage?:"permission unavailable"),Toast.LENGTH_LONG).show()}
    }
    private fun pickPhoto(){startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{type="image/*";addCategory(Intent.CATEGORY_OPENABLE)},410)}
    @Deprecated("Deprecated Android callback retained for document picker")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==410&&resultCode==RESULT_OK){val uri:Uri=data?.data?:return;try{contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);val image=ImageView(this).apply{setImageURI(uri);scaleType=ImageView.ScaleType.CENTER_CROP};val root=col().apply{setPadding(d(16),d(16),d(16),d(16));setBackgroundColor(bg);addView(txt("Your Photo",22f,Color.WHITE,true));addView(image,LinearLayout.LayoutParams(-1,0,1f));addView(btn("Apply to Home screen"){try{WallpaperManager.getInstance(this@MainActivity).setStream(contentResolver.openInputStream(uri),null,true,WallpaperManager.FLAG_SYSTEM);Toast.makeText(this@MainActivity,"Photo applied",Toast.LENGTH_SHORT).show()}catch(_:Exception){Toast.makeText(this@MainActivity,"Unable to apply photo",Toast.LENGTH_SHORT).show()}},LinearLayout.LayoutParams(-1,d(45)));addView(gap(7));addView(btn("Back"){render()},LinearLayout.LayoutParams(-1,d(45)))};setContentView(root)}catch(_:Exception){Toast.makeText(this,"Could not open photo",Toast.LENGTH_SHORT).show()}}}
}