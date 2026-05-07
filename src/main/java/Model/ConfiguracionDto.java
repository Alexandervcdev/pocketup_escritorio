package Model;

public class ConfiguracionDto {

    private int xpPorNivel;
    private boolean mantenimientoActivo;
    private String tituloMantenimiento;
    private String mensajeMantenimiento;
    public ConfiguracionDto(int xpPorNivel, boolean mantenimientoActivo, String tituloMantenimiento, String mensajeMantenimiento) {
        this.xpPorNivel = xpPorNivel;
        this.mantenimientoActivo = mantenimientoActivo;
        this.tituloMantenimiento = tituloMantenimiento;
        this.mensajeMantenimiento = mensajeMantenimiento;
    }

    public int getXpPorNivel() { return xpPorNivel; }
    public void setXpPorNivel(int xpPorNivel) { this.xpPorNivel = xpPorNivel; }
    public boolean isMantenimientoActivo() { return mantenimientoActivo; }
    public void setMantenimientoActivo(boolean mantenimientoActivo) { this.mantenimientoActivo = mantenimientoActivo; }
    public String getTituloMantenimiento() { return tituloMantenimiento; }
    public void setTituloMantenimiento(String tituloMantenimiento) { this.tituloMantenimiento = tituloMantenimiento; }
    public String getMensajeMantenimiento() { return mensajeMantenimiento; }
    public void setMensajeMantenimiento(String mensajeMantenimiento) { this.mensajeMantenimiento = mensajeMantenimiento; }
}