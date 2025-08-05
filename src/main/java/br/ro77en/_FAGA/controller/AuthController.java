package br.ro77en._FAGA.controller;

import br.ro77en._FAGA.model.*;
import br.ro77en._FAGA.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> createUser(@RequestBody UserRequestDTO requestDTO) {
        User newUser = authService.createUser(requestDTO.login(), requestDTO.password());
        UserResponseDTO responseDTO = modelMapper.map(newUser, UserResponseDTO.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> authenticate(@RequestBody UserRequestDTO requestDTO) {
        String qrCodeUrl = authService.authenticate(requestDTO);
        return ResponseEntity.ok(new LoginResponseDTO(qrCodeUrl));
    }

    @PostMapping("/login/2fa")
    public ResponseEntity<String> verifyCode(@RequestBody User2FARequestDTO verificationRequest) {
        User user = authService.authenticate2FA(verificationRequest.login(), verificationRequest.code());

        if (user != null) {
            return ResponseEntity.ok("2FA Auth successfull!");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid 2FA code.");
        }
    }

}
