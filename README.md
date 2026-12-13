<div align="center">

<h1>Luno</h1>

<img src="app/src/main/res/drawable/logo.png" width="128" height="128" alt="Luno Logo" />

<p><strong>你的音乐，你的宇宙 · Your Music, Your Universe</strong></p>
<p>在安卓上能用到的最像 Apple Music 的多音源音乐客户端</p>

[https://img.shields.io/badge/Android-12%2B-3DDC84?style=flat-square&logo=android&logoColor=white]
[https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white]
[https://img.shields.io/badge/Design-Apple%20Music%20%2F%20iOS%2027-000000?style=flat-square&logo=apple&logoColor=white]
[https://img.shields.io/badge/License-GPLv3-orange?style=flat-square]

</div>

---

## 软件界面预览

<div align="center">
<table>
  <tr>
    <td align="center"><b>全屏播放页</b></td>
    <td align="center"><b>逐字歌词与快捷控制</b></td>
    <td align="center"><b>AirPlay 液态玻璃弹窗</b></td>
    <td align="center"><b>播放队列</b></td>
    <td align="center"><b>首页推荐</b></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/player.jpg" width="160" alt="全屏播放页" /></td>
    <td><img src="docs/screenshots/lyrics.jpg" width="160" alt="逐字歌词与快捷控制" /></td>
    <td><img src="docs/screenshots/airplay.jpg" width="160" alt="AirPlay 液态玻璃弹窗" /></td>
    <td><img src="docs/screenshots/queue.jpg" width="160" alt="播放队列" /></td>
    <td><img src="docs/screenshots/home.jpg" width="160" alt="首页推荐" /></td>
  </tr>
  <tr>
    <td align="center"><b>发现页</b></td>
    <td align="center"><b>媒体库与歌曲</b></td>
    <td align="center"><b>设置中心</b></td>
    <td align="center"><b>播放页外观</b></td>
    <td align="center"><b>歌词显示设置</b></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/discover.jpg" width="160" alt="发现页" /></td>
    <td><img src="docs/screenshots/library.jpg" width="160" alt="媒体库与歌曲" /></td>
    <td><img src="docs/screenshots/settings.jpg" width="160" alt="设置中心" /></td>
    <td><img src="docs/screenshots/player_settings.jpg" width="160" alt="播放页外观" /></td>
    <td><img src="docs/screenshots/lyrics_settings.jpg" width="160" alt="歌词显示设置" /></td>
  </tr>
</table>
</div>

---

## 项目简介

**Luno** 是基于 [MeiloX](https://github.com/MeiloX/MeiloX) 与 [Mei](https://github.com/ljyh223/Mei) 深度定制打造的 Android 音乐客户端，使用 Jetpack Compose 构建，致力于在 Android 设备上还原 **iOS 27 级 Apple Music 的视觉质感、物理动效与沉浸式听歌体验**。

### 项目特色

- **安卓上最像 Apple Music 的应用**：从全屏播放页间距、字体字重、流体动态背景到底部控制栏，1:1 还原 Apple Music 的交互细节与呼吸感；
- **iOS 27 Liquid Glass 液态玻璃交互**：歌词翻译菜单、AirPlay 输出弹窗与快捷控制按钮均采用原生毛玻璃与玻璃描边质感，展开收起丝滑跟手；
- **Luno 专属精细化体验**：
  - 实时 **人声分离（唱歌/伴奏调节）**，歌词页长按话筒即可上下滑动无级调节，低延迟音频管线即时响应；
  - **AirPlay 输出弹窗**，点击图标触发同步水波纹脉冲，弹窗居中从图标上方同步绽放；
  - **无卡顿淡出暂停**与**独立状态栏防跳动**适配，切换与暂停自然顺滑；
- **多音源与插件生态**：默认内置可移除音源，支持拓展多种自定义音源并按优先级自动切换。

---

## 功能概览

- **Apple Music 风格播放器**：1:1 全屏播放器、迷你播放器（Mini Player）、动态专辑流体背景与桌面悬浮歌词；
- **高还原逐字歌词**：支持逐字卡拉 OK 动效、长音发光、逐字上浮、非焦点模糊、翻译与音译/罗马音显示；
- **完整音源协议与账号体系**：支持 Cookie / Mobile 协议登录、账号信息与歌单同步；
- **曲库与发现**：支持搜索歌曲/专辑/歌手/歌单、专辑详情、歌手主页、每日推荐与私人 FM；
- **播放管理**：播放队列、随机/循环播放、定时停止、播放历史、喜欢列表、歌单管理与本地收藏；
- **外观与个性化**：浅色/深色主题、液态玻璃界面风格、自定义歌词排版与字体效果；
- **插件市场与多音源**：支持安装第三方扩展音源并按用户顺序自动切换播放源。

---

## 歌词共享

已接入 **Lyricon Provider**、**SuperLyricApi** 与 **ColorOS Live Lyrics Bridge** 接口，用于向系统状态栏或外部组件共享歌词、逐字时间轴、翻译及播放状态。

可在「**设置 → 歌词设置 → 歌词共享**」中开关控制。

---

## 开源致谢

Luno 的界面、歌词和底层能力基于并受以下开源项目启发，感谢所有贡献者：

- [MeiloX](https://github.com/MeiloX/MeiloX)：Luno 核心上游项目与 iOS 风格架构基础；
- [Mei](https://github.com/ljyh223/Mei)：上游 Android 项目与基础音乐能力；
- [MeloX](https://github.com/youshen2/MeloX)：iOS 版参考实现与产品方向；
- [Glasmio](https://github.com/NEORUAA/Glasmio)：高质量的 iOS 液态玻璃动画与界面库；
- [amll-ttml-db](https://github.com/Steve-xmh/amll-ttml-db)：高质量逐字歌词数据；
- [accompanist-lyrics-ui](https://github.com/6xingyv/accompanist-lyrics-ui)：歌词模型与逐字渲染组件；
- Lyricon / SuperLyricApi：系统歌词共享 Provider SDK。

---

## 免责声明

1. **非官方项目**：Luno 为个人学习与技术交流性质的开源定制项目，与 Apple Inc.（Apple Music）及任何第三方音乐平台均无任何隶属、授权或合作关系。
2. **版权说明**：本软件本身不存储、不提供亦不分发任何音频或歌词版权内容，所有音乐资源及元数据均来自用户自行配置的音源或第三方接口，其版权归各自权利人所有。
3. **合规使用**：请勿将本项目用于任何商业用途或违反当地法律法规的场景；如有侵权或版权争议，请立即停止使用并联系删除相关内容。
