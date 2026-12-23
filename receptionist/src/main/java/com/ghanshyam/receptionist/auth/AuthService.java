package com.ghanshyam.receptionist.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ghanshyam.receptionist.auth.AuthDtos.*;
import com.ghanshyam.receptionist.business.Business;
import com.ghanshyam.receptionist.business.BusinessRepository;

@Service
public class AuthService {

    private final OwnerUserRepository users;
    private final BusinessRepository businesses;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwt;

    public AuthService(OwnerUserRepository users, BusinessRepository businesses,
                       PasswordEncoder passwordEncoder, JwtService jwt) {
        this.users = users;
        this.businesses = businesses;
        this.passwordEncoder = passwordEncoder;
        this.jwt = jwt;
    }

    /** Create the owner login for a business. Only allowed once per business. */
    @Transactional
    public AuthResponse register(RegisterRequest req) {
        Business business = businesses.findById(req.businessId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));

        if (users.existsByBusinessId(business.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This business already has an owner");
        }
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        OwnerUser user = users.save(new OwnerUser(business, email, passwordEncoder.encode(req.password())));
        return new AuthResponse(jwt.createToken(user.getId(), business.getId()), business.getId(), business.getName());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        OwnerUser user = users.findByEmail(req.email().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));

        Business business = user.getBusiness();
        return new AuthResponse(jwt.createToken(user.getId(), business.getId()), business.getId(), business.getName());
    }
}