package org.roomrental.group.RoomieHub.auth;

import jakarta.servlet.http.HttpSession;
import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRepository;
import org.roomrental.group.RoomieHub.user.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @PostMapping("/oauth-role")
    public ResponseEntity<?> setOAuthRole(
            @RequestBody Map<String, String> request,
            HttpSession session
    ) {
        String roleValue = request.get("role");

        if (roleValue == null || roleValue.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "error", "Role is required"
                    )
            );
        }

        UserRole role;

        try {
            role = UserRole.valueOf(
                    roleValue.trim().toUpperCase()
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "error", "Invalid role"
                    )
            );
        }

        if (role != UserRole.OWNER &&
                role != UserRole.RENTER) {

            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(
                            Map.of(
                                    "success", false,
                                    "error",
                                    "Invalid registration role"
                            )
                    );
        }

        session.setAttribute(
                "registrationRole",
                role.name()
        );

        return ResponseEntity.ok(
                Map.of(
                        "success", true,
                        "role", role.name()
                )
        );
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(
            Authentication authentication
    ) {
        if (authentication == null ||
                !authentication.isAuthenticated()) {

            return ResponseEntity.ok(
                    Map.of("authenticated", false)
            );
        }

        String email = null;
        String name = authentication.getName();
        String username = null;
        String sub = null;
        String firstName = null;
        String lastName = null;

        if (authentication.getPrincipal()
                instanceof OAuth2User oauth2User) {

            email = oauth2User.getAttribute("email");
            name = oauth2User.getAttribute("name");
            username = oauth2User.getAttribute(
                    "preferred_username"
            );
            sub = oauth2User.getAttribute("sub");
            firstName = oauth2User.getAttribute(
                    "given_name"
            );
            lastName = oauth2User.getAttribute(
                    "family_name"
            );
        } else {
            email = authentication.getName();
        }

        if (email == null || email.isBlank()) {
            return ResponseEntity.status(
                    HttpStatus.UNAUTHORIZED
            ).body(
                    Map.of(
                            "authenticated", true,
                            "error",
                            "Authentication email not found"
                    )
            );
        }

        User user = userRepository
                .findByEmail(email)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(
                    HttpStatus.NOT_FOUND
            ).body(
                    Map.of(
                            "authenticated", true,
                            "error",
                            "User profile not found"
                    )
            );
        }

        Map<String, Object> response =
                new HashMap<>();

        response.put("authenticated", true);
        response.put("userId", user.getUserId());
        response.put("role", user.getRole().name());
        response.put("email", user.getEmail());

        response.put("firstName", user.getFirstName());
        response.put("lastName", user.getLastName());
        response.put("phoneNumber", user.getPhoneNumber());
        response.put("profilePhotoUrl", user.getProfilePhotoUrl());

        response.put("name", name);
        response.put("username", username);
        response.put("sub", sub);
        response.put("given_name", firstName);
        response.put("family_name", lastName);

        return ResponseEntity.ok(response);
    }
}
