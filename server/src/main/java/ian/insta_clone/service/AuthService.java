package ian.insta_clone.service;

import ian.insta_clone.dto.request.LoginRequest;
import ian.insta_clone.dto.request.RegisterRequest;
import ian.insta_clone.dto.response.AuthResponse;
import ian.insta_clone.dto.response.UserResponse;
import ian.insta_clone.entity.User;
import ian.insta_clone.exception.DuplicateResourceException;
import ian.insta_clone.repository.UserRepository;
import ian.insta_clone.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenProvider jwtTokenProvider;

  public AuthService(
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      JwtTokenProvider jwtTokenProvider) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtTokenProvider = jwtTokenProvider;
  }

  @Transactional
  public AuthResponse register(RegisterRequest request) {
    if (userRepository.existsByUsername(request.username())) {
      throw new DuplicateResourceException("Username already taken");
    }
    if (userRepository.existsByEmail(request.email())) {
      throw new DuplicateResourceException("Email already registered");
    }

    User user = new User();
    user.setUsername(request.username());
    user.setEmail(request.email());
    user.setPasswordHash(passwordEncoder.encode(request.password()));
    user.setDisplayName(request.displayName());
    user = userRepository.save(user);

    String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
    return new AuthResponse(token, UserResponse.from(user));
  }

  public AuthResponse login(LoginRequest request) {
    User user =
        userRepository
            .findByEmail(request.email())
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new IllegalArgumentException("Invalid email or password");
    }

    String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
    return new AuthResponse(token, UserResponse.from(user));
  }
}
