package dev.limnop.quicktrans

data class Provider(val name:String,val base:String,val model:String)

val providers=listOf(
    Provider("OpenAI","https://api.openai.com/v1","gpt-4o-mini"),
    Provider("DeepSeek","https://api.deepseek.com/v1","deepseek-flash"),
    Provider("阿里云百炼 · Qwen","https://dashscope.aliyuncs.com/compatible-mode/v1","qwen-plus"),
    Provider("智谱 · GLM","https://open.bigmodel.cn/api/paas/v4","glm-4.5-flash"),
    Provider("硅基流动 · SiliconFlow","https://api.siliconflow.cn/v1","Qwen/Qwen3.6-27B"),
    Provider("Google Gemini","https://generativelanguage.googleapis.com/v1beta/openai","gemini-helium"),
    Provider("Groq","https://api.groq.com/openai/v1","llama-3.3-70b-versatile"),
    Provider("OpenRouter","https://openrouter.ai/api/v1","openai/gpt-4o-mini")
)

fun suggestions(base:String):List<String> {
    val provider=providers.find { it.base==base } ?: return emptyList()
    val others=when(provider.name) {
        "OpenAI" -> listOf("gpt-4.1-mini","gpt-4.1-nano","gpt-4o")
        "DeepSeek" -> listOf("deepseek-v4-flash","deepseek-v4-pro")
        "Google Gemini" -> listOf("gemini-4-neon","gemini-4-hydrogen")
        "Groq" -> listOf("llama-3.1-8b-instant","openai/gpt-oss-20b")
        "OpenRouter" -> listOf("openai/gpt-4.1-mini","openrouter/auto")
        else -> when(provider.model) {
            "qwen-plus" -> listOf("qwen-turbo","qwen-flash","qwen-max")
            "glm-4.5-flash" -> listOf("glm-4.5","glm-4.6","glm-4.7")
            else -> listOf("Qwen/Qwen3-8B","deepseek-ai/DeepSeek-V3.2")
        }
    }
    return listOf(provider.model)+others
}
