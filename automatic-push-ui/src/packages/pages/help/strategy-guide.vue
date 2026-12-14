<template>
  <pc-layout>
    <view class="container" :class="containerClass">
      <view class="header-section">
        <view class="title-group">
          <text class="main-title">{{ appName }}</text>
          <view class="badge">智能策略配置手册（专业版）</view>
        </view>

        <view class="intro-card">
          <view class="intro-header">
            <text class="intro-label">写在前面</text>
          </view>
          <text class="intro-text">
            欢迎使用{{
              appName
            }}策略构建器。这是一个无需编程的量化工作台，它允许您像搭积木一样，将复杂的交易思路拼接成
            24 小时自动运行的智能策略。
          </text>
          <view class="intro-highlight">
            <text class="highlight-icon">✨</text>
            <text class="highlight-text"
              >本版本 v3.0 新增了 “多空独立逻辑”、“嵌套组合条件” 以及
              “自定义风控规则”，助您捕捉更精细的市场机会。</text
            >
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-num">01</text>
          <text class="section-title">快速入门：策略的三大支柱</text>
        </view>

        <view class="card">
          <text class="section-desc"
            >一个完整的策略由三个部分组成。请按照界面从上到下的顺序进行配置：</text
          >

          <view class="step-list">
            <view class="step-item">
              <view class="step-icon-box">1</view>
              <view class="step-content">
                <text class="step-title">多空方向</text>
                <text class="step-detail"
                  >分别配置“做多”和“做空”的触发条件。</text
                >
              </view>
            </view>
            <view class="step-line"></view>
            <view class="step-item">
              <view class="step-icon-box">2</view>
              <view class="step-content">
                <text class="step-title">核心信号</text>
                <text class="step-detail"
                  >决定什么时候进场的具体判断逻辑（如：金叉、突破、超卖）。</text
                >
              </view>
            </view>
            <view class="step-line"></view>
            <view class="step-item">
              <view class="step-icon-box">3</view>
              <view class="step-content">
                <text class="step-title">风控出口</text>
                <text class="step-detail">决定什么时候离场（止损/止盈）。</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-num">02</text>
          <text class="section-title">核心操作：构建进场信号</text>
        </view>

        <view class="card">
          <text class="section-desc"
            >在“做多逻辑”或“做空逻辑”标签页下，点击
            <text class="highlight-mark">+ 添加条件</text> 即可开始。</text
          >

          <view class="sub-block">
            <text class="sub-title">2.1 条件的基本结构</text>
            <view class="formula-box">
              <text class="formula-label">每个条件都是一个简单的公式：</text>
              <view class="formula-row">
                <view class="f-block left">左边数据</view>
                <view class="f-op">+</view>
                <view class="f-block mid">比较符号</view>
                <view class="f-op">+</view>
                <view class="f-block right">右边数据</view>
              </view>
              <view class="formula-example">
                <text class="ex-tag">例子</text>
                <text class="ex-text">[ 最新价 ] ＞ [ MA60均线 ]</text>
              </view>
            </view>
          </view>

          <view class="sub-block">
            <text class="sub-title">2.2 数据的七种形态 （由浅入深）</text>
            <text class="common-text"
              >点击条件两边的灰色方框，您可以选择以下数据类型：</text
            >

            <view class="type-group basic">
              <view class="group-header">
                <text class="dot green"></text>
                <text class="group-name"> 基础类型 （新手推荐）</text>
              </view>

              <view class="type-item">
                <view class="item-head">1. 实时行情 （Tick）</view>
                <text class="item-desc">市场的每一次跳动数据。</text>
                <text class="item-note">常用：最新价、买一价、卖一价。</text>
              </view>

              <view class="type-item">
                <view class="item-head">2. 固定数值 （Constant）</view>
                <text class="item-desc">用于比较的基准线。</text>
                <text class="item-note"
                  >常用：0（MACD轴）、50（RSI分界线）、0.01（1%幅度）。</text
                >
              </view>

              <view class="type-item">
                <view class="item-head">3. 技术指标 （Indicator）</view>
                <text class="item-desc"
                  >系统内置的主流指标（MA, MACD, RSI, KDJ 等）。</text
                >

                <view class="tip-card yellow">
                  <view class="tip-head">⚠️ 关键设置 —— 偏移 （Shift）</view>
                  <view class="tip-row">
                    <text class="code-pill">0（当前）</text>
                    <text class="tip-body"
                      >指标随价格跳动而变化，信号可能闪烁（追求极致速度）。</text
                    >
                  </view>
                  <view class="tip-row">
                    <text class="code-pill">1 （上一个）</text>
                    <text class="tip-body"
                      >取上一根K线收盘后的数值，信号确定不漂移（追求稳定）。</text
                    >
                  </view>
                </view>
              </view>
            </view>

            <view class="type-group advanced">
              <view class="group-header">
                <text class="dot blue"></text>
                <text class="group-name"> 进阶类型 （高阶交易员）</text>
              </view>

              <view class="type-item">
                <view class="item-head">4. 历史 K 线 （Kline）</view>
                <text class="item-desc"
                  >直接引用历史数据，如：“昨天收盘价”或“20小时前的最高价”。</text
                >
              </view>

              <view class="type-item">
                <view class="item-head">5. 数学公式 （Math）</view>
                <text class="item-desc"
                  >对两个数据进行加减乘除。如：计算价差（收盘价 - 开盘价）或
                  涨幅（当前价 / 昨收价）。</text
                >
                <view class="op-hint"
                  >💡
                  操作：点击子项按钮可进入下一层级编辑（类似进入文件夹）。</view
                >
              </view>

              <view class="type-item">
                <view class="item-head">6. 聚合函数 （Function）</view>
                <text class="item-desc">统计一段时间内的特征。</text>
                <view class="list-bullet">
                  <text>• MAX / MIN：N周期内的最高/最低值</text>
                  <text>• AVG：N周期内的平均值</text>
                  <text
                    >•
                    COUNT：统计条件成立的次数（例如：过去20小时内，收盘价大于均线的次数
                    > 10次）</text
                  >
                </view>
              </view>
            </view>

            <view class="type-group expert">
              <view class="group-header">
                <text class="dot purple"></text>
                <text class="group-name"> 专家类型 （逻辑嵌套）</text>
              </view>

              <view class="type-item">
                <view class="item-head">7. 逻辑判断 （Logic）</view>
                <text class="item-desc"
                  >这是构建复杂策略的核心。允许您在一个条件内通过
                  <text class="bold">AND （并且）</text> 或
                  <text class="bold">OR （或者）</text> 嵌套多个子条件。</text
                >

                <view class="code-preview">
                  <text class="cp-label">场景举例：</text>
                  <text class="cp-code"
                    >( RSI ＜ 30 ) <text class="kw">AND</text> ( 价格 ＜
                    布林下轨 )</text
                  >
                  <text class="cp-note"
                    >只有当这两个子条件同时满足时，大条件才算通过。</text
                  >
                </view>

                <view class="tip-card blue">
                  <text class="tip-body"
                    >操作提示：点击子条件右侧的 ✎ 可层层深入配置；点击顶部的 “←
                    返回上级” 可回到外层。</text
                  >
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-num">03</text>
          <text class="section-title">独家功能：提升效率的利器</text>
        </view>

        <view class="card">
          <view class="feature-row">
            <view class="feature-icon">⚡️</view>
            <view class="feature-body">
              <text class="feature-title"
                >一键生成反向策略 （Magic Button）</text
              >
              <text class="feature-desc"
                >在配置好“做多逻辑”后，无需手动重复配置“做空逻辑”。</text
              >
              <text class="feature-op"
                >操作：切换到“做空逻辑”标签页，点击“生成反向策略”按钮。系统会自动复制做多条件，并将符号反转（如
                ＞ 变为 ＜）。</text
              >
            </view>
          </view>

          <view class="divider"></view>

          <view class="feature-row">
            <view class="feature-icon">🍞</view>
            <view class="feature-body">
              <text class="feature-title">面包屑导航 （Deep Editing）</text>
              <text class="feature-desc"
                >为了支持复杂的逻辑（如：逻辑 套 数学 套
                函数），配置面板采用了“层级进入”模式。</text
              >
              <text class="feature-op"
                >提示：当您迷失在复杂的公式中时，请看面板顶部的蓝色标题栏。点击“←
                返回上级”即可一层层退回。</text
              >
            </view>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-num">04</text>
          <text class="section-title">智能风控：止损与止盈</text>
        </view>

        <view class="card">
          <text class="section-desc"
            >v3.0 版本提供了灵活的离场机制，支持开启/关闭。</text
          >

          <view class="risk-box">
            <text class="risk-head">4.1 常规风控</text>
            <view class="risk-list">
              <text class="risk-li"
                ><text class="bold">百分比（%）</text>：如“亏损 2% 止损”。</text
              >
              <text class="risk-li"
                ><text class="bold">固定点数 （Price）</text>：如“下跌 50
                个点止损”。</text
              >
              <view class="risk-highlight">
                <text class="risk-li"
                  ><text class="bold">波动率 （ATR） [推荐]</text
                  >：根据市场当前的波动幅度动态调整。</text
                >
                <text class="risk-sub"
                  >设置：选择 K线周期 （如1h） + 倍数 (（如
                  2.0)。市场波动大时止损变宽，波动小时止损变窄。</text
                >
              </view>
            </view>
          </view>

          <view class="risk-box">
            <text class="risk-head">4.2 移动止损 （Trailing Stop）</text>
            <text class="risk-text"
              >开启后，止损线会随着盈利的增加而自动跟随移动，帮您锁住利润。</text
            >
          </view>

          <view class="risk-box">
            <text class="risk-head">4.3 自定义离场 （Custom Rules）</text>
            <text class="risk-text"
              >如果传统的止盈止损无法满足需求，您可以选择“手动配置规则”。这相当于为“平仓”动作编写一套完整的策略。</text
            >
            <text class="risk-note"
              >场景：“当价格没有触及止损线，但 MACD
              出现死叉时，提前离场。”</text
            >
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-num">05</text>
          <text class="section-title">常见策略配置实战</text>
        </view>

        <view class="card case-card">
          <view class="case-header">
            <view class="case-badge">场景 A</view>
            <text class="case-name">双重确认抄底 （逻辑嵌套）</text>
          </view>

          <view class="case-logic-box">
            <text class="logic-label">思路：</text>
            <text class="logic-text"
              >当 RSI 超卖（小于30）
              <text class="strong">并且</text>
              价格跌破布林带下轨时，做多。</text
            >
          </view>

          <view class="config-terminal">
            <text class="term-head">配置路径 >_</text>
            <view class="term-steps">
              <text class="step"
                >1. 添加条件，左值选择 <text class="hl">[逻辑判断]</text></text
              >
              <text class="step"
                >2. 运算符选择 <text class="hl">[AND]</text></text
              >
              <text class="step"
                >3. 子条件1：<text class="code-text">RSI</text
                ><text class="code-text">（14）</text> ＜
                <text class="code-text">30</text></text
              >
              <text class="step"
                >4. 子条件2：<text class="code-text">最新价</text> ＜
                <text class="code-text">布林带</text
                ><text class="code-text">（Lower）</text></text
              >
              <text class="step"
                >5. 外层比较符选 <text class="code-text">==</text>，右值选
                <text class="code-text">1</text> （代表逻辑成立）</text
              >
            </view>
          </view>
        </view>

        <view class="card case-card">
          <view class="case-header">
            <view class="case-badge">场景 B</view>
            <text class="case-name">急跌反弹 （数学 + 函数）</text>
          </view>

          <view class="case-logic-box">
            <text class="logic-label">思路：</text>
            <text class="logic-text"
              >当前价格比 20 小时前的最低价还低 1% 以上。</text
            >
          </view>

          <view class="config-terminal">
            <text class="term-head">配置路径 >_</text>
            <view class="term-steps">
              <text class="step"
                >1. 左值：<text class="hl">[数学公式]</text> （除法 /）</text
              >
              <view class="sub-steps">
                <text class="s-step"
                  >└─ 左子项：<text class="code-text">最新价</text></text
                >
                <text class="s-step"
                  >└─ 右子项：<text class="hl">[聚合函数]</text> （MIN, Win=20,
                  Low）</text
                >
              </view>
              <text class="step"
                >2. 中间符号：<text class="code-text">＜</text> （小于）</text
              >
              <text class="step"
                >3. 右值：<text class="hl">[固定数值]</text>
                <text class="code-text">0.99</text></text
              >
            </view>
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-header">
          <text class="section-num">06</text>
          <text class="section-title">常见问题 （Q&amp;A）</text>
        </view>

        <view class="card">
          <view class="qa-block">
            <view class="qa-q"
              >Q: 策略列表里的“做多”和“做空”是同时运行的吗？</view
            >
            <view class="qa-a">
              A:
              是的。系统会同时监控两个方向。如果满足做多条件，会发送开多信号；满足做空条件，会发送开空信号。
              <text class="qa-tip"
                >（注意：请避免将多空条件设置得过于相似，以免同时触发）</text
              >
            </view>
          </view>

          <view class="qa-block">
            <view class="qa-q">Q: 我设置了策略，为什么一直不触发？</view>
            <view class="qa-a">
              <text class="qa-line">A:</text>
              <text class="qa-line"
                >1. 策略<text class="bold">未审核通过</text
                >，为了避免过多的无效策略，占用大量的系统资源，用户配置的策略生效前需要经过审核，审核通过后方可实盘运行。</text
              >
              <text class="qa-line"
                >2. 请检查条件是否过于苛刻（例如要求同时满足5个指标）。</text
              >
              <text class="qa-line"
                >3. 检查
                <text class="bold">“偏移 （Shift）”</text>
                设置。如果您使用了日线
                Shift=1，信号只在K线收盘那一瞬间触发；如果您盯着盘中的跳动，可能看不到触发。</text
              >
            </view>
          </view>

          <view class="qa-block">
            <view class="qa-q">Q: 止损里的 ATR 是什么意思？</view>
            <view class="qa-a">
              A: ATR （平均真实波幅） 代表了K线的平均长度。设置为 ATR x 2
              意味着留出了两根K线长度的亏损空间，这是一种非常科学的防扫损设置。
            </view>
          </view>

          <view class="qa-block">
            <view class="qa-q">Q: 复杂的公式配置错了怎么改？</view>
            <view class="qa-a">
              A: 不需要删除重建。点击对应的因子框，利用顶部的
              <text class="bold">“← 返回上级”</text>
              按钮，您可以随意修改公式中任意一层的参数。
            </view>
          </view>
        </view>
      </view>

      <view class="footer-end">- 祝您交易愉快 -</view>
      <view class="footer-spacer"></view>
    </view>
  </pc-layout>
</template>

<script setup>
import { ref } from 'vue';
import PCLayout from '@/components/pc-layout/pc-layout.vue';
import { useLayout } from '@/composables/useLayout';
import { APP_NAME } from '@/config/brand';

// 复用布局逻辑
const { containerClass } = useLayout();
const appName = APP_NAME;
</script>

<style lang="scss" scoped>
.container {
  padding: 30rpx 30rpx 60rpx;
  background-color: #f5f7fa; // 柔和灰白背景，突出卡片
  min-height: 100vh;
  box-sizing: border-box;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica,
    Arial, sans-serif;

  // PC 适配
  // #ifdef H5
  @media screen and (min-width: 768px) {
    &.device-tablet,
    &.device-desktop {
      padding: 50px;
      max-width: 900px;
      margin: 0 auto;
    }
  }
  // #endif
}

/* 顶部 Header */
.header-section {
  margin-bottom: 50rpx;

  .title-group {
    margin-bottom: 30rpx;
    .main-title {
      font-size: 48rpx;
      font-weight: 900;
      color: #333;
      display: block;
      margin-bottom: 10rpx;
      letter-spacing: -1rpx;
    }
    .badge {
      display: inline-block;
      background: linear-gradient(90deg, #667eea, #764ba2);
      color: #fff;
      font-size: 24rpx;
      padding: 6rpx 16rpx;
      border-radius: 30rpx;
      font-weight: bold;
      letter-spacing: 2rpx;
      text-transform: uppercase;
      box-shadow: 0 4rpx 10rpx rgba(118, 75, 162, 0.3);
    }
  }
}

.intro-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 40rpx;
  box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.03);
  border-left: 8rpx solid #667eea;

  .intro-header {
    margin-bottom: 16rpx;
    .intro-label {
      font-size: 26rpx;
      font-weight: bold;
      color: #999;
      text-transform: uppercase;
      letter-spacing: 2rpx;
    }
  }
  .intro-text {
    font-size: 30rpx;
    color: #444;
    line-height: 1.8;
    display: block;
    margin-bottom: 30rpx;
  }
  .intro-highlight {
    background: #f0f7ff;
    padding: 20rpx;
    border-radius: 12rpx;
    display: flex;
    gap: 16rpx;

    .highlight-icon {
      font-size: 32rpx;
    }
    .highlight-text {
      font-size: 28rpx;
      color: #2c5282;
      line-height: 1.6;
      font-weight: 500;
    }
  }
}

/* 通用 Section 样式 */
.section {
  margin-bottom: 60rpx;

  .section-header {
    display: flex;
    align-items: baseline;
    margin-bottom: 24rpx;
    padding-left: 10rpx;

    .section-num {
      font-size: 60rpx;
      font-weight: 900;
      color: #e2e8f0;
      margin-right: 20rpx;
      line-height: 1;
      font-family: "Helvetica Neue", sans-serif;
    }
    .section-title {
      font-size: 36rpx;
      font-weight: bold;
      color: #2d3748;
    }
  }
}

.card {
  background: #fff;
  border-radius: 20rpx;
  padding: 40rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.04);

  .section-desc {
    font-size: 30rpx;
    color: #4a5568;
    line-height: 1.8;
    margin-bottom: 30rpx;
    display: block;
  }
}

/* 1. 步骤列表 */
.step-list {
  margin-top: 30rpx;
  .step-item {
    display: flex;
    align-items: flex-start;

    .step-icon-box {
      width: 60rpx;
      height: 60rpx;
      background: #edf2f7;
      color: #718096;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: bold;
      font-size: 32rpx;
      margin-right: 24rpx;
      flex-shrink: 0;
    }
    .step-content {
      flex: 1;
      padding-top: 8rpx;
      .step-title {
        display: block;
        font-size: 32rpx;
        font-weight: bold;
        color: #2d3748;
        margin-bottom: 8rpx;
      }
      .step-detail {
        font-size: 28rpx;
        color: #718096;
        line-height: 1.6;
      }
    }
  }
  .step-line {
    width: 2rpx;
    height: 40rpx;
    background: #e2e8f0;
    margin-left: 30rpx; // Center with icon (60/2)
    margin-top: 10rpx;
    margin-bottom: 10rpx;
  }
}

/* 2. 公式与类型 */
.sub-block {
  margin-bottom: 50rpx;
  &:last-child {
    margin-bottom: 0;
  }

  .sub-title {
    font-size: 32rpx;
    font-weight: bold;
    color: #2d3748;
    margin-bottom: 24rpx;
    display: block;
    border-left: 6rpx solid #f5b21b;
    padding-left: 16rpx;
  }
}

.formula-box {
  background: #f7fafc;
  padding: 30rpx;
  border-radius: 12rpx;
  border: 1px dashed #cbd5e0;
  text-align: center;

  .formula-label {
    display: block;
    color: #718096;
    font-size: 26rpx;
    margin-bottom: 20rpx;
    text-align: left;
  }
  .formula-row {
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    align-items: center;
    gap: 12rpx;
    margin-bottom: 24rpx;

    .f-block {
      background: #fff;
      border: 2rpx solid #e2e8f0;
      padding: 12rpx 20rpx;
      border-radius: 8rpx;
      font-size: 28rpx;
      font-weight: bold;
      color: #2b6cb0;
      box-shadow: 0 2rpx 4rpx rgba(0, 0, 0, 0.05);

      &.mid {
        color: #d69e2e;
        border-color: #fefcbf;
        background: #fffff0;
      }
    }
    .f-op {
      color: #a0aec0;
      font-weight: bold;
    }
  }
  .formula-example {
    background: #fff;
    display: inline-flex;
    align-items: center;
    padding: 8rpx 16rpx;
    border-radius: 30rpx;
    border: 1px solid #e2e8f0;

    .ex-tag {
      font-size: 22rpx;
      background: #2d3748;
      color: #fff;
      padding: 2rpx 10rpx;
      border-radius: 8rpx;
      margin-right: 12rpx;
    }
    .ex-text {
      font-size: 26rpx;
      color: #4a5568;
      font-family: monospace;
    }
  }
}

.type-group {
  margin-bottom: 40rpx;
  background: #fafafa;
  padding: 30rpx;
  border-radius: 16rpx;

  &.basic {
    border-top: 6rpx solid #48bb78;
  }
  &.advanced {
    border-top: 6rpx solid #4299e1;
  }
  &.expert {
    border-top: 6rpx solid #9f7aea;
  }

  .group-header {
    display: flex;
    align-items: center;
    margin-bottom: 30rpx;
    .dot {
      width: 20rpx;
      height: 20rpx;
      border-radius: 50%;
      margin-right: 16rpx;
    }
    .dot.green {
      background: #48bb78;
    }
    .dot.blue {
      background: #4299e1;
    }
    .dot.purple {
      background: #9f7aea;
    }

    .group-name {
      font-size: 32rpx;
      font-weight: bold;
      color: #2d3748;
    }
  }

  .type-item {
    margin-bottom: 40rpx;
    &:last-child {
      margin-bottom: 0;
    }

    .item-head {
      font-size: 30rpx;
      font-weight: bold;
      color: #2d3748;
      margin-bottom: 10rpx;
    }
    .item-desc {
      font-size: 28rpx;
      color: #4a5568;
      line-height: 1.6;
      display: block;
      margin-bottom: 8rpx;
    }
    .item-note {
      font-size: 26rpx;
      color: #718096;
      font-style: italic;
    }
    .op-hint {
      font-size: 26rpx;
      color: #3182ce;
      background: #ebf8ff;
      padding: 10rpx 20rpx;
      border-radius: 8rpx;
      margin-top: 12rpx;
      display: inline-block;
    }
  }
}

.tip-card {
  margin-top: 20rpx;
  padding: 24rpx;
  border-radius: 12rpx;

  &.yellow {
    background: #fffff0;
    border: 1px solid #fefcbf;
  }
  &.blue {
    background: #ebf8ff;
    border: 1px solid #bee3f8;
  }

  .tip-head {
    font-size: 26rpx;
    font-weight: bold;
    color: #b7791f;
    margin-bottom: 16rpx;
    display: block;
  }
  .tip-row {
    margin-bottom: 12rpx;
    display: flex;
    flex-direction: column;
    &:last-child {
      margin-bottom: 0;
    }

    .code-pill {
      align-self: flex-start;
      background: rgba(0, 0, 0, 0.05);
      padding: 2rpx 12rpx;
      border-radius: 8rpx;
      font-size: 24rpx;
      font-family: monospace;
      margin-bottom: 4rpx;
    }
    .tip-body {
      font-size: 26rpx;
      color: #555;
      line-height: 1.5;
    }
  }
}

.list-bullet {
  padding-left: 20rpx;
  text {
    display: block;
    font-size: 26rpx;
    color: #4a5568;
    margin-bottom: 6rpx;
  }
}

.code-preview {
  background: #2d3748;
  padding: 24rpx;
  border-radius: 12rpx;
  margin: 16rpx 0;

  .cp-label {
    color: #a0aec0;
    font-size: 24rpx;
    display: block;
    margin-bottom: 8rpx;
  }
  .cp-code {
    color: #fff;
    font-family: monospace;
    font-size: 28rpx;
    display: block;
    margin-bottom: 12rpx;
    .kw {
      color: #f6ad55;
      font-weight: bold;
    }
  }
  .cp-note {
    color: #718096;
    font-size: 24rpx;
    font-style: italic;
  }
}

/* 3. 特色功能 */
.feature-row {
  display: flex;
  align-items: flex-start;

  .feature-icon {
    font-size: 48rpx;
    margin-right: 30rpx;
    line-height: 1.2;
  }
  .feature-body {
    flex: 1;
    .feature-title {
      font-size: 32rpx;
      font-weight: bold;
      color: #2d3748;
      margin-bottom: 10rpx;
      display: block;
    }
    .feature-desc {
      font-size: 28rpx;
      color: #4a5568;
      line-height: 1.6;
      margin-bottom: 12rpx;
      display: block;
    }
    .feature-op {
      font-size: 26rpx;
      color: #718096;
      background: #f7fafc;
      padding: 16rpx;
      border-radius: 8rpx;
      display: block;
    }
  }
}
.divider {
  height: 1px;
  background: #e2e8f0;
  margin: 40rpx 0;
}

/* 4. 风控 */
.risk-box {
  margin-bottom: 40rpx;
  &:last-child {
    margin-bottom: 0;
  }

  .risk-head {
    font-size: 32rpx;
    font-weight: bold;
    color: #2d3748;
    margin-bottom: 16rpx;
    display: block;
  }
  .risk-list {
    .risk-li {
      font-size: 28rpx;
      color: #4a5568;
      margin-bottom: 12rpx;
      display: block;
      line-height: 1.6;
      .bold {
        font-weight: bold;
        color: #2d3748;
      }
    }
  }
  .risk-highlight {
    background: #fffff0;
    border: 1px solid #fefcbf;
    padding: 20rpx;
    border-radius: 12rpx;
    margin-top: 16rpx;
    .risk-sub {
      font-size: 26rpx;
      color: #b7791f;
      margin-top: 8rpx;
      display: block;
    }
  }
  .risk-text {
    font-size: 28rpx;
    color: #4a5568;
    line-height: 1.6;
  }
  .risk-note {
    font-size: 26rpx;
    color: #718096;
    font-style: italic;
    margin-top: 10rpx;
    display: block;
    padding-left: 20rpx;
    border-left: 4rpx solid #cbd5e0;
  }
}

/* 5. 案例 (Terminal Style) */
.case-card {
  margin-bottom: 40rpx;
  border-left: 8rpx solid transparent;
  &:nth-of-type(1) {
    border-left-color: #667eea;
  }
  &:nth-of-type(2) {
    border-left-color: #f6ad55;
  }

  .case-header {
    display: flex;
    align-items: center;
    margin-bottom: 24rpx;
    .case-badge {
      background: #edf2f7;
      color: #4a5568;
      font-size: 24rpx;
      font-weight: bold;
      padding: 6rpx 16rpx;
      border-radius: 8rpx;
      margin-right: 20rpx;
    }
    .case-name {
      font-size: 32rpx;
      font-weight: bold;
      color: #2d3748;
    }
  }

  .case-logic-box {
    margin-bottom: 30rpx;
    .logic-label {
      font-weight: bold;
      color: #2d3748;
      font-size: 28rpx;
    }
    .logic-text {
      font-size: 28rpx;
      color: #4a5568;
      line-height: 1.6;
      .strong {
        color: #e53e3e;
        font-weight: bold;
      }
    }
  }

  .config-terminal {
    background: #1a202c;
    border-radius: 12rpx;
    padding: 30rpx;
    color: #a0aec0;
    font-family: monospace;
    font-size: 26rpx;
    box-shadow: 0 10rpx 20rpx rgba(0, 0, 0, 0.2);

    .term-head {
      color: #63b3ed;
      margin-bottom: 20rpx;
      display: block;
      font-weight: bold;
      border-bottom: 1px solid #2d3748;
      padding-bottom: 10rpx;
    }

    .step {
      display: block;
      margin-bottom: 12rpx;
      line-height: 1.5;
      .code-text,
      code {
        color: #f6e05e;
      }
      .hl {
        color: #68d391;
      }
    }
    .sub-steps {
      margin-left: 24rpx;
      margin-bottom: 12rpx;
      .s-step {
        display: block;
        color: #718096;
        margin-bottom: 6rpx;
        .code-text,
        code {
          color: #d69e2e;
        }
        .hl {
          color: #68d391;
        }
      }
    }
  }
}

/* 6. FAQ */
.qa-block {
  margin-bottom: 40rpx;
  border-bottom: 1px dashed #e2e8f0;
  padding-bottom: 30rpx;
  &:last-child {
    border-bottom: none;
  }

  .qa-q {
    font-size: 30rpx;
    font-weight: bold;
    color: #2d3748;
    margin-bottom: 16rpx;
  }
  .qa-a {
    font-size: 28rpx;
    color: #4a5568;
    line-height: 1.7;
    .qa-line {
      display: block;
      margin-bottom: 8rpx;
    }
    .qa-tip {
      display: block;
      font-size: 26rpx;
      color: #718096;
      margin-top: 8rpx;
      font-style: italic;
    }
    .bold {
      font-weight: bold;
      color: #2d3748;
    }
  }
}

.footer-end {
  text-align: center;
  color: #cbd5e0;
  font-size: 24rpx;
  margin-top: 60rpx;
  text-transform: uppercase;
  letter-spacing: 4rpx;
}

.footer-spacer {
  height: 80rpx;
}

/* 文本高亮通用 */
.highlight-mark {
  background: #e6fffa;
  color: #319795;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  font-weight: bold;
  font-size: 26rpx;
}
</style>