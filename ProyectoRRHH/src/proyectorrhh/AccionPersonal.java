package proyectorrhh;

import java.util.Date;

public class AccionPersonal {
    private int idAccion;
    private int idEmpleado;
    private String nombreEmpleado;
    private String tipoAccion;
    private String detalleAccion;
    private Date fechaAccion;

    public AccionPersonal(int idAccion, int idEmpleado,String nombreEmpleado, String tipoAccion, String detalleAccion, Date fechaAccion) {
        this.idAccion = idAccion;
        this.idEmpleado = idEmpleado;
        this.nombreEmpleado = nombreEmpleado;
        this.tipoAccion = tipoAccion;
        this.fechaAccion = fechaAccion;
        this.detalleAccion = detalleAccion;
    }
    
    public AccionPersonal() {
    }

    public String getNombreEmpleado() {
        return nombreEmpleado;
    }

    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
    }
    
    public int getIdAccion() {
        return idAccion;
    }

    public void setIdAccion(int idAccion) {
        this.idAccion = idAccion;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getTipoAccion() {
        return tipoAccion;
    }

    public void setTipoAccion(String tipoAccion) {
        this.tipoAccion = tipoAccion;
    }

    public Date getFechaAccion() {
        return fechaAccion;
    }

    public void setFechaAccion(Date fechaAccion) {
        this.fechaAccion = fechaAccion;
    }

    public String getDetalleAccion() {
        return detalleAccion;
    }

    public void setDetalleAccion(String detalleAccion) {
        this.detalleAccion = detalleAccion;
    }
    
}
