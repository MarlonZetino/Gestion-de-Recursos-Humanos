package proyectorrhh;

import Conexion.Conexion;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;
import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public final class PanelReportes extends javax.swing.JPanel {
    
        private final String tipoDeUsuario;
        
        ArrayList<Contratacion> listaContratos;
        ArrayList<Empleado> listaEmpleados;
        ArrayList<Ausencias> listaAusencias;
        
    public PanelReportes(String tipoUsuario) {
        initComponents();
        
        tipoDeUsuario = tipoUsuario;        
        validarUsuario(tipoDeUsuario);
        boxReportes.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"", "Movimientos del personal",
                    "Empleados por departamento", "Ausencias y vacaciones", "Contrataciones recientes"}));
        boxDepartamento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Recursos Humanos", "Contabilidad", 
                    "Ventas", "Producción"}));
        
        boxReportes.addActionListener((java.awt.event.ActionEvent evt) -> {
            String seleccion = (String) boxReportes.getSelectedItem();
            if (seleccion.equals("Empleados por departamento")) {
                boxDepartamento.setEnabled(true);
            } else {
                boxDepartamento.setEnabled(false);
                boxDepartamento.setSelectedIndex(0);
            }
        });   
        
        btnBuscarArchivo.addActionListener((ActionEvent e) -> {
            JFileChooser fileChooser = new JFileChooser();
            
            File rutaInicial = new File("C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Reportes\\"); // Cambia a la ruta que necesites
            fileChooser.setCurrentDirectory(rutaInicial);
            
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos PDF", "pdf"));
            
            int resultado = fileChooser.showOpenDialog(null);
            
            if (resultado == JFileChooser.APPROVE_OPTION) {
                File archivoSeleccionado = fileChooser.getSelectedFile();
                
                if (archivoSeleccionado.getName().endsWith(".pdf")) {
                    try {
                        if (Desktop.isDesktopSupported()) {
                            Desktop desktop = Desktop.getDesktop();
                            desktop.open(archivoSeleccionado);
                        } else {
                        }
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(null, "Error al abrir el archivo: " + ex.getMessage());
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Por favor selecciona un archivo PDF.");
                }
            }
        });
    }
    
    public void buscarMovimientos() {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID Movimiento");
        modelo.addColumn("Nombre Empleado");
        modelo.addColumn("Nuevo Departamento");
        modelo.addColumn("Nuevo Puesto");
        modelo.addColumn("Nuevo Salario");
        modelo.addColumn("Estado Actual");
        modelo.addColumn("Fecha Movimiento");

        String sql = "SELECT m.idMovimiento, CONCAT(e.nombres, ' ', e.apellidos) AS nombreEmpleado, " +
                     "m.nuevoDepartamento, m.nuevoPuesto, m.nuevoSalario, m.estadoActual, m.fechaMovimiento " +
                     "FROM movimientoPersonal m " +
                     "JOIN empleado e ON m.idEmpleado = e.idEmpleado";

        Conexion conexion = new Conexion();
        try (Connection conn = conexion.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            SimpleDateFormat formatoFecha = new SimpleDateFormat("d/MM/yyyy");

            while (rs.next()) {
                Object[] fila = new Object[7];
                fila[0] = rs.getInt("idMovimiento");
                fila[1] = rs.getString("nombreEmpleado");
                fila[2] = rs.getString("nuevoDepartamento");
                fila[3] = rs.getString("nuevoPuesto");
                fila[4] = rs.getDouble("nuevoSalario");
                fila[5] = rs.getString("estadoActual");
                fila[6] = formatoFecha.format(rs.getDate("fechaMovimiento"));
                modelo.addRow(fila);
            }

            tablaDatos.setModel(modelo);
            tablaDatos.getColumnModel().getColumn(0).setPreferredWidth(100); // ID Movimiento
            tablaDatos.getColumnModel().getColumn(1).setPreferredWidth(150); // Nombre Empleado
            tablaDatos.getColumnModel().getColumn(2).setPreferredWidth(150); // Nuevo Departamento
            tablaDatos.getColumnModel().getColumn(3).setPreferredWidth(150); // Nuevo Puesto
            tablaDatos.getColumnModel().getColumn(4).setPreferredWidth(100); // Nuevo Salario
            tablaDatos.getColumnModel().getColumn(5).setPreferredWidth(100); // Estado Actual
            tablaDatos.getColumnModel().getColumn(6).setPreferredWidth(150); // Fecha Movimiento

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e);
        } finally {
            conexion.cerrarConexion();
        }
    }

    public void buscarEmpleadosDepartamento(String departamento) {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("Nombre Completo");
        modelo.addColumn("Teléfono");
        modelo.addColumn("Email");
        modelo.addColumn("Fecha Contratación");
        modelo.addColumn("Salario");
        modelo.addColumn("Puesto Asignado");
        modelo.addColumn("Estado");

        String sql = "SELECT CONCAT(nombres, ' ', apellidos) AS nombreCompleto, telefono, email, fechaContratacion, " +
                     "salario, puestoAsignado, estado " +
                     "FROM empleado " +
                     "WHERE departamentoAsignado = ?";

        Conexion conexion = new Conexion();
        try (Connection conn = conexion.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, departamento);

            try (ResultSet rs = pstmt.executeQuery()) {
                SimpleDateFormat formatoFecha = new SimpleDateFormat("d/MM/yyyy");

                while (rs.next()) {
                    Object[] fila = new Object[7];
                    fila[0] = rs.getString("nombreCompleto");
                    fila[1] = rs.getString("telefono");
                    fila[2] = rs.getString("email");
                    fila[3] = formatoFecha.format(rs.getDate("fechaContratacion"));
                    fila[4] = rs.getDouble("salario");
                    fila[5] = rs.getString("puestoAsignado");
                    fila[6] = rs.getString("estado");
                    modelo.addRow(fila);
                }

                tablaDatos.setModel(modelo);
                tablaDatos.getColumnModel().getColumn(0).setPreferredWidth(150); // Nombre Completo
                tablaDatos.getColumnModel().getColumn(1).setPreferredWidth(100); // Teléfono
                tablaDatos.getColumnModel().getColumn(2).setPreferredWidth(150); // Email
                tablaDatos.getColumnModel().getColumn(3).setPreferredWidth(120); // Fecha Contratación
                tablaDatos.getColumnModel().getColumn(4).setPreferredWidth(100); // Salario
                tablaDatos.getColumnModel().getColumn(5).setPreferredWidth(150); // Puesto Asignado
                tablaDatos.getColumnModel().getColumn(6).setPreferredWidth(100); // Estado

            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void buscarAusencias() {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID Ausencia");
        modelo.addColumn("Nombre Empleado");
        modelo.addColumn("Fecha Inicio");
        modelo.addColumn("Fecha Final");
        modelo.addColumn("Motivo");
        modelo.addColumn("Estado");
        modelo.addColumn("Días Tomados");
        modelo.addColumn("Fecha Autorización");

        String sql = "SELECT a.idAusencia, e.nombres, e.apellidos, a.FechaIncio, a.FechaFinal, a.motivo, " +
                     "a.estado, a.diasTomados, a.fechaAutorizacion " +
                     "FROM ausencias a " +
                     "JOIN empleado e ON a.idEmpleado = e.idEmpleado";

        Conexion conexion = new Conexion();
        try (Connection conn = conexion.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            SimpleDateFormat formatoFecha = new SimpleDateFormat("d/MM/yyyy");

            while (rs.next()) {
                Object[] fila = new Object[8];
                fila[0] = rs.getInt("idAusencia");
                fila[1] = rs.getString("nombres") + " " + rs.getString("apellidos");
                fila[2] = formatoFecha.format(rs.getDate("FechaIncio"));
                fila[3] = formatoFecha.format(rs.getDate("FechaFinal"));
                fila[4] = rs.getString("motivo");
                fila[5] = rs.getString("estado");
                fila[6] = rs.getInt("diasTomados");
                Timestamp fechaAutorizacionTimestamp = rs.getTimestamp("fechaAutorizacion");
                if (fechaAutorizacionTimestamp != null) {
                    fila[7] = formatoFecha.format(fechaAutorizacionTimestamp);
                } else {
                    fila[7] = "";
                }
                modelo.addRow(fila);
            }
            tablaDatos.setModel(modelo);
            tablaDatos.getColumnModel().getColumn(0).setPreferredWidth(100); // ID Ausencia
            tablaDatos.getColumnModel().getColumn(1).setPreferredWidth(150); // Nombre Empleado
            tablaDatos.getColumnModel().getColumn(2).setPreferredWidth(120); // Fecha Inicio
            tablaDatos.getColumnModel().getColumn(3).setPreferredWidth(120); // Fecha Final
            tablaDatos.getColumnModel().getColumn(4).setPreferredWidth(150); // Motivo
            tablaDatos.getColumnModel().getColumn(5).setPreferredWidth(100); // Estado
            tablaDatos.getColumnModel().getColumn(6).setPreferredWidth(100); // Días Tomados
            tablaDatos.getColumnModel().getColumn(7).setPreferredWidth(150); // Fecha Autorización
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e);
        } finally {
            conexion.cerrarConexion();
        }
    }

    public void buscarContratacionesRecientes() {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("ID Contrato");
        modelo.addColumn("ID Empleado");
        modelo.addColumn("Nombre");
        modelo.addColumn("Fecha Contrato");
        modelo.addColumn("Salario");
        modelo.addColumn("Estado Contrato");

        String sql = "SELECT c.idContrato, c.idEmpleado, e.nombres, e.apellidos, c.fechaContrato, " +
                     "c.salario, c.estadoContrato " +
                     "FROM contrato c " +
                     "JOIN empleado e ON c.idEmpleado = e.idEmpleado " +
                     "WHERE c.fechaContrato >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH)";

        Conexion conexion = new Conexion();
        try (Connection conn = conexion.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            SimpleDateFormat formatoFecha = new SimpleDateFormat("d/MM/yyyy");

            while (rs.next()) {
                Object[] fila = new Object[6];
                fila[0] = rs.getInt("idContrato");
                fila[1] = rs.getInt("idEmpleado");
                fila[2] = rs.getString("nombres") + " " + rs.getString("apellidos");
                fila[3] = formatoFecha.format(rs.getDate("fechaContrato"));
                fila[4] = rs.getDouble("salario");
                fila[5] = rs.getString("estadoContrato");
                modelo.addRow(fila);
            }

            tablaDatos.setModel(modelo);
            tablaDatos.getColumnModel().getColumn(0).setPreferredWidth(100); // ID Contrato
            tablaDatos.getColumnModel().getColumn(1).setPreferredWidth(100); // ID Empleado
            tablaDatos.getColumnModel().getColumn(2).setPreferredWidth(150); // Nombre
            tablaDatos.getColumnModel().getColumn(3).setPreferredWidth(120); // Fecha Contrato
            tablaDatos.getColumnModel().getColumn(4).setPreferredWidth(100); // Salario
            tablaDatos.getColumnModel().getColumn(5).setPreferredWidth(150); // Estado Contrato

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e);
        } finally {
            conexion.cerrarConexion();
        }
    }

    public void validarUsuario (String tipo) {
        switch (tipo) {
            case "Operador":
                boxReportes.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"", "Movimientos del personal", 
                    "Ausencias y vacaciones"}));
                break;
            case "Reclutador":
                boxReportes.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"",
                    "Empleados por departamento", "Contrataciones recientes"}));
                break;
            case "Administrador":
                boxReportes.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"", "Movimientos del personal",
                    "Empleados por departamento", "Contrataciones recientes", "Ausencias y vacaciones"}));
                break;
        }
    }
    
    public void generarReporte(String nombreReporte, String rutaGuardar, String encabezadoVariable) {
        try {
            Document document = new Document();
            String fechaActual = new SimpleDateFormat("dd-MM-yyyy").format(new Date());
            String nombreArchivo = rutaGuardar + nombreReporte + "_" + fechaActual + ".pdf";
            File archivo = new File(nombreArchivo);
            
            if (archivo.exists()) {
                archivo.delete();
            }
            
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(nombreArchivo));
            HeaderFooterPageEvent event = new HeaderFooterPageEvent(encabezadoVariable);
            writer.setPageEvent(event);
            document.open();

            JTable table = tablaDatos;
            int numCols = table.getColumnCount();
            int numRows = table.getRowCount();

            PdfPTable pdfTable = new PdfPTable(numCols);
            pdfTable.setWidthPercentage(100);
            com.itextpdf.text.Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);

            for (int i = 0; i < numCols; i++) {
                String columnTitle = table.getColumnName(i);
                PdfPCell headerCell = new PdfPCell(new Paragraph(columnTitle, boldFont));
                headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                headerCell.setBorderWidth(1);
                pdfTable.addCell(headerCell);
            }

            for (int row = 0; row < numRows; row++) {
                for (int col = 0; col < numCols; col++) {
                    Object cellValue = table.getValueAt(row, col);
                    PdfPCell cell = new PdfPCell(new Paragraph(cellValue != null ? cellValue.toString() : ""));
                    cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                    cell.setBorderWidth(1);
                    pdfTable.addCell(cell);
                }
            }

            document.add(pdfTable);
            document.close();

        } catch (DocumentException | FileNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e);
        }
    }
    
    class HeaderFooterPageEvent extends PdfPageEventHelper {
        private final String encabezado;

        public HeaderFooterPageEvent(String encabezado) {
            this.encabezado = encabezado;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            ColumnText.showTextAligned(writer.getDirectContent(),
                Element.ALIGN_CENTER, new Phrase(encabezado),
                (document.right() + document.left()) / 2, document.top() + 10, 0);

            String textoFooter = "Página " + document.getPageNumber();
            ColumnText.showTextAligned(writer.getDirectContent(),
                Element.ALIGN_CENTER, new Phrase(textoFooter),
                (document.right() + document.left()) / 2, document.bottom() - 10, 0);
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnBuscar = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        boxReportes = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        boxDepartamento = new javax.swing.JComboBox<>();
        panelPrincipal = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaDatos = new javax.swing.JTable();
        btnReporte = new javax.swing.JButton();
        txtTituloTabla = new javax.swing.JLabel();
        btnBuscarArchivo = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(204, 255, 204));
        jPanel3.setMaximumSize(new java.awt.Dimension(824, 30));
        jPanel3.setPreferredSize(new java.awt.Dimension(824, 30));
        jPanel3.setLayout(null);

        jLabel1.setFont(new java.awt.Font("Broadway", 2, 24)); // NOI18N
        jLabel1.setText("Reportes");
        jPanel3.add(jLabel1);
        jLabel1.setBounds(0, 0, 160, 28);

        btnBuscar.setBackground(new java.awt.Color(255, 255, 102));
        btnBuscar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/lupa (1).png"))); // NOI18N
        btnBuscar.setText("Buscar");
        btnBuscar.setToolTipText("");
        btnBuscar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });
        jPanel3.add(btnBuscar);
        btnBuscar.setBounds(670, 20, 100, 40);

        jLabel8.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel8.setText("Seleccionar departamento:");
        jPanel3.add(jLabel8);
        jLabel8.setBounds(170, 50, 180, 30);

        boxReportes.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(boxReportes);
        boxReportes.setBounds(360, 10, 180, 30);

        jLabel10.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel10.setText("Seleccionar reporte:");
        jPanel3.add(jLabel10);
        jLabel10.setBounds(170, 10, 140, 30);

        boxDepartamento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        boxDepartamento.setEnabled(false);
        jPanel3.add(boxDepartamento);
        boxDepartamento.setBounds(360, 50, 180, 30);

        add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 830, 90));

        panelPrincipal.setBackground(new java.awt.Color(87, 225, 179));
        panelPrincipal.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaDatos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(tablaDatos);

        panelPrincipal.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 30, 830, 280));

        btnReporte.setBackground(new java.awt.Color(134, 103, 191));
        btnReporte.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/archivo-de-texto.png"))); // NOI18N
        btnReporte.setText("GENERAR REPORTE PDF");
        btnReporte.setEnabled(false);
        btnReporte.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReporteActionPerformed(evt);
            }
        });
        panelPrincipal.add(btnReporte, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 310, 230, 40));

        txtTituloTabla.setFont(new java.awt.Font("NSimSun", 1, 18)); // NOI18N
        txtTituloTabla.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTituloTabla.setText("DATOS DEL REPORTE");
        panelPrincipal.add(txtTituloTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 820, -1));

        btnBuscarArchivo.setBackground(new java.awt.Color(134, 103, 191));
        btnBuscarArchivo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/abrir-esquema-de-carpeta.png"))); // NOI18N
        btnBuscarArchivo.setText("BUSCAR REPORTES");
        panelPrincipal.add(btnBuscarArchivo, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 310, 230, 40));

        add(panelPrincipal, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 90, 830, 360));
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        // TODO add your handling code here:
        String reporteSeleccionado;
        reporteSeleccionado = boxReportes.getSelectedItem().toString().trim();
        String departamento = boxDepartamento.getSelectedItem().toString();
        if (reporteSeleccionado.equals("Empleados por departamento") && departamento.equals("") ) {
            javax.swing.JOptionPane.showMessageDialog(this, "Complete los campos necesarios para buscar la información del reporte", 
                    "Revisar Información", javax.swing.JOptionPane.ERROR_MESSAGE);
        } else {
            switch (reporteSeleccionado) {
                case "Movimientos del personal":
                    txtTituloTabla.setText("--- Lista de movimientos del personal ---");
                    buscarMovimientos();
                    btnReporte.setEnabled(true);
                    break;
                case "Empleados por departamento":
                    txtTituloTabla.setText("--- Todos los empleados del departamento de " + departamento + " ---");
                    buscarEmpleadosDepartamento(departamento);
                    btnReporte.setEnabled(true);
                    break;
                case "Ausencias y vacaciones":
                    txtTituloTabla.setText("--- Ausencias y vacaciones programadas ---");
                    buscarAusencias();
                    btnReporte.setEnabled(true);
                    break;
                case "Contrataciones recientes":
                    txtTituloTabla.setText("--- Contratos realizados durante el ultimo mes ---");
                    buscarContratacionesRecientes();
                    btnReporte.setEnabled(true);
                    break;
                case "":
                    btnReporte.setEnabled(false);
                    break;
            }
        }
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnReporteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReporteActionPerformed
        String reporteSeleccionado = boxReportes.getSelectedItem().toString().trim();
        String departamento = boxDepartamento.getSelectedItem().toString();
        String titulo = txtTituloTabla.getText().trim();
        switch (reporteSeleccionado) {
                case "Movimientos del personal":
                    String rutaArchivoMovimientosPersonal = 
                            "C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Reportes\\Reportes de Movimientos del personal\\";
                    generarReporte("Movimientos hasta", rutaArchivoMovimientosPersonal, titulo);
                    break;
                case "Empleados por departamento":
                    String rutaArchivoEmpleados = 
                            "C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Reportes\\Reportes de empleados por departamento\\";
                    generarReporte("Empleados de " + departamento, rutaArchivoEmpleados, titulo);
                    break;
                case "Ausencias y vacaciones":
                    String rutaArchivoVacaciones = 
                            "C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Reportes\\Reportes de ausencias y vacaciones\\";
                    generarReporte("Registo de ausencias", rutaArchivoVacaciones, titulo);
                    break;
                case "Contrataciones recientes":
                    String rutaArchivoContratos = 
                            "C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Reportes\\Reportes de contrataciones recientes\\";
                    generarReporte("Contrataciones del ultimo mes", rutaArchivoContratos, titulo);
                    break;
            }
    }//GEN-LAST:event_btnReporteActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> boxDepartamento;
    private javax.swing.JComboBox<String> boxReportes;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnBuscarArchivo;
    private javax.swing.JButton btnReporte;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel panelPrincipal;
    private javax.swing.JTable tablaDatos;
    private javax.swing.JLabel txtTituloTabla;
    // End of variables declaration//GEN-END:variables
}
