package Model;

public class CategoriaDto {
    private Long id;
    private String nombre;
    private String icono;
    private String color;

    // Constructor para cuando enviamos una nueva
    public CategoriaDto(String nombre, String icono, String color) {
        this.nombre = nombre;
        this.icono = icono;
        this.color = color;
    }

    // Getters
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getIcono() { return icono; }
    public String getColor() { return color; }
}
