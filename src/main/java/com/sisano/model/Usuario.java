package com.sisano.model;

public class Usuario {
    private int id;
    private String username;
    private String passwordHash;
    private String rol;
    private String nombreCompleto;
    private Integer idMedico;
    private Integer idPaciente;

    public Usuario() {}

    public Usuario(int id, String username, String passwordHash, String rol, String nombreCompleto) {
        this(id, username, passwordHash, rol, nombreCompleto, null, null);
    }

    public Usuario(int id, String username, String passwordHash, String rol, String nombreCompleto, Integer idMedico, Integer idPaciente) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.nombreCompleto = nombreCompleto;
        this.idMedico = idMedico;
        this.idPaciente = idPaciente;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public Integer getIdMedico() { return idMedico; }
    public void setIdMedico(Integer idMedico) { this.idMedico = idMedico; }

    public Integer getIdPaciente() { return idPaciente; }
    public void setIdPaciente(Integer idPaciente) { this.idPaciente = idPaciente; }

    @Override
    public String toString() { return username; }
}