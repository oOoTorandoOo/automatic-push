## 项目介绍

交易系统前端页面

## 启动部署

### 环境准备

- 安装 Node

  版本：v18

- 开发工具

  推荐 VSCode

- 必装插件

  VSCode 插件市场搜索并安装 Volar, 且一定要禁用 Vetur，不然代码会出现组件使用了但编译器还报组件未使用的警告信息，另外尤大也在 Vue3 生态话题说过 Volar 将会替代 Vetur 作为 Vue 的官方插件。

### 项目启动

0. 切换为 node v16 版本，nvm use 18
1. npm install
2. npm run dev:h5
3. 浏览器访问 http://localhost:8090/mobile

### 项目部署

- 本地打包

  ```
  npm run build:prod
  ```

  生成的静态文件位于项目根目录 dist 文件夹下

- nginx.cofig 配置

  ```
  server {
      listen     80;
      server_name  localhost;

      location / {
          root /usr/share/nginx/html/web;
          index index.html index.htm;
      }

      # 代理转发请求至网关，prod-api标识解决跨域问题
      location /prod-api/ {
          proxy_set_header X-Real-IP $remote_addr;
          proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
          proxy_pass http://api.youlai.tech/;
      }
  }

  ```

使用 icon
下载样式包
copy 文件 iconfont.ttf 和 iconfont.css 到 /static/iconfont 目录
修改 iconfont.css 文件头部内容：
@font-face {
font-family: "iconfont";
src: url('/static/iconfont/iconfont.ttf') format('truetype');
}

为什么要把源文件下载下来呢？
因为使用在线链接的时候，app 模拟器无法使用，打包 app 时无法使用

在微信小程序端运行后，再通过 h5 运行，报错：
error when starting dev server:
14:43:00.142 Error:  
14:43:00.150 You installed esbuild for another platform than the one you're currently using.  
14:43:00.150 This won't work because esbuild is written with native code and needs to  
14:43:00.162 install a platform-specific binary executable.  
14:43:00.170 Specifically the "@esbuild/darwin-arm64" package is present but this platform  
14:43:00.171 needs the "@esbuild/darwin-x64" package instead. People often get into this  
14:43:00.179 situation by installing esbuild with npm running inside of Rosetta 2 and then  
14:43:00.179 trying to use it with node running outside of Rosetta 2, or vice versa (Rosetta  
14:43:00.187 2 is Apple's on-the-fly x86_64-to-arm64 translation service).

解决：https://ask.dcloud.net.cn/question/145281
先删除 node_modules 目录和 package-lock.json 文件
rm -rf node_modules package-lock.json
再 npm install
然后再运行

如果以上方法还不行：
1、npm install -D @esbuild/darwin-arm64
2、拷贝 darwin-arm64 目录为 darwin-x64
cp ./node_modules/@esbuild/darwin-arm64 ./node_modules/@esbuild/darwin-x64

删除已经安装的@esbuild
修改 package.json 中@esbuild/darwin-arm64 版本为 0.17.19，npm install 安装后再次拷贝为 darwin-x64
HBuilderX 正常运行项目。

系统加载问题，可以统一样式，为了兼容各端，使用 iconfont 方式：

<!-- 加载状态 -->
<view class="loading-state" v-if="isLoading">
    <text class="iconfont icon-icon- loading-icon"></text>
    <text>加载中...</text>
</view>

/_ 加载图标样式 _/
.loading-icon {
font-size: 32rpx;
color: #f5b21b;
animation: rotate 2s linear infinite;
}

// 旋转动画
@keyframes rotate {
from {
transform: rotate(0deg);
}
to {
transform: rotate(360deg);
}
}

## PC 端适配

本项目已支持 PC 端自适应布局，在浏览器中访问时会自动居中显示，提供更好的视觉体验。

### 特性

- ✅ 自动检测设备类型（移动端/平板/桌面端）
- ✅ 响应式布局，自适应不同屏幕尺寸
- ✅ PC 端内容居中，限制最大宽度
- ✅ 不影响小程序和 APP 端使用
- ✅ 支持实时窗口大小变化

### 快速开始

查看详细文档：

- [PC 端适配使用指南](./PC_ADAPTATION_GUIDE.md)
- [PC 端适配完成总结](./PC_ADAPTATION_SUMMARY.md)
- [页面模板示例](./src/pages/demo-pc-layout.vue.template)

### 在新页面中使用

```vue
<template>
  <pc-layout>
    <view class="your-page" :class="containerClass">
      <!-- 页面内容 -->
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import PCLayout from '@/components/pc-layout/pc-layout.vue';
import { useLayout } from '@/composables/useLayout';

const { containerClass } = useLayout();
</script>

<style lang="scss" scoped>
.your-page {
  padding: 20rpx;

  // PC 端适配
  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      padding: 16px;
      // 其他 PC 端样式
    }
  }
  // #endif
}
</style>
```

### 响应式断点

- **Mobile**: < 768px（全宽显示）
- **Tablet**: 768px - 1024px（限宽 480px）
- **Desktop**: 1024px - 1280px（限宽 520px）
- **Wide**: ≥ 1920px（限宽 580px）

> 注：PC 端使用较窄的容器宽度（480-580px），保持移动端紧凑的设计风格，增加两边留白，避免内容过度拉伸。

## 联系信息
