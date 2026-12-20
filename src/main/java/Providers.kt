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
