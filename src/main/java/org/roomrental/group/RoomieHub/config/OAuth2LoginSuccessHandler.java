package org.roomrental.group.RoomieHub.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.roomrental.group.RoomieHub.user.User;
import org.roomrental.group.RoomieHub.user.UserRole;
import org.roomrental.group.RoomieHub.user.UserService;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserService userService;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public OAuth2LoginSuccessHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        // =========================================================
        // MAKE SURE THIS IS AN OAUTH2 AUTHENTICATION
        // =========================================================

        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)
                || !(authentication.getPrincipal() instanceof OAuth2User oauth2User)) {

            response.sendRedirect(
                    "http://localhost:5173/login?error=oauth"
            );

            return;
        }

        // =========================================================
        // GET ROLE SELECTED BEFORE OAUTH LOGIN
        // =========================================================

        String roleValue =
                (String) request.getSession()
                        .getAttribute("registrationRole");

        if (roleValue == null || roleValue.isBlank()) {

            response.sendRedirect(
                    "http://localhost:5173/register?error=role"
            );

            return;
        }

        // =========================================================
        // CONVERT ROLE STRING TO USERROLE
        // =========================================================

        UserRole role;

        try {

            role = UserRole.valueOf(
                    roleValue.trim().toUpperCase()
            );

        } catch (IllegalArgumentException e) {

            response.sendRedirect(
                    "http://localhost:5173/register?error=role"
            );

            return;
        }

        // =========================================================
        // ONLY ALLOW RENTER / OWNER REGISTRATION
        // =========================================================

        if (role != UserRole.OWNER &&
                role != UserRole.RENTER) {

            response.sendRedirect(
                    "http://localhost:5173/register?error=role"
            );

            return;
        }

        // =========================================================
        // GET OAUTH PROVIDER
        // =========================================================

        String registrationId =
                oauthToken.getAuthorizedClientRegistrationId();

        // =========================================================
        // CREATE / UPDATE ROOMIEHUB USER
        // =========================================================

        User user = userService.processOAuthUser(
                oauth2User,
                registrationId,
                role
        );

        // =========================================================
        // GIVE SPRING SECURITY THE APPLICATION ROLE
        //
        // IMPORTANT:
        // KEEP oauth2User AS THE PRINCIPAL.
        //
        // This allows /api/auth/me to continue reading:
        // email
        // name
        // preferred_username
        // sub
        // given_name
        // family_name
        // =========================================================

        String authority =
                "ROLE_" + user.getRole().name();

        List<SimpleGrantedAuthority> authorities =
                List.of(
                        new SimpleGrantedAuthority(authority)
                );

        // =========================================================
        // CREATE NEW AUTHENTICATION
        // =========================================================

        UsernamePasswordAuthenticationToken newAuthentication =
                new UsernamePasswordAuthenticationToken(
                        oauth2User,
                        null,
                        authorities
                );

        // Keep OAuth2 authentication details
        newAuthentication.setDetails(
                authentication.getDetails()
        );

        // =========================================================
        // CREATE SECURITY CONTEXT
        // =========================================================

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(
                newAuthentication
        );

        SecurityContextHolder.setContext(context);

        // =========================================================
        // SAVE SECURITY CONTEXT INTO HTTP SESSION
        // =========================================================

        securityContextRepository.saveContext(
                context,
                request,
                response
        );

        // =========================================================
        // REMOVE TEMPORARY REGISTRATION ROLE
        // =========================================================

        request.getSession()
                .removeAttribute("registrationRole");

        // =========================================================
        // DEBUG LOG
        // =========================================================

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "OAuth login successful"
        );

        System.out.println(
                "RoomieHub User ID: "
                        + user.getUserId()
        );

        System.out.println(
                "RoomieHub User Email: "
                        + user.getEmail()
        );

        System.out.println(
                "User role: "
                        + user.getRole()
        );

        System.out.println(
                "Spring Security authority: "
                        + authority
        );

        System.out.println(
                "Authentication name: "
                        + newAuthentication.getName()
        );

        System.out.println(
                "OAuth email: "
                        + oauth2User.getAttribute("email")
        );

        System.out.println(
                "OAuth subject: "
                        + oauth2User.getAttribute("sub")
        );

        System.out.println(
                "Authorities: "
                        + newAuthentication.getAuthorities()
        );

        System.out.println(
                "=========================================="
        );

        // =========================================================
        // REDIRECT USER
        // =========================================================

        if (user.getRole() == UserRole.OWNER) {

            response.sendRedirect(
                    "http://localhost:5173/owner/onboarding"
            );

            return;
        }

        response.sendRedirect(
                "http://localhost:5173/"
        );
    }
}