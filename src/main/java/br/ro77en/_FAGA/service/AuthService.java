package br.ro77en._FAGA.service;

import br.ro77en._FAGA.model.User;
import br.ro77en._FAGA.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jboss.aerogear.security.otp.api.Base32;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    @Transactional
    public User createUser(String login, String password) {
        if (userRepository.findByLogin(login).isEmpty()) {
            String secret = Base32.random();

            User newUser = User.builder()
                    .login(login)
                    .password(password)
                    .secret(secret)
                    .build();

            return userRepository.save(newUser);
        }

        throw new EntityExistsException("There is already an user with this login: " + login);
    }
}
