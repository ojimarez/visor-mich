package com.oi.documenter.visor.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oi.documenter.visor.dto.UserReqDTO;
import com.oi.documenter.visor.dto.UserRespDTO;
import com.oi.documenter.visor.dto.ValidateReqDTO;
import com.oi.documenter.visor.dto.ValidateRespDTO;
import com.oi.documenter.visor.service.UserService;
import com.oi.documenter.visor.util.JwtUtil;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "*")
public class UserController {

	@Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> altaUsuario(@RequestBody UserReqDTO req) {
    	UserRespDTO nuevoUsuario = userService.registerUser(req);
        return ResponseEntity.ok(nuevoUsuario);
    }

    @PostMapping("/login")
    public ResponseEntity<?> autenticar(@RequestBody ValidateReqDTO req) throws Exception {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getUserName(), req.getPassword())
            );
            
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getUserName(), req.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception ex) {
            throw new Exception("Nombre de usuario o contraseña incorrectos");
        }

        final String jwt = jwtUtil.generateToken(req.getUserName());
        ValidateRespDTO resp = userService.getDataByUserName(req.getUserName());
        resp.setResult(true);
        resp.setToken(jwt);
        return ResponseEntity.ok(resp);
    }
}
