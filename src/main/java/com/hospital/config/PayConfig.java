package com.hospital.config;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import com.wechat.pay.java.service.refund.RefundService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.FileCopyUtils;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class PayConfig {

    private final PayProperties payProperties;

//    /**
//     * 微信支付配置（核心配置对象）
//     */
//    @Bean
//    public RSAAutoCertificateConfig wechatPayConfig() {
//        if (!payProperties.getWechat().isEnabled()) {
//            log.warn("微信支付未启用");
//            return null;
//        }
//
//        try {
//            String privateKey = readResourceFile(payProperties.getWechat().getPrivateKeyPath());
//
//            return new RSAAutoCertificateConfig.Builder()
//                    .merchantId(payProperties.getWechat().getMchId())
//                    .privateKey(privateKey)
//                    .merchantSerialNumber(payProperties.getWechat().getMchSerialNo())
//                    .apiV3Key(payProperties.getWechat().getApiKeyV3())
//                    .build();
//        } catch (Exception e) {
//            log.error("微信支付配置初始化失败", e);
//            return null;
//        }
//    }
//
//    /**
//     * 微信 Native 支付服务
//     */
//    @Bean
//    public NativePayService nativePayService(RSAAutoCertificateConfig wechatPayConfig) {
//        if (wechatPayConfig == null) {
//            return null;
//        }
//        return new NativePayService.Builder().config(wechatPayConfig).build();
//    }
//
//    /**
//     * 微信退款服务
//     */
//    @Bean
//    public RefundService refundService(RSAAutoCertificateConfig wechatPayConfig) {
//        if (wechatPayConfig == null) {
//            return null;
//        }
//        return new RefundService.Builder().config(wechatPayConfig).build();
//    }
//
//    /**
//     * 微信支付通知解析器
//     */
//    @Bean
//    public NotificationParser notificationParser(RSAAutoCertificateConfig wechatPayConfig) {
//        if (wechatPayConfig == null) {
//            return null;
//        }
//        return new NotificationParser((NotificationConfig) wechatPayConfig);
//    }

    /**
     * 支付宝客户端
     */
    @Bean
    public AlipayClient alipayClient() {
//        if (!payProperties.getAlipay().isEnabled()) {
//            log.warn("支付宝支付未启用");
//            return null;
//        }

        return new DefaultAlipayClient(
                payProperties.getAlipay().getGatewayUrl(),
                payProperties.getAlipay().getAppId(),
                payProperties.getAlipay().getPrivateKey(),
                "json",
                "UTF-8",
                payProperties.getAlipay().getAlipayPublicKey(),
                "RSA2"
        );


    }

    private String readResourceFile(String path) throws Exception {
        if (path.startsWith("classpath:")) {
            path = path.substring(10);
        }
        ClassPathResource resource = new ClassPathResource(path);
        return FileCopyUtils.copyToString(new InputStreamReader(
                resource.getInputStream(), StandardCharsets.UTF_8));
    }
}