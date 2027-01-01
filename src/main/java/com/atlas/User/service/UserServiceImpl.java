package com.atlas.User.service;

import com.atlas.common.exception.ForbiddenActionException;
import lombok.RequiredArgsConstructor;
import com.atlas.User.domain.Role;
import com.atlas.User.domain.User;
import com.atlas.User.dto.mapper.UserMapper;
import com.atlas.User.dto.request.UserRequest;
import com.atlas.User.dto.response.UserResponse;
import com.atlas.User.repository.UserRepository;
import com.atlas.User.service.IUserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User findById(UUID id) {
        return userRepository.findById(id).orElseThrow(() ->
                new RuntimeException("user not found with id " + id));
    }

    @Override
    @Transactional
    public UserResponse createUser(UserRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new IllegalArgumentException("Username already taken: " + request.username());
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.passwordHash()));
        user.setFullName(request.fullName());
        user.setActive(true);
        user.setRole(
                request.role() == null
                        ? Role.GUEST
                        : request.role()
        );

        User saved = save(user);
        return UserMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public UserResponse updateUser(UUID id, UserRequest request) {
        User user = findByIdInternal(id);

        if (!user.getUsername().equals(request.username())
                && userRepository.findByUsername(request.username()).isPresent()) {
            throw new IllegalArgumentException("Username already taken: " + request.username());
        }

        // role is intentionally NOT touched here - use setRole() instead.
        user.setUsername(request.username());
        user.setFullName(request.fullName());

        User saved = save(user);
        return UserMapper.toResponse(saved);
    }

    //TODO BUG TO fix : super admin can change it's role!
    @Override
    @Transactional
    public UserResponse setRole(UUID id, Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role must not be null");
        }

        User user = findByIdInternal(id);

        // Block demoting/changing an existing SUPER_ADMIN
        if (user.getRole() == Role.SUPER_ADMIN || role == Role.ADMIN) {
            throw new ForbiddenActionException("Cannot change role of a SUPER_ADMIN user");
        }

        // block promoting anyone to SUPER_ADMIN via this endpoint
        if (role == Role.SUPER_ADMIN)  {
            throw new ForbiddenActionException("Cannot assign SUPER_ADMIN role");
        }

        // no-op if the role is unchanged
        if (user.getRole() == role) {
            return UserMapper.toResponse(user);
        }

        user.setRole(role);
        User saved = save(user);
        return UserMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void resetPassword(UUID id, String newPassword) {
        User user = findByIdInternal(id);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    //FIX : super admin cant desactive it self
    @Override
    @Transactional
    public User deactivateUser(UUID id) {
        User user = findByIdInternal(id);
        if(user.getRole() != Role.SUPER_ADMIN) {
            user.setActive(false);
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public User activateUser(UUID id) {
        User user = findByIdInternal(id);
        user.setActive(true);
        return userRepository.save(user);
    }


    @Override
    public User findByUserName(String username) {
        return userRepository.findByUsername(username).orElseThrow( () ->
                new RuntimeException("user not found" + username));
    }

//     Internal lookup without the @PreAuthorize on findById, so that
//     other secured methods above (updateUser, setRole, etc.) don't get
//     blocked by findById's own separate authorization check.

    private User findByIdInternal(UUID id) {
        return userRepository.findById(id).orElseThrow(() ->
                new RuntimeException("user not found with id " + id));
    }

    private User save(User user) {
        User saved = userRepository.save(user);
        UUID savedId = saved.getId();
        if (savedId == null) {
            throw new IllegalStateException("Saved user has no ID");
        }
        return findByIdInternal(savedId);
    }
}
