package com.forumhub.controller;

import com.forumhub.dto.LoginRequest;
import com.forumhub.dto.TokenResponse;
import com.forumhub.model.Usuario;
import com.forumhub.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
public class AutenticacaoController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @PostMapping
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest request) {
        // Criar token de autenticacao com login e senha
        UsernamePasswordAuthenticationToken authToken =
            new UsernamePasswordAuthenticationToken(request.getLogin(), request.getSenha());

        // Autenticar o usuario (Spring Security faz a validacao)
        Authentication authentication = authenticationManager.authenticate(authToken);

        // Obter o usuario autenticado
        Usuario usuario = (Usuario) authentication.getPrincipal();

        // Gerar o token JWT
        String token = tokenService.gerarToken(usuario);

        // Retornar o token na resposta
        return ResponseEntity.ok(new TokenResponse(token));
    }

}

