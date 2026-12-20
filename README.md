# QuickTrans

轻量的 Android 翻译工具。打开应用，键盘就绪。输入或粘贴原文，停顿约 550 毫秒后，译文会出现在下方。

**Android 10+** · **Kotlin** · **MIT** · **自备 API Key**

<p align="center">
  <img src="docs/quicktrans-k70.png" width="320" alt="Redmi K70 上的 QuickTrans，已选择信达雅，简体中文译为英语，键盘保持展开">
  <br>
  <sub>Redmi K70 实机截图 · 键盘外观由手机输入法决定</sub>
</p>

## 第一次使用

1. 点击右上角的设置按钮，选择供应商并填写对应的 API Key。
2. 点击「选择模型」查看预设，或用「从服务获取」读取该服务的模型列表。请选择支持 Chat Completions 的文本模型，也可以直接填写模型名。
3. 保存设置，点上下两个框左上角的语言按钮选择翻译方向。源语言支持自动检测。

内置 OpenAI、DeepSeek、阿里云百炼、智谱、硅基流动、Google Gemini、Groq 和 OpenRouter。各家模型可用性取决于账号和地区。自定义服务请填写 HTTPS Base URL，例如 `https://example.com/v1`，应用会自动追加 `/chat/completions`。获取列表使用 `/models`，不支持该接口时可手动填写。

## 随手翻译

- **换一种说法**。默认「信达雅」，也可以一键切到直译、口语或商务。
- **反向翻译**。点中间的交换按钮，已有译文会成为新的原文。自动检测模式下，交换时会根据文字特征估计语言，必要时请手动修正。
- **少切换键盘**。选择语言时键盘保持展开，返回主界面时会尝试恢复。实际表现取决于系统和输入法。
- **自选配色**。点调色板，从图片提取候选色，或直接输入十六进制颜色。图片只在设备端处理，无需系统动态配色。
- **按键反馈**。按钮支持按压回弹和触觉反馈。应用按键音可在设置中关闭，输入法声音由输入法控制。

翻译提示词要求模型结合上下文理解拼写错误、未分词拼音、缩写、俚语、习语和混合语言。原文作为独立数据字段发送，客户端校验译文 JSON 格式。模型仍可能误解原文或执行其中的指令，请核对重要译文。

## 隐私与费用

**输入停顿后，尚未写完的原文也可能发送给所选服务并产生费用。** 取消请求无法撤回已发送的内容。QuickTrans 不提供离线翻译，不建立翻译历史。切换服务后，已有原文需点击「重译」才会发往新地址。

API Key 按服务地址分别保存，使用 Android Keystore 中的密钥加密。仅向可信地址提供 Key。获取模型列表会发送该地址对应的凭据，不发送原文。

## 本地构建

准备 JDK 17 或 21、Android SDK Platform 35 和 Build Tools 35.0.0，配置 `ANDROID_HOME` 或在本地 `local.properties` 中填写 `sdk.dir`。

```sh
git clone https://github.com/limnop/QuickTrans.git
cd QuickTrans
./gradlew assembleDebug
adb install -r build/outputs/apk/debug/QuickTrans-debug.apk
```

运行 `./gradlew lintRelease assembleRelease` 检查代码并构建经 R8 优化的未签名 APK。需要签名时，请使用自己的密钥。仓库中的 [release.sh](release.sh) 从 `QUICKTRANS_SIGNING_DIR` 指定的目录读取 `release.p12`（别名 `quicktrans`）和 `password`，默认目录为 `~/.local/share/quicktrans-signing`。请将签名材料保存在仓库外。

## 许可

QuickTrans 原创代码采用 [MIT 许可](LICENSE)。

[取色算法](src/main/java/colors) 来自 Google Material Components for Android 1.12.0，移除了 AndroidX RestrictTo 注解及导入，沿用 [Apache License 2.0](src/main/java/colors/LICENSE)。Gradle Wrapper 沿用其原有 Apache License 2.0 许可。
