# 数签签 Android

`数签签` 是一个用于串串店结算辅助的 Android 原生 App。店员可以通过拍照或上传图片识别签签数量，人工修正结果后进入结算页，自动计算账单金额并保存历史记录。

## 当前版本

- Android 原生：`Kotlin + Gradle`
- UI：`Jetpack Compose`
- 架构：`MVVM`
- 本地存储：`Room`
- 相机：`CameraX`
- 识别接口：阿里云百炼 `qwen-vl-plus-latest`
- 识别仓库抽象：`RecognitionRepository`

## 已实现功能

- 首页入口
  - 开始计数
  - 历史记录
  - 价格设置
  - 使用说明
- 拍照识别
  - 相机拍照
  - 相册上传
  - 拍照后预览与重拍
- 识别结果
  - 展示系统识别数量
  - 支持 `+1 / -1 / +5 / -5`
  - 支持直接输入最终数量
- 结算页
  - 默认单签价格
  - 附加费用
  - 优惠金额
  - 自动计算总金额
- 历史记录
  - 保存图片、识别数量、最终数量、单价、附加费用、优惠、总金额
  - 支持删除

## 结算逻辑

总金额计算公式：

```text
总金额 = 签签数量 × 单签价格 + 附加费用 - 优惠金额
```

## 项目结构

```text
app/src/main/java/com/qianqian/counter/
  data/         数据层、Room、Repository
  domain/       抽象接口
  ui/           Compose 页面、导航、ViewModel
```

## 本地运行

### 环境要求

- JDK 17
- Android SDK 34
- Android Studio / Gradle

### 构建 Debug APK

```bash
./gradlew assembleDebug
```

APK 输出路径：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 识别接口配置

项目使用 `local.properties` 注入识别配置，不把配置写进仓库。

示例：

```properties
sdk.dir=/Users/yourname/Library/Android/sdk
recognition.apiBaseUrl=https://dashscope.aliyuncs.com/compatible-mode/v1
recognition.apiKey=YOUR_API_KEY
recognition.model=qwen-vl-plus-latest
```

如果未配置识别接口，App 会自动退回 `FakeRecognitionRepository`，用于本地演示。

## 当前限制

- 目前只识别签签总数
- 不区分颜色、类型、长度
- 不包含支付、小票打印、账号体系、云同步
- 识别结果仍需人工确认后再结算

## 后续方向

- 图片质量检测
- 识别提示词优化
- 账单分享/截图
- 多种签签分类计价
- iOS 版本
