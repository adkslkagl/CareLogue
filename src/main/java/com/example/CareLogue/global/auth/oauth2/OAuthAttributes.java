package com.example.CareLogue.global.auth.oauth2;

import com.example.CareLogue.domain.user.entity.Role;
import com.example.CareLogue.domain.user.entity.User;
import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Getter
public class OAuthAttributes {
    private Map<String, Object> attributes;
    private String nameAttributeKey;
    private String name;
    private String email;
    private String provider;
    private String providerId; // 👈 구글의 'sub' 값을 담을 곳

    @Builder
    public OAuthAttributes(Map<String, Object> attributes, String nameAttributeKey,
                           String name, String email, String provider, String providerId) { // 👈 1. 여기에 providerId 추가
        this.attributes = attributes;
        this.nameAttributeKey = nameAttributeKey;
        this.name = name;
        this.email = email;
        this.provider = provider;
        this.providerId = providerId; // 👈 2. 여기에 할당 추가
    }

    public static OAuthAttributes of(String registrationId, String userNameAttributeName, Map<String, Object> attributes) {
        return ofGoogle(userNameAttributeName, attributes);
    }

    private static OAuthAttributes ofGoogle(String userNameAttributeName, Map<String, Object> attributes) {
        return OAuthAttributes.builder()
                .name((String) attributes.get("name"))
                .email((String) attributes.get("email"))
                .provider("google")
                // 👈 3. 구글 원본 데이터(attributes)에서 'sub'를 꺼내서 빌더에 넣어줍니다!
                .providerId((String) attributes.get("sub"))
                .attributes(attributes)
                .nameAttributeKey(userNameAttributeName)
                .build();
    }

    public User toEntity() {
        return User.builder()
                .name(name)
                .email(email)
                .providerId(providerId) // 👈 4. 이제 여기서 안전하게 엔티티로 전달됩니다.
                .provider(provider)
                .role(Role.USER)
                .build();
    }
}