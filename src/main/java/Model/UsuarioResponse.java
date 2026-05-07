package Model;

public class UsuarioResponse {
    private Long id;
    private String nombre;
    private String email;
    private String estado;
    private String fechaRegistro;

    // Getters
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getEstado() { return estado; }
    public String getFechaRegistro() { return fechaRegistro; }
}