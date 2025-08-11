package proyectorrhh;

import java.util.Date;

public class Contratacion {
    private int idContrato;
    private int idEmpleado;
    private String nombre;
    private Date fechaContrato;
    private String tipoContrato;
    private String duracionContrato;
    private Double salario;
    private Date fechaFinalContrato;

    public Contratacion(int idContrato, int idEmpleado, String nombre, Date fechaContrato, String tipoContrato, String duracionContrato, Double salario) {
        this.idContrato = idContrato;
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.fechaContrato = fechaContrato;
        this.duracionContrato = duracionContrato;
        this.tipoContrato = tipoContrato;
        this.salario = salario;
        this.fechaFinalContrato = null;
    }
    public Contratacion(int idContrato, int idEmpleado, String nombre, Date fechaContrato, String tipoContrato, String duracionContrato, Double salario, Date fechaFinal) {
        this.idContrato = idContrato;
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.fechaContrato = fechaContrato;
        this.duracionContrato = duracionContrato;
        this.tipoContrato = tipoContrato;
        this.salario = salario;
        this.fechaFinalContrato = fechaFinal;
    }
    
    public Contratacion() { }
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Date getFechaFinalContrato() {
        return fechaFinalContrato;
    }

    public void setFechaFinalContrato(Date fechaFinalContrato) {
        this.fechaFinalContrato = fechaFinalContrato;
    }
    
    public int getIdContrato() {
        return idContrato;
    }

    public void setIdContrato(int idContrato) {
        this.idContrato = idContrato;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public Date getFechaContrato() {
        return fechaContrato;
    }

    public void setFechaContrato(Date fechaContrato) {
        this.fechaContrato = fechaContrato;
    }

    public String getDuracionContrato() {
        return duracionContrato;
    }

    public void setDuracionContrato(String duracionContrato) {
        this.duracionContrato = duracionContrato;
    }

    public String getTipoContrato() {
        return tipoContrato;
    }

    public void setTipoContrato(String tipoContrato) {
        this.tipoContrato = tipoContrato;
    }

    public Double getSalario() {
        return salario;
    }

    public void setSalario(Double salario) {
        this.salario = salario;
    }
    /*public static ArrayList<Contratacion> leerContratosDesdeArchivo() {
        String nombreArchivo;
        nombreArchivo = 
                "C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Archivos de Texto\\Contrataciones.txt";

        ArrayList<Contratacion> listaContratos = new ArrayList<>();
        SimpleDateFormat formatoFecha = new SimpleDateFormat("d/MM/yyyy");

        try (BufferedReader br = new BufferedReader(new FileReader(nombreArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {

                String[] datos = linea.split("\\|");

                Date fechaContrato = formatoFecha.parse(datos[2]);

                 Contratacion contrato = new Contratacion(
                    Integer.parseInt(datos[0]),   // Id Contrato
                    Integer.parseInt(datos[1]),   // Id Empleadp
                    fechaContrato,                // Fecha del contrato
                    datos[3],                     // Tipo
                    datos[4],                     // Duracion
                    Double.parseDouble(datos[5])  // Salario
                );

                listaContratos.add(contrato);
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
        return listaContratos;
    }*/
}
