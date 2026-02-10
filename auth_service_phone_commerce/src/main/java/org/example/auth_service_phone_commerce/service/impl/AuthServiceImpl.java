package org.example.auth_service_phone_commerce.service.impl;

import org.example.auth_service_phone_commerce.dto.LoginRequest;
import org.example.auth_service_phone_commerce.dto.TokenResponse;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.springframework.beans.factory.annotation.Value;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.auth_service_phone_commerce.client.UserClient;
import org.example.auth_service_phone_commerce.dto.RegistrationRequest;
import org.example.auth_service_phone_commerce.dto.UserInformationForUserService;
import org.example.auth_service_phone_commerce.service.AuthService;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final Keycloak keycloak;
    private final UserClient userClient;

    @Value("${keycloak.auth-server-url}")
    private String authServerUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.resource}")
    private String clientId;

    @Value("${keycloak.credentials.secret}")
    private String clientSecret;

    String tokenUrl = "http://localhost:8180/realms/phone_ecommerce/protocol/openid-connect/token";


    @Override
    public String createUser(RegistrationRequest request) {
        String userId = null;

        UserRepresentation user = new UserRepresentation();
        user.setEnabled(true);
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setTemporary(false);
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.getPassword());
        user.setCredentials(Collections.singletonList(credential));

        try {
            Response response = keycloak.realm(realm).users().create(user);
            if (response.getStatus() != 201) {
                String errorMessage = response.readEntity(String.class);
                log.error("Create user error {}", errorMessage);
                throw new RuntimeException("Không thể tạo User trong Keycloak");
            } else {
                String location = response.getHeaderString("Location");
                if (location == null) {
                    throw new RuntimeException("Can't get location from Keycloak");
                }
                userId = location.substring(location.lastIndexOf("/") + 1);

                log.info("Using realm = {}", realm);

                keycloak.realm(realm)
                        .clients()
                        .findAll()
                        .forEach(c -> log.info("Client = {}", c.getClientId()));

                // 1. find client backend
                List<ClientRepresentation> clients =
                        keycloak.realm(realm)
                                .clients()
                                .findByClientId("backend");

                if (clients.isEmpty()) {
                    throw new RuntimeException("Client not found in Keycloak: backend");
                }

                String clientUuid = clients.get(0).getId();

                // 2. get USER role
                RoleRepresentation userRole =
                        keycloak.realm(realm)
                                .clients()
                                .get(clientUuid)
                                .roles()
                                .get("USER")
                                .toRepresentation();

                // 3. assign role
                keycloak.realm(realm)
                        .users()
                        .get(userId)
                        .roles()
                        .clientLevel(clientUuid)
                        .add(List.of(userRole));


                UserInformationForUserService information = new UserInformationForUserService();
                information.setUserId(userId);
                information.setEmail(request.getEmail());
                information.setUsername(request.getUsername());
                information.setAddress(request.getAddress());
                information.setPhone(request.getPhone());
                information.setFullName(request.getFullName());

                userClient.createUserInUserService(information);

                return userId;
            }
        }catch (Exception e) {
            if ((userId != null)) {
                keycloak.realm(realm).users().get(userId).remove();
                log.warn("Rollback Keycloak user {}", userId);
            }
            throw e;
        }
    }

    @Override
    public TokenResponse login(LoginRequest loginRequest) {
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("username", loginRequest.getUsername());
        body.add("password", loginRequest.getPassword());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);

        try {
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<TokenResponse> response =
                    restTemplate.postForEntity(
                            tokenUrl,
                            request,
                            TokenResponse.class
                    );

            return response.getBody();

        } catch (Exception e) {
            log.error("Login failed", e);
            throw new RuntimeException("Wrong username or password");
        }
    }

}
