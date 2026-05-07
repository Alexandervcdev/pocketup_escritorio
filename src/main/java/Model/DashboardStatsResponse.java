package Model;

public class DashboardStatsResponse {
    private int totalUsuarios;
    private int movimientosHoy;
    private String nivelPromedio;
    private String estado;

    public int getTotalUsuarios() { return totalUsuarios; }
    public int getMovimientosHoy() { return movimientosHoy; }
    public String getNivelPromedio() { return nivelPromedio; }
    public String getEstado() { return estado; }
}
