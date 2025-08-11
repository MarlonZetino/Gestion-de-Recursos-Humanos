package proyectorrhh;
import java.util.Date;
public class Empleado {
    private int idEmpleado;
    private String DPI;
    private String nombres;
    private String apellidos;
    private String direccion;
    private String telefono;
    private String email;
    private String IGSS;
    private String NIT;
    private String telEmergencia;
    private String estadoCivil;
    private Date fechaNacimiento;
    private Date fechaContratacion;
    private String nivelAcademico;
    private String tituloObtenido;
    private String departamentoAsignado;
    private String puestoAsignado;
    private double salario;
    private int vacaciones;
    private Date ultimaActualizacionVacaciones;

    //CREAR UN EMPLEADO DESDE EL PANEL DE CONTRATACION
    public Empleado(int idEmpleado, String DPI, String nombres, String apellidos, String direccion, 
            String telefono, String email, String IGSS, String NIT, String telEmergencia, String estadoCivil, 
            Date fechaNacimiento, Date fechaContratación, String nivelAcademico, String tituloObtenido, 
            String departamentoAsignado, String puestoAsignado, double salario) {
        this.idEmpleado = idEmpleado;
        this.DPI = DPI;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.IGSS = IGSS;
        this.NIT = NIT;
        this.telEmergencia = telEmergencia;
        this.estadoCivil = estadoCivil;
        this.fechaNacimiento = fechaNacimiento;
        this.fechaContratacion = fechaContratación;
        this.nivelAcademico = nivelAcademico;
        this.tituloObtenido = tituloObtenido;
        this.departamentoAsignado = departamentoAsignado;
        this.puestoAsignado = puestoAsignado;
        this.salario = salario;
        this.vacaciones = 0;
        this.ultimaActualizacionVacaciones = fechaContratacion;
    }
    //CARGAR UN EMPLEADO DESDE EL ARCHIVO DE TEXTO
    public Empleado(int idEmpleado, String DPI, String nombres, String apellidos, String direccion, 
            String telefono, String email, String IGSS, String NIT, String telEmergencia, String estadoCivil, 
            Date fechaNacimiento, Date fechaContratación, String nivelAcademico, String tituloObtenido, 
            String departamentoAsignado, String puestoAsignado, double salario, int vacaciones, 
            Date ultimaActualizacionVacaciones) {
        this.idEmpleado = idEmpleado;
        this.DPI = DPI;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.IGSS = IGSS;
        this.NIT = NIT;
        this.telEmergencia = telEmergencia;
        this.estadoCivil = estadoCivil;
        this.fechaNacimiento = fechaNacimiento;
        this.fechaContratacion = fechaContratación;
        this.nivelAcademico = nivelAcademico;
        this.tituloObtenido = tituloObtenido;
        this.departamentoAsignado = departamentoAsignado;
        this.puestoAsignado = puestoAsignado;
        this.salario = salario;
        this.vacaciones = vacaciones;
        this.ultimaActualizacionVacaciones = ultimaActualizacionVacaciones;
    }
    public Empleado(){
        this.vacaciones = 0;
        this.ultimaActualizacionVacaciones = fechaContratacion;
    }
    public void actualizarVacaciones() {
        Date hoy = new Date();
        long mesesTrabajadosDesdeUltimaActualizacion = calcularMesesTrabajados(ultimaActualizacionVacaciones, hoy);

        if (mesesTrabajadosDesdeUltimaActualizacion > 0) {
            vacaciones += mesesTrabajadosDesdeUltimaActualizacion;
            ultimaActualizacionVacaciones = actualizarUltimaFecha(hoy, mesesTrabajadosDesdeUltimaActualizacion);
        }
    }
    private long calcularMesesTrabajados(Date desde, Date hasta) {
        long diferenciaMilisegundos = hasta.getTime() - desde.getTime();
        long diasTrabajados = diferenciaMilisegundos / (1000 * 60 * 60 * 24);
        return diasTrabajados / 30; // Aproximación de días en un mes
    }
    private Date actualizarUltimaFecha(Date hoy, long meses) {
        // Ajusta la fecha sumando los meses trabajados
        Date nuevaFecha = new Date(ultimaActualizacionVacaciones.getTime());
        nuevaFecha.setMonth(nuevaFecha.getMonth() + (int) meses); // Solo se suma al mes
        return nuevaFecha;
    }
    public Date getUltimaActualizacionVacaciones() {
        return ultimaActualizacionVacaciones;
    }
    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getDPI() {
        return DPI;
    }

    public void setDPI(String DPI) {
        this.DPI = DPI;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getIGSS() {
        return IGSS;
    }

    public void setIGSS(String IGSS) {
        this.IGSS = IGSS;
    }

    public String getNIT() {
        return NIT;
    }

    public void setNIT(String NIT) {
        this.NIT = NIT;
    }

    public String getTelEmergencia() {
        return telEmergencia;
    }

    public void setTelEmergencia(String telEmergencia) {
        this.telEmergencia = telEmergencia;
    }

    public String getEstadoCivil() {
        return estadoCivil;
    }

    public void setEstadoCivil(String estadoCivil) {
        this.estadoCivil = estadoCivil;
    }

    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Date getFechaContratacion() {
        return fechaContratacion;
    }

    public void setFechaContratacion(Date fechaContratación) {
        this.fechaContratacion = fechaContratación;
    }

    public String getNivelAcademico() {
        return nivelAcademico;
    }

    public void setNivelAcademico(String nivelAcademico) {
        this.nivelAcademico = nivelAcademico;
    }

    public String getTituloObtenido() {
        return tituloObtenido;
    }

    public void setTituloObtenido(String tituloObtenido) {
        this.tituloObtenido = tituloObtenido;
    }

    public String getDepartamentoAsignado() {
        return departamentoAsignado;
    }

    public void setDepartamentoAsignado(String departamentoAsignado) {
        this.departamentoAsignado = departamentoAsignado;
    }

    public String getPuestoAsignado() {
        return puestoAsignado;
    }

    public void setPuestoAsignado(String puestoAsignado) {
        this.puestoAsignado = puestoAsignado;
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        this.salario = salario;
    }
    public int getVacaciones() {
        return vacaciones;
    }
    public void setVacaciones(int vacaciones) {
        this.vacaciones = vacaciones;
    }
    public void setUltimaActualizacionVacaciones(Date vacaciones) {
        this.ultimaActualizacionVacaciones = vacaciones;
    }
}
