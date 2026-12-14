<template>
  <view class="pc-layout-wrapper" :class="layoutClass">
    <view class="pc-layout-container" :style="containerStyle">
      <slot></slot>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from "vue";
import { getPlatform } from "@/utils/platform";
// 定义类型（避免在 APP 环境下导入 responsive.ts 可能的问题）
type DeviceType = "mobile" | "tablet" | "desktop";

const deviceType = ref<DeviceType>("mobile");
const containerWidth = ref<number>(750);

// 安全检测是否为 H5 环境
function isH5Environment(): boolean {
  //   if (import.meta.env.VITE_IS_H5 !== "true") {
  //     return false;
  //   }
  if (getPlatform() !== "h5") {
    return false;
  }
  try {
    return (
      typeof window !== "undefined" && typeof window.innerWidth === "number"
    );
  } catch {
    return false;
  }
}

// 计算布局类名
const layoutClass = computed(() => {
  return `device-${deviceType.value}`;
});

// 计算容器样式
const containerStyle = computed(() => {
  if (deviceType.value === "mobile") {
    return {
      width: "100%",
      maxWidth: "100%",
    };
  }

  return {
    width: "100%",
    maxWidth: `${containerWidth.value}px`,
    margin: "0 auto",
  };
});

// 更新设备信息
const updateDeviceInfo = () => {
  if (!isH5Environment()) {
    deviceType.value = "mobile";
    containerWidth.value = 750;
    return;
  }

  try {
    const width = window.innerWidth;
    // 设备类型判断
    if (width < 768) {
      deviceType.value = "mobile";
    } else if (width < 1280) {
      deviceType.value = "tablet";
    } else {
      deviceType.value = "desktop";
    }
    // 容器宽度判断
    if (width < 768) {
      containerWidth.value = width;
    } else if (width < 1280) {
      containerWidth.value = 600;
    } else if (width < 1920) {
      containerWidth.value = 800;
    } else {
      containerWidth.value = 1000;
    }
  } catch {
    deviceType.value = "mobile";
    containerWidth.value = 750;
  }
};

let resizeHandler: (() => void) | null = null;

onMounted(() => {
  updateDeviceInfo();

  // 只在 H5 环境下监听窗口大小变化
  if (isH5Environment()) {
    try {
      resizeHandler = () => updateDeviceInfo();
      window.addEventListener("resize", resizeHandler);
    } catch {
      // 忽略错误
    }
  }
});

onUnmounted(() => {
  if (resizeHandler && isH5Environment()) {
    try {
      window.removeEventListener("resize", resizeHandler);
    } catch {
      // 忽略错误
    }
  }
});
</script>

<style lang="scss" scoped>
.pc-layout-wrapper {
  width: 100%;
  min-height: 100vh;
  background-color: #ffffff;

  /* #ifdef APP-PLUS || APP-HARMONY */
  height: 100%;
  /* #endif */

  // 移动端样式
  &.device-mobile {
    .pc-layout-container {
      padding: 0;
    }
  }

  // 平板样式
  &.device-tablet {
    background-color: #ffffff;

    .pc-layout-container {
      background-color: #ffffff;
      box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
      min-height: 100vh;
    }
  }

  // 桌面端样式
  &.device-desktop {
    background-color: #ffffff;

    .pc-layout-container {
      background-color: #ffffff;
      box-shadow: 0 0 30px rgba(0, 0, 0, 0.08);
      min-height: 100vh;
      border-radius: 0;
    }
  }
}

.pc-layout-container {
  position: relative;
  transition: max-width 0.3s ease;

  /* #ifdef APP-PLUS || APP-HARMONY */
  height: 100%;
  /* #endif */
}

/* H5 特殊处理 */
// #ifdef H5
@media screen and (min-width: 768px) {
  .pc-layout-wrapper {
    padding: 0;
  }
}

@media screen and (min-width: 1024px) {
  .pc-layout-wrapper {
    padding: 0;
  }
}
// #endif
</style>
