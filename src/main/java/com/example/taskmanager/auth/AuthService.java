package com.example.taskmanager.auth;

import com.example.taskmanager.exception.DuplicateEmailException;
import com.example.taskmanager.security.JwtService;
import com.example.taskmanager.user.Role;
import com.example.taskmanager.user.User;
import com.example.taskmanager.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		String email = request.email().toLowerCase();
		if (userRepository.existsByEmail(email)) {
			throw new DuplicateEmailException("Email is already registered");
		}
		User user = User.builder()
				.email(email)
				.password(passwordEncoder.encode(request.password()))
				.role(Role.USER)
				.build();
		userRepository.save(user);
		return AuthResponse.bearer(jwtService.generateToken(user));
	}

	public AuthResponse login(LoginRequest request) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password())
		);
		User user = userRepository.findByEmail(request.email().toLowerCase())
				.orElseThrow();
		return AuthResponse.bearer(jwtService.generateToken(user));
	}
}
