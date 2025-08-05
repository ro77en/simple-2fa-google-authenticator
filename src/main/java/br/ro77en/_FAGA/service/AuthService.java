package br.ro77en._FAGA.service;

import br.ro77en._FAGA.model.User;
import br.ro77en._FAGA.model.UserRequestDTO;
import br.ro77en._FAGA.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jboss.aerogear.security.otp.Totp;
import org.jboss.aerogear.security.otp.api.Base32;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final GoogleAuthenticatorService googleAuthenticatorService;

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

    public String authenticate(UserRequestDTO requestDTO) {
        User user = userRepository.findByLogin(requestDTO.login())
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + requestDTO.login()));

        if (!user.getPassword().equals(requestDTO.password())) {
            throw new RuntimeException("Wrong login or password");
        }

        String qrCodeUrl = googleAuthenticatorService.generateQRUrl(user.getLogin(), user.getSecret());
        user.setQrCodeUrl(qrCodeUrl);

        return qrCodeUrl;

    }

    public User authenticate2FA(String login, String code) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + login));

        Totp totp = new Totp(user.getSecret());

        if (totp.verify(code)) {
            return user;
        }

        return null;
    }
}
