package com.hurios.huriosbackend.controller;

import com.hurios.huriosbackend.entity.BotState;
import com.hurios.huriosbackend.repository.BotStateRepository;
import com.hurios.huriosbackend.repository.ChatSaleRepository;
import com.hurios.huriosbackend.service.AdminGuard;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Map;

@RestController
@RequestMapping("/api/bot")
public class BotController {
    private static final int MAX_RESPALDO = 5_000_000;

    private final AdminGuard adminGuard;
    private final BotStateRepository botStateRepository;
    private final ChatSaleRepository chatSaleRepository;

    public BotController(AdminGuard adminGuard, BotStateRepository botStateRepository,
                         ChatSaleRepository chatSaleRepository) {
        this.adminGuard = adminGuard;
        this.botStateRepository = botStateRepository;
        this.chatSaleRepository = chatSaleRepository;
    }

    /** Lo usa el servicio ML para validar la sesión de quien abre el panel. */
    @GetMapping("/verificar")
    public ResponseEntity<?> verificar(Authentication authentication) {
        if (!adminGuard.esAdmin(authentication)) return prohibido();
        return ResponseEntity.ok(Map.of("admin", true));
    }

    /** Clave con la que el bot respalda su estado. Solo se entrega a un administrador. */
    @PostMapping("/token")
    public synchronized ResponseEntity<?> token(Authentication authentication) {
        if (!adminGuard.esAdmin(authentication)) return prohibido();
        BotState estado = botStateRepository.findById(1L).orElseGet(() -> {
            byte[] bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
            return botStateRepository.save(new BotState(HexFormat.of().formatHex(bytes)));
        });
        return ResponseEntity.ok(Map.of("token", estado.getToken()));
    }

    @GetMapping("/estado")
    public ResponseEntity<?> leerEstado(@RequestHeader(value = "X-Bot-Token", required = false) String token) {
        BotState estado = autorizado(token);
        if (estado == null) return prohibido();
        if (estado.getData() == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(estado.getData());
    }

    @PutMapping("/estado")
    public ResponseEntity<?> guardarEstado(@RequestHeader(value = "X-Bot-Token", required = false) String token,
                                           @RequestBody String data) {
        BotState estado = autorizado(token);
        if (estado == null) return prohibido();
        if (data.length() > MAX_RESPALDO) return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
        estado.setData(data);
        botStateRepository.save(estado);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ventas")
    public ResponseEntity<?> ventas(Authentication authentication) {
        if (!adminGuard.esAdmin(authentication)) return prohibido();
        return ResponseEntity.ok(chatSaleRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    private BotState autorizado(String token) {
        if (token == null) return null;
        return botStateRepository.findById(1L)
                .filter(e -> MessageDigest.isEqual(
                        e.getToken().getBytes(StandardCharsets.UTF_8),
                        token.getBytes(StandardCharsets.UTF_8)))
                .orElse(null);
    }

    private ResponseEntity<?> prohibido() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Solo administradores."));
    }
}
