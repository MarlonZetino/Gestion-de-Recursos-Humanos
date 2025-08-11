package proyectorrhh;

import java.util.Date;

public class MovimientoPersonal {
    private int idMovimiento;
    private int idEmpleado;
    private String departamentoAnterior;
    private String puestoAnterior;
    private double salarioAnterior;
    private String motivo;
    private Date fechaMovimiento;
    private String nuevoDepartamento;
    private String nuevoPuesto;
    private double nuevoSalario;
    private String estadoActual;

    // Constructor
    public MovimientoPersonal(int idMovimiento, int idEmpleado, String departamentoAnterior, String puestoAnterior,
                              double salarioAnterior, String motivo, Date fechaMovimiento, String nuevoDepartamento,
                              String nuevoPuesto, double nuevoSalario, String estadoActual) {
        this.idMovimiento = idMovimiento;
        this.idEmpleado = idEmpleado;
        this.departamentoAnterior = departamentoAnterior;
        this.puestoAnterior = puestoAnterior;
        this.salarioAnterior = salarioAnterior;
        this.motivo = motivo;
        this.fechaMovimiento = fechaMovimiento;
        this.nuevoDepartamento = nuevoDepartamento;
        this.nuevoPuesto = nuevoPuesto;
        this.nuevoSalario = nuevoSalario;
        this.estadoActual = estadoActual;
    }

    public MovimientoPersonal() {  
    }

    public int getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(int idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getDepartamentoAnterior() {
        return departamentoAnterior;
    }

    public void setDepartamentoAnterior(String departamentoAnterior) {
        this.departamentoAnterior = departamentoAnterior;
    }

    public String getPuestoAnterior() {
        return puestoAnterior;
    }

    public void setPuestoAnterior(String puestoAnterior) {
        this.puestoAnterior = puestoAnterior;
    }

    public double getSalarioAnterior() {
        return salarioAnterior;
    }

    public void setSalarioAnterior(double salarioAnterior) {
        this.salarioAnterior = salarioAnterior;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Date getFechaMovimiento() {
        return fechaMovimiento;
    }

    public void setFechaMovimiento(Date fechaMovimiento) {
        this.fechaMovimiento = fechaMovimiento;
    }

    public String getNuevoDepartamento() {
        return nuevoDepartamento;
    }

    public void setNuevoDepartamento(String nuevoDepartamento) {
        this.nuevoDepartamento = nuevoDepartamento;
    }

    public String getNuevoPuesto() {
        return nuevoPuesto;
    }

    public void setNuevoPuesto(String nuevoPuesto) {
        this.nuevoPuesto = nuevoPuesto;
    }

    public double getNuevoSalario() {
        return nuevoSalario;
    }

    public void setNuevoSalario(double nuevoSalario) {
        this.nuevoSalario = nuevoSalario;
    }

    public String getEstadoActual() {
        return estadoActual;
    }

    public void setEstadoActual(String estadoActual) {
        this.estadoActual = estadoActual;
    }
    
    
}
