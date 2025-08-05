package br.ro77en._FAGA.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class GoogleAuthenticatorService {

    private final Logger logger = LoggerFactory.getLogger(GoogleAuthenticatorService.class);

    private static final String QR_PREFIX = "https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=";

    public GoogleAuthenticatorService() {
    }

    public String generateQRUrl(String login, String secret) {
        logger.info("Secret: {}", secret);

        try {
            return QR_PREFIX + URLEncoder.encode(String.format(
                    "otpauth://totp/%s?secret=%s&issuer=ro77en",
                    login, secret),
                    StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "Error: " + e;
        }
    }


}
