package com.example.centraldeleads.model;

import java.io.Serializable;

// Implementamos Serializable para poder passar o objeto inteiro de uma tela para outra
public class Lead implements Serializable {
    private int id;
    private String nome;
    private String telefone;
    private String email;
    private String status;

    public Lead() {
    }

    public Lead(String nome, String telefone, String email, String status) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        // Isso dita como o Lead vai aparecer visualmente na lista da tela principal
        return nome + " (" + status + ")";
    }
}