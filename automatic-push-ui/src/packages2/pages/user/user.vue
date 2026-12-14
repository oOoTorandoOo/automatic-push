<template>
  <pc-layout>
    <view class="user-page" :class="containerClass">
      <!-- 用户信息头部 -->
      <view class="user-header">
        <view class="user-profile">
          <image
            v-if="userInfo.avatar"
            :src="userInfo.avatar"
            class="user-avatar"
            mode="aspectFill"
          />
          <image
            v-else
            :src="'/static/images/icon/icon_unlogin2.png'"
            class="user-avatar"
            mode="aspectFill"
          />
          <!-- 如果是username，则脱敏显示 -->
          <view class="user-details">
            <text class="username">{{
              userInfo?.nickname ||
              userInfo?.username?.replace(/(.{3}).*(.{4})/, "$1****$2") ||
              "未登录"
            }}</text>
            <view class="user-meta">
              <text class="user-id">ID: {{ userInfo?.id }}</text>
              <text class="level-badge" :class="getLevelClass()">
                {{ getLevelText() || "普通用户" }}
              </text>
            </view>
            <text
              class="member-expire"
              v-if="userInfo?.memberExpireTime && isVip"
            >
              会员到期：{{ formatDate(userInfo.memberExpireTime) }}
            </text>
          </view>
          <view class="settings-btn" @click="goToSettings">
            <text
              class="iconfont icon-a-shezhi-shucaidanshezhi settings-icon"
            ></text>
          </view>
        </view>

        <!-- 数据统计 -->
        <view class="stats-grid" v-if="!isAuditMode">
          <view
            class="stat-card"
            @click="goToPosition()"
            v-if="userInfo?.id === 1"
          >
            <text class="stat-number">{{
              userInfo.isAutoTrade == 1 ? userStats.positionCnt || 0 : 0
            }}</text>
            <text class="stat-label">持仓数量</text>
          </view>
          <view
            v-else
            class="stat-card"
            @click="goToPage('/packages/pages/contract/list?type=user')"
          >
            <text class="stat-number">{{
              userStats.userSubscribeCnt || 0
            }}</text>
            <text class="stat-label">订阅数量</text>
          </view>

          <view class="stat-card" @click="goToPage('/pages/order/index')">
            <text class="stat-number">{{ userStats.orderCnt || 0 }}</text>
            <text class="stat-label">今日订单</text>
          </view>
          <view
            class="stat-card"
            @click="goToPage('/packages2/pages/user/my_strategy')"
          >
            <text class="stat-number">{{ userStats.strategyCnt || 0 }}</text>
            <text class="stat-label">策略数量</text>
          </view>
          <view
            class="stat-card"
            @click="goToPage('/packages/pages/signal/list')"
          >
            <text class="stat-number">{{ userStats.signalCnt || 0 }}</text>
            <text class="stat-label">今日信号</text>
          </view>
        </view>
      </view>

      <!-- 快捷操作 -->
      <view class="quick-actions">
        <text class="section-title">快捷操作</text>
        <view class="actions-grid">
          <view
            v-if="!isAuditMode"
            class="action-card"
            @click="goToPage('/packages/pages/contract/list')"
          >
            <text class="iconfont icon-heyue action-icon"></text>
            <text class="action-text">热门合约</text>
          </view>
          <view
            v-else
            class="action-card"
            @click="goToPage('/packages2/pages/article/ArticleList')"
          >
            <text class="iconfont icon-fenxi action-icon"></text>
            <text class="action-text">学习资料</text>
          </view>
          <view
            class="action-card"
            @click="redirectToPage('/pages/strategy/index')"
          >
            <text
              class="iconfont icon-a-04_lianghuayingyongcelvecangkuwodecelve action-icon"
            ></text>
            <text class="action-text">策略中心</text>
          </view>
          <view
            v-if="!isAuditMode"
            class="action-card"
            @click="goToPage('/packages2/pages/user/messages')"
          >
            <text class="iconfont icon-tixing2 action-icon"></text>
            <text class="action-text">信号通知</text>
            <text class="notification-badge" v-if="notifyBadgeCnt > 0">
              {{ notifyBadgeText }}
            </text>
          </view>
          <view
            v-else
            class="action-card"
            @click="goToPage('/packages2/pages/user/messages')"
          >
            <text class="iconfont icon-tixing2 action-icon"></text>
            <text class="action-text">消息通知</text>
            <text class="notification-badge" v-if="notifyBadgeCnt > 0">
              {{ notifyBadgeText }}
            </text>
          </view>

          <view
            v-if="!isAuditMode"
            class="action-card"
            @click="goToReportSubscribe()"
          >
            <text class="iconfont icon-dingdan action-icon"></text>
            <text class="action-text">行情报告</text>
          </view>
          <view
            v-else
            class="action-card"
            @click="goToPage('/packages2/pages/article/ArticleList?cid=1')"
          >
            <text class="iconfont icon-dingdan action-icon"></text>
            <text class="action-text">新闻资讯</text>
          </view>
        </view>
      </view>

      <!-- 会员推广 专业会员不显示 -->
      <view
        v-if="userInfo.memberType != 2"
        class="membership-promo"
        :class="{ 'is-member': isVip }"
        @click="goToMembership"
      >
        <view class="promo-content" v-if="userInfo.memberType != 2">
          <view class="promo-left">
            <text class="iconfont icon-huiyuanshengji1 promo-icon"></text>
            <view class="promo-info">
              <text class="promo-title">
                {{ getPromoTitle() }}
              </text>
              <text class="promo-desc">
                {{ getPromoDesc() }}
              </text>
            </view>
          </view>
          <view class="promo-btn">
            <text>{{ isVip ? "升级会员" : "立即开通" }}</text>
            <text class="iconfont icon-jiantou"></text>
          </view>
        </view>

        <!-- 会员专属权益预览 -->
        <!-- <view class="benefits-preview" v-if="isVip">
        <view class="benefit-tag">
          <text class="iconfont icon-duihao2"></text>
          <text>策略订阅 {{ getMemberLimit("strategiesCount") }}</text>
        </view>
        <view class="benefit-tag">
          <text class="iconfont icon-duihao2"></text>
          <text>每日信号 {{ getMemberLimit("signalsPerDay") }}</text>
        </view>
        <view class="benefit-tag">
          <text class="iconfont icon-duihao2"></text>
          <text>专属服务</text>
        </view>
      </view> -->
      </view>

      <!-- 交易管理 -->
      <view class="section-card">
        <text class="section-title">交易管理</text>
        <view class="menu-list">
          <view
            class="menu-item"
            v-if="!isAuditMode"
            @click="goToPage('/packages2/pages/account/index')"
          >
            <view class="menu-left">
              <text
                class="iconfont icon-ic_jieqingshouxufeibeifen menu-icon"
              ></text>
              <text class="menu-text">我的账户</text>
            </view>
            <text class="iconfont icon-jiantou menu-arrow"></text>
          </view>
          <view
            class="menu-item"
            @click="goToPosition()"
            v-if="userInfo?.id == 1"
          >
            <view class="menu-left">
              <text class="iconfont icon-qihuochengjiao menu-icon"></text>
              <text class="menu-text">我的持仓</text>
            </view>
            <text class="iconfont icon-jiantou menu-arrow"></text>
          </view>
          <view
            class="menu-item"
            @click="goToPage('/packages/pages/signal/list')"
          >
            <view class="menu-left">
              <text class="iconfont icon-chicang1 menu-icon"></text>
              <text class="menu-text">我的信号</text>
            </view>
            <text class="iconfont icon-jiantou menu-arrow"></text>
          </view>
          <view class="menu-item" @click="goToPage('/pages/order/index')">
            <view class="menu-left">
              <text class="iconfont icon-dingdan1 menu-icon"></text>
              <text class="menu-text">我的订单</text>
            </view>
            <text class="iconfont icon-jiantou menu-arrow"></text>
          </view>
          <view
            class="menu-item"
            @click="goToPage('/packages2/pages/user/my_strategy')"
          >
            <view class="menu-left">
              <text class="iconfont icon-jiaoyicelve menu-icon"></text>
              <text class="menu-text">我的策略</text>
            </view>
            <text class="iconfont icon-jiantou menu-arrow"></text>
          </view>

          <view
            class="menu-item"
            v-if="!isAuditMode"
            @click="goToPage('/packages/pages/contract/list?type=user')"
          >
            <view class="menu-left">
              <text class="iconfont icon-wodedingyue2 menu-icon"></text>
              <text class="menu-text">我的订阅</text>
            </view>
            <text class="iconfont icon-jiantou menu-arrow"></text>
          </view>

          <view
            class="menu-item"
            v-if="!isAuditMode"
            @click="goToPage('/pages/order/review')"
          >
            <view class="menu-left">
              <text class="iconfont icon-peizhicelve menu-icon"></text>
              <text class="menu-text">我的复盘</text>
            </view>
            <text class="iconfont icon-jiantou menu-arrow"></text>
          </view>
        </view>
      </view>

      <!-- 内容管理 -->
      <!-- <view class="section-card">
      <text class="section-title">内容管理</text>
      <view class="menu-list">
        <view class="menu-item" @click="goToPage('favorites')">
          <view class="menu-left">
            <text class="iconfont icon-wode-wodeshoucang menu-icon"></text>
            <text class="menu-text">我的收藏</text>
          </view>
          <text class="iconfont icon-jiantou menu-arrow"></text>
        </view>
        <view class="menu-item" @click="goToPage('reading-history')">
          <view class="menu-left">
            <text class="iconfont icon-lishi menu-icon"></text>
            <text class="menu-text">阅读记录</text>
          </view>
          <text class="iconfont icon-jiantou menu-arrow"></text>
        </view>
        <view class="menu-item" @click="goToPage('help-center')">
          <view class="menu-left">
            <text class="iconfont icon-bangzhu menu-icon"></text>
            <text class="menu-text">帮助中心</text>
          </view>
          <text class="iconfont icon-jiantou menu-arrow"></text>
        </view>
      </view>
    </view> -->

      <!-- 非会员升级提示 -->
      <!-- 会员权益 - 仅会员显示 -->
      <!-- <view class="vip-section" v-if="isVip" @click="goToPage('none')">
      <view class="vip-header">
        <text class="iconfont icon-huiyuanshengji vip-icon"></text>
        <view class="vip-info">
          <text class="vip-title">会员专属权益</text>
          <text class="vip-desc">享受更多专业服务</text>
        </view>
        <text class="iconfont icon-jiantou vip-arrow"></text>
      </view>
      <view class="vip-benefits">
        <text class="benefit-item">✓ 专业策略推荐</text>
        <text class="benefit-item">✓ 实时行情提醒</text>
        <text class="benefit-item">✓ 专家一对一指导</text>
      </view>
    </view>

    <view class="upgrade-card" v-if="!isVip" @click="goToPage('none')">
      <view class="upgrade-content">
        <text class="iconfont icon-huiyuanshengji1 upgrade-icon"></text>
        <view class="upgrade-info">
          <text class="upgrade-title">升级会员</text>
          <text class="upgrade-desc">解锁更多专业功能</text>
        </view>
        <view class="upgrade-btn">
          <text class="upgrade-btn-text">立即升级</text>
        </view>
      </view>
    </view> -->

      

      <!-- 工具服务 -->
      <view class="tools-section" v-if="!isAuditMode">
        <text class="section-title">专业工具</text>
        <view class="tools-grid">
          <view
            class="tool-card"
            @click="goToPage('/packages/pages/contract/hotProducts')"
          >
            <text class="iconfont icon-dangrishouyi tool-icon"></text>
            <text class="tool-text">合约评分</text>
          </view>
          <view class="tool-card" @click="goToPage('/pages/position/calendar')">
            <text class="iconfont icon-rili11 tool-icon"></text>
            <text class="tool-text">交易日历</text>
          </view>
          <view
            class="tool-card"
            @click="goToPage('/packages/pages/rank/index')"
          >
            <text
              class="iconfont icon-dingdan_huiyuanshengjidingdan tool-icon"
            ></text>
            <text class="tool-text">机构持仓</text>
          </view>
          <!--如果是超级管理员才显示 -->
          <view
            class="tool-card"
            @click="goToPage('/packages2/pages/article/ArticleEditor')"
            v-if="userInfo.id === '1' || userInfo.id === '10000'"
          >
            <text class="iconfont icon-444443 tool-icon"></text>
            <text class="tool-text">写文章</text>
          </view>
          <view
            class="tool-card"
            @click="goToPage('/packages2/pages/contract/commission')"
          >
            <text class="iconfont icon-shouxufeitubiao tool-icon"></text>
            <text class="tool-text">合约手续费</text>
          </view>
          <view
            class="tool-card"
            @click="goToPage('/packages2/pages/admin/strategy-audit')"
            v-if="userInfo.id === '1'"
          >
            <text class="iconfont icon-shenhe tool-icon"></text>
            <text class="tool-text">策略审核</text>
          </view>
          <view class="tool-card" @click="goToPage('/pages/order/review')">
            <text class="iconfont icon-peizhicelve tool-icon"></text>
            <text class="tool-text">复盘工具</text>
          </view>

          <view
            class="tool-card"
            @click="goToPage('/packages/pages/signal/logs')"
          >
            <text class="iconfont icon-wodedingdan tool-icon"></text>
            <text class="tool-text">策略日志</text>
          </view>

          <view class="tool-card" @click="contactCustomerService()">
            <text class="iconfont icon-kefu tool-icon"></text>
            <text class="tool-text">联系客服</text>
          </view>
        </view>
      </view>

      <!-- 底部信息 -->
      <view class="footer-info">
        <text
          class="footer-text"
          @click="goToPage('/packages/pages/feedback/index')"
          >意见反馈</text
        >
        <text class="footer-divider">•</text>
        <text
          v-if="!isAuditMode"
          class="footer-text"
          @click="goToPage('/packages2/pages/user/about')"
          >关于我们</text
        >
        <!-- <text class="footer-divider">•</text>
        <text class="footer-text" @click="contactCustomerService"
          >联系客服</text
        > -->
      </view>

      <tabbar />
    </view>
  </pc-layout>
</template>

<script setup lang="ts">
import { getDecorate } from "@/api/index";
import { consumePayPendingNav } from "@/api/pay";
import { useUserStore } from "@/stores/user";
import { onShow } from "@dcloudio/uni-app";
import { storeToRefs } from "pinia";
import { ref, shallowRef, reactive, computed, onMounted } from "vue";
import { getUserCenter } from "@/api/user";
import { getMessageUnreadCount } from "@/api/message";
import { MEMBERSHIP_TIERS } from "@/types/membership";

import PCLayout from "@/components/pc-layout/pc-layout.vue";
import { useLayout } from "@/composables/useLayout";

const { containerClass } = useLayout();
// 用户信息
const userInfo = ref<any>({});
const userStats = ref<any>({});
const state = reactive<{
  pages: any[];
}>({
  pages: [],
});

// 模拟统计数据
// const userStats = reactive({});

const messageUnreadTotal = ref(0);
const messageUnreadLoaded = ref(false);

const userStore = useUserStore();
const { isLogin } = storeToRefs(userStore);

import { useAppStore } from "@/stores/app";
import { contactCustomerService } from "@/utils/customerService";
// 获取全局配置
const appStore = useAppStore();
const { isAuditMode } = storeToRefs(appStore);

const isVip = computed(() => {
  return userInfo.value?.memberType && userInfo.value.memberType !== 0;
});

const notifyBadgeCnt = computed(() => {
  if (messageUnreadLoaded.value) return messageUnreadTotal.value;
  return userStats.value.notifyCnt || 0;
});

const notifyBadgeText = computed(() => {
  return notifyBadgeCnt.value > 99 ? "99+" : String(notifyBadgeCnt.value);
});

const getPromoDesc = () => {
  const level = userInfo.value?.memberType || 0;
  if (level === 0) {
    return "开通会员，享受更多专业服务";
  } else if (level === 1) {
    return "升级为专业会员，解锁更多功能";
  } else if (level === 2) {
    return "您已是专业会员，感谢支持";
  }
};

const getPromoTitle = () => {
  const level = userInfo.value?.memberType || 0;
  if (level === 0) {
    return "成为会员，尊享专业服务";
  } else if (level === 1) {
    return "会员升级，解锁更多功能";
  }
};

// 获取会员限制显示文本
const getMemberLimit = (key: string) => {
  const currentLevel = userInfo.value?.memberType || 0;
  const tier = MEMBERSHIP_TIERS.find((t) => t.id === currentLevel);
  if (!tier) return "0";

  const limit = tier.limits[key];
  return limit === -1 ? "无限" : limit;
};

// 跳转到会员页面
const goToMembership = () => {
  uni.navigateTo({
    url: "/pages/mine/plans",
  });
};

const getLevelClass = () => {
  const level = userInfo.value?.memberType || 0;
  return {
    "level-basic": level === 0,
    "level-vip1": level === 1,
    "level-vip2": level === 2,
    "level-vip3": level === 3,
  };
};

const getLevelText = () => {
  const level = userInfo.value?.memberType || "普通用户";
  //   console.log("User Level:", level);
  switch (level) {
    case 0:
      return "普通用户";
    case 1:
      return "标准会员";
    case 2:
      return "专业会员";
    default:
      return "普通用户";
  }
};

const formatDate = (dateStr: string) => {
  // 格式化日期为 YYYY/MM/DD, 截取前10位
  dateStr = dateStr.replace(/-/g, "/").substring(0, 10);
  console.log("Formatted Date:", dateStr);
  //如果会员过期，则显示已过期
  const currentDate = new Date();
  const expireDate = new Date(dateStr);
  if (expireDate < currentDate) {
    return "已到期";
  }
  return dateStr;
};

///packages2/pages/plan/subscribe
//如果是管理员，直接调整ai报告生成页面，如果是用户，则进入订阅页面
const goToReportSubscribe = () => {
  if (userInfo.value?.id == 1 || userInfo.value?.id == 10000) {
    uni.navigateTo({
      url: "/packages2/pages/article/ArticleAIGenerate",
    });
    return;
  }
  uni.navigateTo({
    url: "/packages2/pages/plan/subscribe",
  });
};

const goToPage = (page: string) => {
  console.log("Navigate to:", page);
  if (page === "none") {
    uni.showToast({
      title: "功能开发中，敬请期待！",
      icon: "none",
    });
    return;
  }
  uni.navigateTo({
    // url: `/pages/${page}/${page}`,
    url: page,
  });
};

//如果用户开通自动化交易，则跳转到持仓页面
const goToPosition = () => {
  if (userInfo.value?.isAutoTrade) {
    uni.navigateTo({
      url: "/pages/position/index",
    });
    return;
  } else {
    uni.showToast({
      //   title: "您还未开通自动化交易",
      title: "该功能暂不支持！",
      icon: "none",
    });
    return;
  }
};

const goToSettings = () => {
  uni.navigateTo({
    url: "/packages2/pages/user_data/user_data",
  });
};

const switchToPage = (page: string) => {
  uni.switchTab({
    url: page,
  });
};

const redirectToPage = (page: string) => {
  uni.redirectTo({
    url: page,
  });
};

const loadMessageUnread = async () => {
  try {
    const response = await getMessageUnreadCount();
    if (response?.code === 0 && Array.isArray(response.data)) {
      const allItem = response.data.find(
        (item: any) => item?.bizType === "all"
      );
      const grouped = response.data.filter(
        (item: any) => item?.bizType !== "all"
      );
      const total =
        allItem?.unreadCount ??
        allItem?.cnt ??
        grouped.reduce(
          (sum: number, item: any) =>
            sum + Number(item?.unreadCount ?? item?.cnt ?? 0),
          0
        );
      messageUnreadTotal.value = Number(total || 0);
      messageUnreadLoaded.value = true;
    }
  } catch (error) {
    console.error("获取未读消息数量失败:", error);
  }
};

// 获取用户信息
const getUser = async (): Promise<void> => {
  try {
    const response = await getUserCenter();
    // console.log("response: " + JSON.stringify(response));
    // 检查 API 返回的数据结构
    if (response.code === 0 && response.data) {
      userInfo.value = response.data.appUser || response.data;
      //   console.log("userinfo: " + JSON.stringify(userInfo.value));
      userStats.value = response.data.userStats || {};
    } else {
      console.error("Unexpected API response:", response);
      uni.$u.toast("获取用户信息失败，请稍后重试");
      return;
    }
  } catch (error) {
    console.error("Get user data failed:", error);
  }
};

const getData = async () => {
  const { data } = await getDecorate({ id: 2 });
  state.pages = JSON.parse(data.pageData);
};

onShow(() => {
  // #ifdef MP-WEIXIN
  // 仅在微信小程序中隐藏 home 键
  uni.hideHomeButton();
  // #endif
  consumePayPendingNav();
  //   loadMessageUnread();
});

onMounted(() => {
  getUser();
  //   loadMessageUnread();
});
</script>

<style lang="scss" scoped>
// @import url("//at.alicdn.com/t/c/font_5010767_5g79vyfljd2.css"); // 引入你的字体文件
// page {
//   background-color: #f5f6fa; /* 将背景色移到 page */
//   height: 100%; /* 关键：强制 page 节点高度为 100% */
//   overflow-x: hidden;
// }

.user-page {
  background-color: #f5f6fa;
  min-height: 100vh;

  /* 3. 关键：为 fixed 定位的 tabbar 和安全区留出底部空间 */
  /* 这里的 120rpx 是你 tabbar 的高度 */
  padding-bottom: calc(140rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(140rpx + env(safe-area-inset-bottom));

  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      /* 原来的 padding: 16px 会覆盖 padding-bottom，导致底部被 tabbar 挡住 */
      padding-top: 16px;
      padding-left: 16px;
      padding-right: 16px;

      /* PC 上用 px 更稳定地预留 tabbar 高度（按你的 tabbar 实际高度可调整） */
      padding-bottom: calc(120px + constant(safe-area-inset-bottom));
      padding-bottom: calc(120px + env(safe-area-inset-bottom));
    }
  }
  // #endif
}

.user-header {
  background: white;
  margin: 0 0 24rpx 0;
  padding: 40rpx 30rpx 30rpx;
  border-radius: 0 0 0.5rem 0.5rem;
}

.user-profile {
  display: flex;
  align-items: flex-start;
  margin-bottom: 40rpx;

  .user-avatar {
    width: 100rpx;
    height: 100rpx;
    border-radius: 50rpx;
    border: 3rpx solid #f0f0f0;
  }

  .user-details {
    flex: 1;
    margin-left: 24rpx;

    .username {
      font-size: 36rpx;
      font-weight: 600;
      color: #1a1a1a;
      display: block;
      margin-bottom: 12rpx;
    }

    .user-meta {
      display: flex;
      align-items: center;
      margin-bottom: 8rpx;

      .user-id {
        font-size: 24rpx;
        color: #666;
        margin-right: 20rpx;
      }

      .level-badge {
        padding: 6rpx 16rpx;
        border-radius: 20rpx;
        font-size: 22rpx;
        font-weight: 500;

        &.level-basic {
          background: #e8e8e8;
          color: #666;
        }
        &.level-vip1 {
          background: #e8f5e8;
          color: #52c41a;
        }
        &.level-vip2 {
          background: #fff7e6;
          color: #fa8c16;
        }
        &.level-vip3 {
          background: #fff1f0;
          color: #f5222d;
        }
      }
    }

    .member-expire {
      font-size: 22rpx;
      color: #999;
    }
  }

  .settings-btn {
    padding: 12rpx 40rpx;
    border-radius: 8rpx;
    // background: #f8f8f8;

    .settings-icon {
      font-size: 32rpx;
      color: #666;
    }
  }
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx;

  .stat-card {
    text-align: center;
    padding: 20rpx;
    border-radius: 12rpx;
    background: #f8f9fa;

    .stat-number {
      display: block;
      font-size: 32rpx;
      font-weight: 600;
      color: #f5b21b;
      margin-bottom: 8rpx;
    }

    .stat-label {
      font-size: 24rpx;
      color: #666;
    }
  }
}

.quick-actions,
.section-card,
.tools-section {
  background: white;
  margin: 0 0 24rpx 0;
  padding: 30rpx;
  border-radius: 0.5rem;

  .section-title {
    font-size: 30rpx;
    font-weight: 600;
    color: #1a1a1a;
    margin-bottom: 24rpx;
    display: block;
  }
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx;

  .action-card {
    text-align: center;
    padding: 30rpx 20rpx;
    border-radius: 12rpx;
    background: #fafafa;
    position: relative;

    .action-icon {
      display: block;
      font-size: 50rpx;
      margin-bottom: 12rpx;
      color: #f5b21b;
    }

    .action-text {
      font-size: 26rpx;
      color: #333;
    }

    .notification-badge {
      position: absolute;
      top: 20rpx;
      right: 20rpx;
      background: #ff4d4f;
      color: white;
      border-radius: 20rpx;
      padding: 4rpx 8rpx;
      font-size: 20rpx;
      min-width: 32rpx;
      text-align: center;
    }
  }
}

.menu-list {
  .menu-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 30rpx 0;
    border-bottom: 1rpx solid #f0f0f0;

    &:last-child {
      border-bottom: none;
    }

    .menu-left {
      display: flex;
      align-items: center;

      .menu-icon {
        font-size: 40rpx;
        margin-right: 24rpx;
        width: 48rpx;
        text-align: center;
        color: #f5b21b;
      }

      .menu-text {
        font-size: 30rpx;
        color: #333;
      }
    }

    .menu-arrow {
      font-size: 28rpx;
      color: #ccc;
    }
  }
}

.vip-section {
  background: linear-gradient(135deg, #f5b21b 0%, #722ed1 100%);
  margin: 0 0 24rpx 0;
  padding: 30rpx;
  border-radius: 16rpx;

  .vip-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20rpx;

    .vip-icon {
      font-size: 40rpx;
      margin-right: 20rpx;
      color: #ffd700;
    }

    .vip-info {
      flex: 1;

      .vip-title {
        color: white;
        font-size: 32rpx;
        font-weight: 600;
        display: block;
        margin-bottom: 6rpx;
      }

      .vip-desc {
        color: rgba(255, 255, 255, 0.8);
        font-size: 24rpx;
      }
    }

    .vip-arrow {
      color: rgba(255, 255, 255, 0.8);
      font-size: 28rpx;
    }
  }

  .vip-benefits {
    display: flex;
    justify-content: space-around;

    .benefit-item {
      color: rgba(255, 255, 255, 0.9);
      font-size: 22rpx;
    }
  }
}

.upgrade-card {
  background: white;
  margin: 0 0 24rpx 0;
  padding: 30rpx;
  border-radius: 16rpx;
  //   border: 2rpx dashed #f5b21b;

  .upgrade-content {
    display: flex;
    align-items: center;

    .upgrade-icon {
      font-size: 40rpx;
      margin-right: 24rpx;
      color: #f5b21b;
    }

    .upgrade-info {
      flex: 1;

      .upgrade-title {
        font-size: 30rpx;
        font-weight: 600;
        color: #f5b21b;
        display: block;
        margin-bottom: 6rpx;
      }

      .upgrade-desc {
        font-size: 24rpx;
        color: #666;
      }
    }

    .upgrade-btn {
      background: #f5b21b;
      padding: 16rpx 32rpx;
      border-radius: 24rpx;

      .upgrade-btn-text {
        color: white;
        font-size: 24rpx;
        font-weight: 500;
      }
    }
  }
}

.tools-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx;

  .tool-card {
    text-align: center;
    padding: 30rpx 6rpx;
    border-radius: 12rpx;
    background: #fafafa;

    .tool-icon {
      display: block;
      font-size: 50rpx;
      margin-bottom: 12rpx;
      color: #f5b21b;
    }

    .tool-text {
      font-size: 24rpx;
      color: #333;
    }
  }
}

.footer-info {
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 40rpx 0 20rpx;

  .footer-text {
    font-size: 26rpx;
    color: #666;
    margin: 0 20rpx;
  }

  .footer-divider {
    color: #ddd;
    font-size: 26rpx;
  }
}

.membership-promo {
  background: white;
  margin: 0 2rpx 24rpx 2rpx;
  padding: 30rpx;
  border-radius: 16rpx;
  border: 2rpx solid #f0f0f0;

  &.is-member {
    background: linear-gradient(135deg, #fff7e6 0%, #fffbf0 100%);
    border-color: #f5b21b;
  }

  .promo-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin: 20rpx;

    .promo-left {
      display: flex;
      align-items: center;

      .promo-icon {
        font-size: 48rpx;
        color: #f5b21b;
        margin-right: 20rpx;
      }

      .promo-info {
        .promo-title {
          font-size: 32rpx;
          font-weight: 600;
          color: #1a1a1a;
          display: block;
          margin-bottom: 6rpx;
        }

        .promo-desc {
          font-size: 24rpx;
          color: #999;
        }
      }
    }

    .promo-btn {
      display: flex;
      align-items: center;
      gap: 8rpx;
      padding: 12rpx 24rpx;
      background: #f5b21b;
      border-radius: 24rpx;
      color: white;
      font-size: 26rpx;
      font-weight: 500;
    }
  }

  .benefits-preview {
    display: flex;
    gap: 16rpx;
    flex-wrap: wrap;

    .benefit-tag {
      display: flex;
      align-items: center;
      gap: 8rpx;
      padding: 8rpx 16rpx;
      background: rgba(245, 178, 27, 0.1);
      border-radius: 20rpx;
      font-size: 22rpx;
      color: #f5b21b;

      .iconfont {
        font-size: 20rpx;
      }
    }
  }
}
</style>