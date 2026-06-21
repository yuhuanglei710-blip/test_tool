package com.testtool.common.util;

import com.testtool.common.config.AppProperties;
import com.testtool.common.exception.ServiceException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * 账号密码 AES 加密工具（ECB/PKCS5，密钥来自配置，不入库）。
 * 仅用于快捷访问模块的密码字段，禁止明文落库。
 */
@Component
@RequiredArgsConstructor
public class AesUtils {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";

    private final AppProperties appProperties;
    private SecretKeySpec keySpec;

    @PostConstruct
    public void init() {
        String key = appProperties.getCrypto().getAesKey();
        if (key == null || (key.length() != 16 && key.length() != 24 && key.length() != 32)) {
            throw new IllegalStateException("AES 密钥长度必须为 16/24/32 字节，请检查 test-tool.crypto.aes-key 配置");
        }
        this.keySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), ALGORITHM);
    }

    public String encrypt(String plainText) {
        if (plainText == null) {
            return null;
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            throw new ServiceException("密码加密失败");
        }
    }

    public String decrypt(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) {
            return cipherText;
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] decoded = Base64.getDecoder().decode(cipherText);
            return new String(cipher.doFinal(decoded), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new ServiceException("密码解密失败");
        }
    }
}
