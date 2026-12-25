package com.utkarsh.tradecurse.service;

import com.utkarsh.tradecurse.entity.UserModel;
import com.utkarsh.tradecurse.repository.UserRepo;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final WalletService walletService;

    public AuthService(UserRepo userRepo, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService, WalletService walletService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.walletService = walletService;
    }

    public ResponseEntity<?> register(UserModel user) {
        if(userRepo.findByUsername(user.getUsername()).isPresent()){
            return ResponseEntity.status(409).body("user already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        UserModel savedUser=userRepo.save(user);
        walletService.createWallet(savedUser);
        return ResponseEntity.ok(savedUser);
    }

    public ResponseEntity<?> login(UserModel user) {
        Authentication authentication= authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(),user.getPassword()));
        String token=jwtService.generate(user);
        return ResponseEntity.ok().body(token);
    }
}
