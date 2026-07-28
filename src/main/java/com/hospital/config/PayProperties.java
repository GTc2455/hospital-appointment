package com.hospital.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "pay")
public class PayProperties {

    private WechatConfig wechat = new WechatConfig();
    private AlipayConfig alipay = new AlipayConfig();

    @Data
    public static class WechatConfig {
        private boolean enabled;
        private String appId;
        private String mchId;
        private String mchSerialNo;      // 添加：商户证书序列号
        private String apiKeyV3;
        private String privateKeyPath;
        private String notifyUrl;
    }

    @Data
    public static class AlipayConfig {
        private boolean enabled;
        private String appId;
        private String privateKey;
        private String alipayPublicKey;
        private String notifyUrl;
        private String returnUrl;
        private String gatewayUrl;
    }
}