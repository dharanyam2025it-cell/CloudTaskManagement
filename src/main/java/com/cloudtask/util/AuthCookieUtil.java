package com.cloudtask.util;

import com.cloudtask.model.User;
import com.cloudtask.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Component
public class AuthCookieUtil {

    public static final String COOKIE_NAME = "CLOUDTASK_AUTH";
    private static final String SECRET = "ZeroOriginHackathon2026CloudTaskSecretKey12345";
    private static final String HMAC_ALGO = "HmacSHA256";

    private final UserService userService;

    public AuthCookieUtil(UserService userService) {
        this.userService = userService;
    }

    public void setAuthCookie(HttpServletResponse response, User user) {
        String payload = user.getId() + ":" + user.getUsername();
        String signature = sign(payload);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString((payload + ":" + signature).getBytes(StandardCharsets.UTF_8));

        Cookie cookie = new Cookie(COOKIE_NAME, token);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(7 * 24 * 60 * 60); // 7 days
        response.addCookie(cookie);
    }

    public void clearAuthCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(COOKIE_NAME, "");
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

    public Optional<User> getAuthenticatedUser(HttpServletRequest request) {
        // First check session
        Object sessionUser = request.getSession().getAttribute("currentUser");
        if (sessionUser instanceof User user) {
            return Optional.of(user);
        }

        // Check stateless signed cookie (enables seamless Nginx round-robin across instances)
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (COOKIE_NAME.equals(cookie.getName())) {
                    try {
                        String raw = new String(Base64.getUrlDecoder().decode(cookie.getValue()), StandardCharsets.UTF_8);
                        String[] parts = raw.split(":");
                        if (parts.length == 3) {
                            Long userId = Long.parseLong(parts[0]);
                            String username = parts[1];
                            String signature = parts[2];

                            String expectedSignature = sign(userId + ":" + username);
                            if (expectedSignature.equals(signature)) {
                                Optional<User> userOpt = userService.findById(userId);
                                userOpt.ifPresent(u -> request.getSession().setAttribute("currentUser", u));
                                return userOpt;
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return Optional.empty();
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            SecretKeySpec secretKey = new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), HMAC_ALGO);
            mac.init(secretKey);
            byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("Error signing auth token", e);
        }
    }
}
