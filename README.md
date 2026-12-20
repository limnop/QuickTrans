# QuickTrans

Kotlin 原生 Android 翻译工具，Android 10 起可用。使用 JDK 17 或 21 和 Android SDK 35，运行 `./gradlew assembleDebug`。

在设置中选择服务或填写 HTTPS Base URL、模型名和 Key。应用会在地址后追加 `/chat/completions`。请按服务商实际提供的模型修改预设。更换地址需要重新填写 Key。

输入停顿 550 ms 后会向所选服务发送原文，可能包含尚未写完的内容。取消请求无法撤回已发出的数据。应用不保存翻译历史。自动检测由服务端模型完成，交换时按文字特征估计原语言，多种语言共用文字时建议手动指定。
