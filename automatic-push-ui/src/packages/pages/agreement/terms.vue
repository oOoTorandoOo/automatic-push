<template>
  <view class="terms-page">
    <!-- 顶部导航 -->
    <view class="nav-bar">
      <text class="iconfont icon-jiantou back-btn" @click="goBack"></text>
      <text class="nav-title">服务条款</text>
      <view style="width: 48rpx"></view>
    </view>

    <!-- 内容区域 -->
    <view class="content-wrapper">
      <!-- 更新时间 -->
      <view class="update-info">
        <text class="update-text">最后更新时间：{{ lastUpdateTime }}</text>
      </view>

      <!-- 前言 -->
      <view class="section">
        <text class="section-title">欢迎使用本平台服务</text>
        <text class="paragraph">
          在使用本平台提供的会员服务之前，请您仔细阅读并充分理解本服务条款（以下简称"本协议"）。本协议是您与本平台之间关于使用会员服务所订立的协议。
        </text>
        <text class="paragraph">
          当您点击"同意"或"订阅"按钮，即表示您已充分阅读、理解并接受本协议的全部内容。如果您不同意本协议的任何内容，请勿使用本平台的会员服务。
        </text>
      </view>

      <!-- 第一条：定义 -->
      <view class="section">
        <text class="section-number">第一条</text>
        <text class="section-title">定义与解释</text>

        <view class="subsection">
          <text class="subsection-title">1.1 本协议中的术语定义如下：</text>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >"本平台"：指提供期货交易策略和信号服务的技术平台及其运营方。</text
            >
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text">"会员"：指订阅本平台付费服务的用户。</text>
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >"会员服务"：指本平台向付费会员提供的各项增值服务，包括但不限于策略订阅、交易信号、行情分析等。</text
            >
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >"会员等级"：指本平台设置的不同会员层级，包括免费版、专业版、旗舰版等。</text
            >
          </view>
        </view>
      </view>

      <!-- 第二条：服务内容 -->
      <view class="section">
        <text class="section-number">第二条</text>
        <text class="section-title">服务内容</text>

        <view class="subsection">
          <text class="subsection-title"
            >2.1 本平台提供的会员服务包括但不限于：</text
          >
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >策略订阅服务：根据会员等级提供不同数量的策略订阅权限。</text
            >
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >交易信号推送：实时推送符合策略条件的交易信号。</text
            >
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >行情分析报告：提供专业的市场分析和研究报告。</text
            >
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >策略回测功能：支持对历史数据进行策略回测。</text
            >
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >专属客服支持：提供优先客服响应和专属服务。</text
            >
          </view>
        </view>

        <view class="subsection">
          <text class="subsection-title"
            >2.2
            具体服务内容和权限以您订阅的会员等级为准，详见会员权益对比表。</text
          >
        </view>

        <view class="subsection">
          <text class="subsection-title"
            >2.3
            本平台有权根据实际情况调整会员服务内容，但会提前通知用户。</text
          >
        </view>
      </view>

      <!-- 第三条：订阅与付费 -->
      <view class="section">
        <text class="section-number">第三条</text>
        <text class="section-title">订阅与付费</text>

        <view class="subsection">
          <text class="subsection-title">3.1 订阅方式</text>
          <text class="paragraph">
            用户可通过本平台提供的订阅页面选择合适的会员等级和订阅周期（月付/季付/年付），完成支付后即可开通会员服务。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">3.2 付费标准</text>
          <text class="paragraph">
            会员服务费用以订阅页面显示的价格为准。本平台保留在法律允许范围内调整价格的权利，价格调整不影响已订阅用户当前订阅周期的费用。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">3.3 支付方式</text>
          <text class="paragraph">
            本平台支持微信支付、支付宝等主流支付方式。支付过程中产生的银行手续费等费用由用户自行承担。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">3.4 自动续费</text>
          <text class="paragraph">
            如用户选择开通自动续费功能，系统将在订阅到期前自动扣费续订。用户可随时关闭自动续费功能。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">3.5 优惠活动</text>
          <text class="paragraph">
            本平台可能不定期推出优惠活动，具体优惠内容和规则以活动页面说明为准。优惠活动期间的订阅不影响正常服务期限。
          </text>
        </view>
      </view>

      <!-- 第四条：权益说明 -->
      <view class="section">
        <text class="section-number">第四条</text>
        <text class="section-title">会员权益</text>

        <view class="subsection">
          <text class="subsection-title">4.1 会员权益生效</text>
          <text class="paragraph">
            支付成功后，会员权益立即生效。用户可在"我的会员"页面查看会员状态和到期时间。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">4.2 会员权益转让</text>
          <text class="paragraph">
            会员权益仅限订阅账号本人使用，不得转让、出借或与他人共享。本平台有权对违规账号进行封禁处理。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">4.3 升级与降级</text>
          <text class="paragraph">
            用户可随时升级会员等级，升级后按剩余天数折算差价。降级需等待当前订阅周期结束后生效。
          </text>
        </view>
      </view>

      <!-- 第五条：取消与退款 -->
      <view class="section">
        <text class="section-number">第五条</text>
        <text class="section-title">取消订阅与退款政策</text>

        <view class="subsection">
          <text class="subsection-title">5.1 取消订阅</text>
          <text class="paragraph">
            用户可随时取消订阅或关闭自动续费。取消后，当前订阅周期结束前仍可正常使用会员服务，到期后自动失效。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">5.2 退款政策</text>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >因本平台原因导致服务无法正常使用的，用户可申请按剩余天数比例退款。</text
            >
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >因用户个人原因取消订阅的，已付费用不予退还。</text
            >
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text">通过优惠活动获得的权益不支持退款。</text>
          </view>
        </view>

        <view class="subsection">
          <text class="subsection-title">5.3 退款流程</text>
          <text class="paragraph">
            符合退款条件的用户需联系客服提交退款申请，经非会员通过后，款项将在7个工作日内原路退回。
          </text>
        </view>
      </view>

      <!-- 第六条：免责声明 -->
      <view class="section">
        <text class="section-number">第六条</text>
        <text class="section-title">免责声明</text>

        <view class="subsection">
          <text class="subsection-title">6.1 投资风险提示</text>
          <text class="paragraph highlight">
            期货交易具有高风险性，本平台提供的策略、信号和分析仅供参考，不构成投资建议。用户应根据自身情况独立判断，自行承担投资决策风险。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">6.2 服务限制</text>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >本平台不保证策略和信号的准确性和盈利性。</text
            >
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >历史回测数据仅供参考，不代表未来表现。</text
            >
          </view>
          <view class="list-item">
            <text class="bullet">•</text>
            <text class="list-text"
              >因网络故障、系统维护等不可抗力因素导致的服务中断，本平台不承担责任。</text
            >
          </view>
        </view>

        <view class="subsection">
          <text class="subsection-title">6.3 用户责任</text>
          <text class="paragraph">
            用户应妥善保管账号信息，因账号泄露、共享等原因造成的损失由用户自行承担。用户应遵守相关法律法规，不得利用本平台从事违法违规活动。
          </text>
        </view>
      </view>

      <!-- 第七条：隐私保护 -->
      <view class="section">
        <text class="section-number">第七条</text>
        <text class="section-title">隐私保护</text>

        <view class="subsection">
          <text class="subsection-title">7.1 信息收集</text>
          <text class="paragraph">
            本平台在提供服务过程中可能收集用户的注册信息、使用行为数据等。具体内容详见《隐私政策》。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">7.2 信息使用</text>
          <text class="paragraph">
            本平台承诺仅在提供服务、改善产品、分析用户行为等合法范围内使用用户信息，不会向第三方出售或泄露。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">7.3 信息安全</text>
          <text class="paragraph">
            本平台采用行业标准的安全措施保护用户信息，但无法保证绝对安全。用户应采取必要措施保护个人信息安全。
          </text>
        </view>
      </view>

      <!-- 第八条：协议变更 -->
      <view class="section">
        <text class="section-number">第八条</text>
        <text class="section-title">协议的变更与终止</text>

        <view class="subsection">
          <text class="subsection-title">8.1 协议变更</text>
          <text class="paragraph">
            本平台有权根据业务发展需要修改本协议内容。修改后的协议将在平台上公示，继续使用服务即视为接受新协议。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">8.2 服务终止</text>
          <text class="paragraph">
            如用户违反本协议或相关法律法规，本平台有权终止提供服务，且不予退款。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">8.3 业务调整</text>
          <text class="paragraph">
            本平台因业务调整需要终止某项服务时，将提前30天通知用户，并协助用户完成相关处理。
          </text>
        </view>
      </view>

      <!-- 第九条：争议解决 -->
      <view class="section">
        <text class="section-number">第九条</text>
        <text class="section-title">争议解决</text>

        <view class="subsection">
          <text class="subsection-title">9.1 协商解决</text>
          <text class="paragraph">
            因本协议引起的任何争议，双方应首先友好协商解决。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">9.2 法律适用</text>
          <text class="paragraph">
            本协议的订立、执行和解释及争议的解决均应适用中华人民共和国法律。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">9.3 管辖法院</text>
          <text class="paragraph">
            如协商不成，任何一方均可向本平台所在地人民法院提起诉讼。
          </text>
        </view>
      </view>

      <!-- 第十条：其他 -->
      <view class="section">
        <text class="section-number">第十条</text>
        <text class="section-title">其他条款</text>

        <view class="subsection">
          <text class="subsection-title">10.1 完整协议</text>
          <text class="paragraph">
            本协议构成双方关于会员服务的完整协议，取代此前的任何口头或书面约定。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">10.2 可分割性</text>
          <text class="paragraph">
            如本协议任何条款被认定为无效或不可执行，不影响其他条款的效力。
          </text>
        </view>

        <view class="subsection">
          <text class="subsection-title">10.3 联系方式</text>
          <text class="paragraph">
            如对本协议有任何疑问，请通过以下方式联系我们：
          </text>
          <view class="contact-info">
            <text class="contact-item"
              >客服邮箱：service@signalhive.com.cn</text
            >
            <text class="contact-item">在线客服：小白鸽客服</text>
            <!-- <text class="contact-item">在线客服：平台内"帮助与反馈"</text> -->
          </view>
        </view>
      </view>

      <!-- 结尾声明 -->
      <view class="footer-statement">
        <text class="statement-title">特别提示</text>
        <text class="statement-text">
          请您务必仔细阅读并充分理解本协议各条款内容，特别是免责声明、投资风险提示等涉及您重大权益的条款。如有疑问，请及时联系客服咨询。
        </text>
        <text class="statement-text"> 再次感谢您选择我们的服务！ </text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from "vue";

const lastUpdateTime = ref("2025年1月1日");

const goBack = () => {
  uni.navigateBack();
};
</script>

<style lang="scss" scoped>
.terms-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background: white;
  border-bottom: 1rpx solid #eff3f4;
  position: sticky;
  top: 0;
  z-index: 100;

  .back-btn {
    font-size: 36rpx;
    color: #666;
    transform: rotate(180deg);
    width: 48rpx;
  }

  .nav-title {
    font-size: 32rpx;
    font-weight: 700;
    color: #666;
  }
}

.content-wrapper {
  padding: 30rpx;
  background: white;
  margin: 20rpx;
  border-radius: 12rpx;
}

.update-info {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #eff3f4;
  margin-bottom: 30rpx;

  .update-text {
    font-size: 24rpx;
    color: #536471;
  }
}

.section {
  margin-bottom: 40rpx;

  .section-number {
    font-size: 32rpx;
    font-weight: 700;
    color: #1d9bf0;
    display: block;
    margin-bottom: 10rpx;
  }

  .section-title {
    font-size: 32rpx;
    font-weight: 700;
    color: #333;
    display: block;
    margin-bottom: 20rpx;
    line-height: 1.4;
  }

  .paragraph {
    font-size: 28rpx;
    color: #666;
    line-height: 1.8;
    margin-bottom: 20rpx;
    display: block;
    text-align: justify;

    &.highlight {
      background: #fff3cd;
      padding: 20rpx;
      border-radius: 8rpx;
      border-left: 4rpx solid #ff6b6b;
      color: #856404;
      font-weight: 500;
    }
  }
}

.subsection {
  margin-bottom: 24rpx;

  .subsection-title {
    font-size: 28rpx;
    font-weight: 600;
    color: #333;
    display: block;
    margin-bottom: 16rpx;
    line-height: 1.5;
  }
}

.list-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 16rpx;
  padding-left: 20rpx;

  .bullet {
    font-size: 28rpx;
    color: #1d9bf0;
    margin-right: 12rpx;
    line-height: 1.8;
  }

  .list-text {
    flex: 1;
    font-size: 28rpx;
    color: #666;
    line-height: 1.8;
    text-align: justify;
  }
}

.contact-info {
  margin-top: 16rpx;
  padding: 20rpx;
  background: #f7f9f9;
  border-radius: 8rpx;

  .contact-item {
    display: block;
    font-size: 26rpx;
    color: #536471;
    line-height: 2;
  }
}

.footer-statement {
  margin-top: 40rpx;
  padding: 30rpx;
  background: linear-gradient(135deg, #e8f5fd 0%, #f0f9ff 100%);
  border-radius: 12rpx;
  border: 1rpx solid #1d9bf0;

  .statement-title {
    font-size: 30rpx;
    font-weight: 700;
    color: #1d9bf0;
    display: block;
    margin-bottom: 16rpx;
  }

  .statement-text {
    font-size: 26rpx;
    color: #666;
    line-height: 1.8;
    display: block;
    margin-bottom: 12rpx;
    text-align: justify;

    &:last-child {
      margin-bottom: 0;
      margin-top: 16rpx;
      text-align: center;
      font-weight: 600;
      color: #1d9bf0;
    }
  }
}
</style>