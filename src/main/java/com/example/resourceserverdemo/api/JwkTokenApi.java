package com.example.resourceserverdemo.api;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.interfaces.RSAPrivateKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("/api/jwk")
public class JwkTokenApi implements JwkTokenApiDoc
{

    @Autowired
    private JWKSet jwkSet;

    @Override
    @GetMapping("/token")
    public ApiBody<String> generateJwkToken() throws JOSEException
    {
        // 获取第一个RSA密钥
        RSAKey rsaKey = (RSAKey) jwkSet.getKeys().getFirst();
        RSAPrivateKey privateKey = rsaKey.toRSAPrivateKey();

        // 创建JWT声明集
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject("user")
                .issuer("http://localhost:8080")
                .expirationTime(Date.from(Instant.now().plusSeconds(300))) // 5分钟过期
                .issueTime(new Date())
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", "message.read")
                .build();

        // 创建JWS头部
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .keyID(rsaKey.getKeyID())
                .build();

        // 创建签名JWT
        SignedJWT signedJWT = new SignedJWT(header, claimsSet);

        // 创建签名器并签名
        JWSSigner signer = new RSASSASigner(privateKey);
        signedJWT.sign(signer);

        return ApiBody.success(signedJWT.serialize());
    }

    @Override
    @GetMapping("/jwk-set")
    public String getJwkSet()
    {
        return jwkSet.toString();
    }
}