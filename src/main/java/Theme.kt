package dev.limnop.quicktrans

import android.content.ContentResolver
import android.graphics.*
import android.net.Uri
import com.google.android.material.color.utilities.*

class ThemeColors(seed:Int) {
    private val source=Hct.fromInt(seed)
    private fun tone(chroma:Double, light:Int)=Hct.from(source.hue,chroma,light.toDouble()).toInt()
    private val strength=source.chroma.coerceAtMost(72.0)
    val primary=tone(strength,40)
    val ink=tone(strength*.32,15)
    val muted=tone(strength*.32,44)
    val surface=tone(strength*.22,97)
    val soft=tone(strength*.38,92)
    val accent=tone(strength*.62,86)
}

fun imageColors(resolver:ContentResolver, uri:Uri):List<Int> {
    val bitmap=ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver,uri)) { decoder, info, _ ->
        val scale=128.0/maxOf(info.size.width,info.size.height)
        decoder.setTargetSize(maxOf(1,(info.size.width*scale).toInt()),maxOf(1,(info.size.height*scale).toInt()))
        decoder.allocator=ImageDecoder.ALLOCATOR_SOFTWARE
        decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
    }
    val pixels=IntArray(bitmap.width*bitmap.height)
    bitmap.getPixels(pixels,0,bitmap.width,0,0,bitmap.width,bitmap.height)
    val opaque=pixels.filter { Color.alpha(it)==255 }.toIntArray()
    require(opaque.isNotEmpty())
    val colors=QuantizerCelebi.quantize(opaque,64)
    return Score.score(colors,5,colors.maxBy { it.value }.key,true)
}
