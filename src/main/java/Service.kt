package dev.limnop.quicktrans

import android.security.keystore.*
import android.util.Base64
import org.json.*
import java.net.*
import java.security.KeyStore
import javax.crypto.*
import javax.crypto.spec.GCMParameterSpec
import javax.net.ssl.HttpsURLConnection

object Vault {
    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        return store.getKey("api", null) as? SecretKey ?: KeyGenerator.getInstance("AES","AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder("api", KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes("GCM").setEncryptionPaddings("NoPadding").build())
        }.generateKey()
    }
    fun encrypt(value: String): String {
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE,key())
        return Base64.encodeToString(c.iv + c.doFinal(value.toByteArray()),Base64.NO_WRAP)
    }
    fun decrypt(value: String): String {
        if (value.isEmpty()) return ""
        val bytes = Base64.decode(value,Base64.NO_WRAP)
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE,key(),GCMParameterSpec(128,bytes,0,12))
        return c.doFinal(bytes.copyOfRange(12,bytes.size)).decodeToString()
    }
}

fun endpoint(base: String): URL {
    val uri = URI(base.trimEnd('/') + "/chat/completions")
    require(uri.scheme == "https" && uri.host != null && uri.userInfo == null && uri.query == null && uri.fragment == null)
    return uri.toURL()
}

class Request {
    @Volatile var connection: HttpsURLConnection? = null
    fun translate(base:String, model:String, secret:String, instruction:String, input:String):String {
        val body=TranslationProtocol.body(model,instruction,input)
        val http = endpoint(base).openConnection() as HttpsURLConnection
        connection = http
        try {
            if (Thread.interrupted()) error("cancel")
            http.instanceFollowRedirects = false
            http.connectTimeout = 8000
            http.readTimeout = 30000
            http.doOutput = true
            http.setRequestProperty("Authorization","Bearer "+Vault.decrypt(secret))
            http.setRequestProperty("Content-Type","application/json")
            http.outputStream.use { it.write(body.toByteArray()) }
            if (http.responseCode !in 200..299) error("HTTP "+http.responseCode)
            val envelope=JSONObject(http.inputStream.bufferedReader().use { it.readText() })
                .getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
            return TranslationProtocol.parse(envelope)
        } finally {
            http.disconnect()
            connection = null
        }
    }
}

fun listModels(base:String,token:String):List<String> {
    val http=URL(endpoint(base), "../models").openConnection() as HttpsURLConnection
    try {
        http.instanceFollowRedirects=false
        http.connectTimeout=6000
        http.readTimeout=10000
        if(token.isNotEmpty()) http.setRequestProperty("Authorization","Bearer "+token)
        if(http.responseCode !in 200..299) error("HTTP "+http.responseCode)
        val models=JSONObject(http.inputStream.bufferedReader().use { it.readText() }).getJSONArray("data")
        return (0 until models.length()).map { models.getJSONObject(it).getString("id") }
            .filter { it.isNotBlank() }.distinct().sorted().also { require(it.isNotEmpty()) }
    } finally {
        http.disconnect()
    }
}
