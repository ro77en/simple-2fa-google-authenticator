package br.ro77en._FAGA.service;

import br.ro77en._FAGA.model.User;
import br.ro77en._FAGA.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import lombok.RequiredArgsConstructor;
import org.jboss.aerogear.security.otp.api.Base32;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    public User createUser(String login, String password) {
        userRepository.findByLogin(login)
                .orElseThrow(() -> new EntityExistsException("There is already an user with this login: " + login));

        String secret = Base32.random();

        User newUser = User.builder()
                .login(login)
                .password(password)
                .secret(secret)
                .build();

        return userRepository.save(newUser);
    }
}
