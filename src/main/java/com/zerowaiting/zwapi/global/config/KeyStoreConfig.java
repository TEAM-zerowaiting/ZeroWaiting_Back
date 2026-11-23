package com.zerowaiting.zwapi.global.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import javax.crypto.SecretKey;
import java.io.InputStream;
import java.security.*;
import java.security.cert.Certificate;

@Configuration
public class KeyStoreConfig {

    @Value("${keystore.path}")
    private String keystorePath;

    @Value("${keystore.password}")
    private String keystorePassword;

    @Value("${keystore.alias}")
    private String alias;

    @Bean
    public PrivateKey privateKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");

        try (InputStream is = new ClassPathResource(keystorePath).getInputStream()) {
            keyStore.load(is, keystorePassword.toCharArray());
        }

        return (PrivateKey) keyStore.getKey(alias, keystorePassword.toCharArray());
    }

    @Bean
    public PublicKey publicKey() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");

        try (InputStream is = new ClassPathResource(keystorePath).getInputStream()) {
            keyStore.load(is, keystorePassword.toCharArray());
        }

        // 1. 해당 alias에 연결된 인증서(Certificate)를 먼저 가져온다.
        Certificate certificate = keyStore.getCertificate(alias);

        // 2. 인증서를 통해 공개키 get
        return certificate.getPublicKey();
    }

    @Bean
    public KeyStore keyStore() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        Resource resource = new ClassPathResource(keystorePath);

        try (InputStream is = resource.getInputStream()) {
            keyStore.load(is, keystorePassword.toCharArray());
        }
        return keyStore;
    }

    @Bean
    public SecretKey masterAesKey(KeyStore keyStore,
                                  @Value("${keystore.alias.master}") String alias
    ) throws UnrecoverableEntryException, NoSuchAlgorithmException, KeyStoreException {

        // KeyStore에서 "master-aes-key"라는 별명의 대칭키를 꺼내옴
        KeyStore.PasswordProtection keyPassword = new KeyStore.PasswordProtection(keystorePassword.toCharArray());
        KeyStore.SecretKeyEntry entry = (KeyStore.SecretKeyEntry) keyStore.getEntry(alias, keyPassword);

        return entry.getSecretKey();
    }
}
