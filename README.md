# QuickTrans

Kotlin 原生 Android 翻译工具，Android 10 起可用。使用 JDK 17 或 21 和 Android SDK 35，运行 `./gradlew assembleDebug`。

在设置中选择服务或填写 HTTPS Base URL、模型名和 Key。应用会在地址后追加 `/chat/completions`。请按服务商实际提供的模型修改预设。更换地址需要重新填写 Key。

输入停顿 550 ms 后会向所选服务发送原文，可能包含尚未写完的内容。取消请求无法撤回已发出的数据。应用不保存翻译历史。自动检测由服务端模型完成，交换时按文字特征估计原语言，多种语言共用文字时建议手动指定。

右上角调色板支持六种预设、#RRGGBB 和图片取色。图片通过系统文件选择器读取，在本机缩小后用 Celebi 量化、Score 排序，再用 HCT 生成色阶。无需系统动态配色。src/main/java/colors 下的算法源自 Google Material Components Android 1.12.0，移除了 AndroidX RestrictTo 注解及其导入，许可证见该目录 LICENSE。

翻译协议将原文序列化为单独的 JSON 数据记录。模型需仅返回带 translation 字符串字段的 JSON 对象。客户端拒绝格式异常的结果，无法自动判断字段内容是否忠实。模拟器测试位于 src/androidTest。

0.3 提供八个 Chat Completions 预设。每个 Base URL 分别保存模型名和加密后的 Key。切换服务后，已输入的内容需要点重译才会发送到新地址。自定义地址请完整填写至版本路径。按键音仅用于应用按钮，可在设置内关闭，使用媒体音量，静音和振动模式下不播放。

0.4 可以从建议列表选择模型，或点「从服务获取」向当前 HTTPS Base URL 的 /models 接口请求列表。请求使用该地址对应的 Key，不发送原文。服务返回的列表可能包含非对话模型，请选择支持 Chat Completions 的模型。
