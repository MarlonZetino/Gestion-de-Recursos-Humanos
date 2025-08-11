package proyectorrhh;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class Ausencias {
    int idEmpleado;
    String nombre;
    String departamento;
    Date fechaInicio;
    Date fechaFinal;
    String motivo;

    public Ausencias(int idEmpleado, String nombre, String departamento, Date fechaInicio, Date fechaFinal, String motivo) {
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.departamento = departamento;
        this.fechaInicio = fechaInicio;
        this.fechaFinal = fechaFinal;
        this.motivo = motivo;
    }

    public Ausencias() {
        
    }
    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFinal() {
        return fechaFinal;
    }

    public void setFechaFinal(Date fechaFinal) {
        this.fechaFinal = fechaFinal;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
    
    public static void CrearAusencia(int idEmpleado, String nombre, String depto, Date fechaInicio, Date fechaFinal, String motivo) {
        String rutaArchivoAusencias;
        rutaArchivoAusencias = "C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Archivos de Texto\\Ausencias.txt";
        Ausencias nuevaAusencia = new Ausencias(idEmpleado, nombre, depto, fechaInicio, fechaFinal, motivo);
        GuardarNuevaAusencia(nuevaAusencia, rutaArchivoAusencias);
    }
    
    public static ArrayList<Ausencias> leerAusenciasDesdeArchivo(String nombreArchivo) {
        ArrayList<Ausencias> listaAusencias = new ArrayList<>();
        SimpleDateFormat formatoFecha = new SimpleDateFormat("d/MM/yyyy");

        try (BufferedReader br = new BufferedReader(new FileReader(nombreArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {

                String[] datos = linea.split("\\|");

                Date fechaInicio = formatoFecha.parse(datos[3]);
                Date fechaFinal = formatoFecha.parse(datos[4]);

                 Ausencias ausencia = new Ausencias(
                    Integer.parseInt(datos[0]),   // Id empleado
                    datos[1],                     // Nombre
                    datos[2],                     // Departamento
                    fechaInicio,                  // Fecha de salida
                    fechaFinal,                   // Fecha movimiento
                    datos[5]                      // Motivo
                );

                listaAusencias.add(ausencia);
            }
        } catch (IOException | ParseException e) {
            e.printStackTrace();
        }
        return listaAusencias;
    }
    
    private static void GuardarNuevaAusencia(Ausencias ausencia, String rutaArchivo) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(rutaArchivo, true))) {

            SimpleDateFormat sdf = new SimpleDateFormat("d/MM/yyyy");

            String linea = ausencia.getIdEmpleado() + "|" +
                           ausencia.getNombre() + "|" +
                           ausencia.getDepartamento() + "|" +
                           sdf.format(ausencia.getFechaInicio()) + "|" +
                           sdf.format(ausencia.getFechaFinal()) + "|" +
                           ausencia.getMotivo();

            writer.write(linea);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}
