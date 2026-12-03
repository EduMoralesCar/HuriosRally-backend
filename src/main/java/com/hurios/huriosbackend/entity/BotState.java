package com.hurios.huriosbackend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Respaldo del estado del bot (horario, chats, pausas y enlaces). Una sola fila. */
@Entity
@Table(name = "bot_state")
public class BotState {
    @Id
    private Long id = 1L;

    @Column(nullable = false, length = 64)
    private String token;

    @Column(columnDefinition = "text")
    private String data;

    protected BotState() {
    }

    public BotState(String token) {
        this.token = token;
    }

    public String getToken() { return token; }
    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
}
