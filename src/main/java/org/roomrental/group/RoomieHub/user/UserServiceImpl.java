package org.roomrental.group.RoomieHub.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.roomrental.group.RoomieHub.exception.ResourceNotFoundException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Transactional
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public User create(User user, UserRole role) {

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        user.setRole(role);

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException(
                    "User with email " + user.getEmail() + " already exists"
            );
        }

        if (userRepository.existsByPhoneNumber(user.getPhoneNumber())) {
            throw new IllegalArgumentException(
                    "User with phone number " + user.getPhoneNumber() + " already exists"
            );
        }

        User save = userRepository.save(user);

        log.debug("User created: {}", save);

        return save;
    }


    /**
     * Process Google / Keycloak OAuth user.
     *
     * The role is selected by the user before starting OAuth:
     *
     * OWNER  -> Become a host
     * RENTER -> Find a room
     */
    @Transactional
    @Override
    public User processOAuthUser(
            OAuth2User oAuth2User,
            String registrationId,
            UserRole role) {

        String email = oAuth2User.getAttribute("email");
        String providerId = oAuth2User.getAttribute("sub");

        String firstName = oAuth2User.getAttribute("given_name");
        String lastName = oAuth2User.getAttribute("family_name");
        String picture = oAuth2User.getAttribute("picture");

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "OAuth account does not provide an email"
            );
        }

        if (providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException(
                    "OAuth account does not provide a provider ID"
            );
        }

        if (role == null) {
            throw new IllegalArgumentException(
                    "Registration role is required"
            );
        }


        // =========================================================
        // 1. Find existing OAuth user
        // =========================================================

        Optional<User> existing =
                userRepository.findByProviderAndProviderId(
                        registrationId,
                        providerId
                );

        if (existing.isPresent()) {

            return updateExistingFromOAuth(
                    existing.get(),
                    oAuth2User
            );
        }


        // =========================================================
        // 2. Find existing local user by email
        // =========================================================

        Optional<User> userByEmail =
                userRepository.findByEmail(email);

        if (userByEmail.isPresent()) {

            User user = userByEmail.get();

            user.setProvider(registrationId);
            user.setProviderId(providerId);
            user.setIsVerified(true);
            user.setIsActive(true);

            if (firstName != null && !firstName.isBlank()) {
                user.setFirstName(firstName);
            }

            if (lastName != null) {
                user.setLastName(lastName);
            }

            if (picture != null) {
                user.setProfilePhotoUrl(picture);
            }

            /*
             * IMPORTANT:
             *
             * We do NOT change the existing user's role here.
             *
             * If the user was already OWNER, they stay OWNER.
             * If the user was already RENTER, they stay RENTER.
             */

            return userRepository.save(user);
        }


        // =========================================================
        // 3. Create new OAuth user
        // =========================================================

        User newUser = new User();

        newUser.setEmail(email);

        newUser.setProvider(registrationId);

        newUser.setProviderId(providerId);

        /*
         * IMPORTANT:
         *
         * Previously this was:
         *
         * newUser.setRole(UserRole.RENTER);
         *
         * Now we use the role selected during registration.
         */
        newUser.setRole(role);

        newUser.setIsVerified(true);

        newUser.setIsActive(true);


        // =========================================================
        // User name
        // =========================================================

        newUser.setFirstName(
                firstName != null && !firstName.isBlank()
                        ? firstName
                        : "User"
        );

        newUser.setLastName(
                lastName != null
                        ? lastName
                        : ""
        );


        // =========================================================
        // Profile photo
        // =========================================================

        newUser.setProfilePhotoUrl(picture);


        // =========================================================
        // OAuth users don't need a local password
        // =========================================================

        newUser.setPassword(null);


        User savedUser = userRepository.save(newUser);

        log.info(
                "OAuth user created: email={}, provider={}, role={}",
                email,
                registrationId,
                role
        );

        return savedUser;
    }

    @Transactional(readOnly = true)
    @Override
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    private User updateExistingFromOAuth(
            User user,
            OAuth2User oAuth2User) {

        String firstName =
                oAuth2User.getAttribute("given_name");

        String lastName =
                oAuth2User.getAttribute("family_name");

        String picture =
                oAuth2User.getAttribute("picture");


        if (firstName != null && !firstName.isBlank()) {
            user.setFirstName(firstName);
        }

        if (lastName != null) {
            user.setLastName(lastName);
        }

        if (picture != null) {
            user.setProfilePhotoUrl(picture);
        }

        user.setIsVerified(true);

        user.setIsActive(true);

        return userRepository.save(user);
    }


    // =============================================================
    // UPDATE USER
    // =============================================================

    @CacheEvict(value = "user.id", key = "#id")
    @Transactional
    @Override
    public User updateUser(Long id, User user) {

        User update = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User with id " + id + " not found"
                        )
                );

        update.setFirstName(user.getFirstName());

        update.setLastName(user.getLastName());

        update.setPassword(user.getPassword());

        update.setEmail(user.getEmail());

        update.setPhoneNumber(user.getPhoneNumber());

        update.setProfilePhotoUrl(
                user.getProfilePhotoUrl()
        );

        User save = userRepository.save(update);

        log.debug("User updated: {}", save);

        return save;
    }

    @Cacheable(value = "user.id", key = "#id")
    @Transactional(readOnly = true)
    @Override
    public User findById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User with id " + id + " not found"
                        )
                );
    }

    @CacheEvict(value = "user.id", key = "#id")
    @Transactional
    @Override
    public void deleteById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User with id " + id + " not found"
                        )
                );

        userRepository.delete(user);

        log.debug("User deleted: {}", id);
    }

    @Override
    public User updateActiveStatus(Long id, boolean isActive) {
        User user = findById(id);
        if (user == null) {
            throw new RuntimeException("User not found with id: " + id);
        }
        user.setIsActive(isActive);
        return userRepository.save(user);
    }
}