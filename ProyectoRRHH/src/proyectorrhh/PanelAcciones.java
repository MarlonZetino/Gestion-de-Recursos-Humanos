package proyectorrhh;

import Conexion.Conexion;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;
import java.awt.Component;
import java.awt.Desktop;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

public final class PanelAcciones extends javax.swing.JPanel {
    
    public PanelAcciones() {
        initComponents();
        cargarAcciones();
        boxBusqueda.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Por empleado", "Por rango de fecha"}));
        
        javax.swing.table.TableColumnModel columnModel = tablaAcciones.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(65);
        columnModel.getColumn(1).setPreferredWidth(85);
        columnModel.getColumn(2).setPreferredWidth(150);
        columnModel.getColumn(3).setPreferredWidth(100);
        columnModel.getColumn(4).setPreferredWidth(330);
        columnModel.getColumn(5).setPreferredWidth(80);
        
        boxBusqueda.addActionListener(new java.awt.event.ActionListener() {
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            String seleccion = (String) boxBusqueda.getSelectedItem();

            switch (seleccion) {
                case "":
                    cargarAcciones();
                    txtID.setEnabled(false); txtID.setText("");
                    txtTituloTabla.setText("Todas las acciones registradas");
                    btnBuscarID.setEnabled(false);
                    fechaDesde.setEnabled(false); fechaDesde.setDate(null);
                    fechaHasta.setEnabled(false); fechaHasta.setDate(null);
                    btnBuscarFechas.setEnabled(false);
                    break;
                case "Por empleado":
                    txtID.setEnabled(true);
                    btnBuscarID.setEnabled(true);
                    fechaDesde.setEnabled(false); fechaDesde.setDate(null);
                    fechaHasta.setEnabled(false); fechaHasta.setDate(null);
                    btnBuscarFechas.setEnabled(false);
                    break;

                case "Por rango de fecha":
                    fechaDesde.setEnabled(true);
                    btnBuscarFechas.setEnabled(true);
                    txtID.setEnabled(false);
                    btnBuscarID.setEnabled(false);
                    break;
            }
        }
    }); 
        
    fechaDesde.getDateEditor().addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                Date fechaInicio = fechaDesde.getDate();

                if (fechaInicio != null) {
                    fechaHasta.setEnabled(true);
                    fechaHasta.setMinSelectableDate(fechaInicio);
                } else {
                    fechaHasta.setEnabled(false);
                    fechaHasta.setDate(null);
                }
            }
        });
    }
    
    public void agregarAccionesAlJTable(ArrayList<AccionPersonal> listaAcciones) {
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tablaAcciones.getModel();
        model.setRowCount(0);
        SimpleDateFormat dateFormat = new SimpleDateFormat("d/MM/yyyy");
        for (AccionPersonal accion : listaAcciones) {
            String fechaFormateada = dateFormat.format(accion.getFechaAccion());

                Object[] fila = {
                    accion.getIdAccion(),        // idAccion
                    accion.getIdEmpleado(),      // idEmpleado
                    accion.getNombreEmpleado(),  // nombreEmpleado
                    accion.getTipoAccion(),      // tipoAccion
                    accion.getDetalleAccion(),   // detalleAccion
                    fechaFormateada              // fechaAccion formateada a d/MM/yyyy
                };
                model.addRow(fila);
            }
        tablaAcciones.setRowHeight(40);
        TableCellRenderer renderizadorDetalle = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JTextArea areaTexto = new JTextArea();
                areaTexto.setText(value.toString());
                areaTexto.setWrapStyleWord(true);
                areaTexto.setLineWrap(true);

                int alturaFila = (int) areaTexto.getPreferredSize().getHeight();
                if (table.getRowHeight(row) < alturaFila) {
                    table.setRowHeight(row, alturaFila);
                }

                return areaTexto;
            }
        };

        tablaAcciones.getColumnModel().getColumn(2).setCellRenderer(renderizadorDetalle);
        tablaAcciones.getColumnModel().getColumn(3).setCellRenderer(renderizadorDetalle);
        tablaAcciones.getColumnModel().getColumn(4).setCellRenderer(renderizadorDetalle);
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

            JTable table = tablaAcciones;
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
            JOptionPane.showMessageDialog(null, "Reporte creado exitosamente.\nGuardado en: " + nombreArchivo);
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                desktop.open(archivo);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error al generar el reporte: " + e.getMessage());
        }
    }

    class HeaderFooterPageEvent extends PdfPageEventHelper {
        private String encabezado;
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
    
    public void cargarAcciones() {
        ArrayList<AccionPersonal> listaAcciones = new ArrayList<>();
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();
        String sql = "SELECT a.idAccion, a.idEmpleado, CONCAT(e.nombres, ' ', e.apellidos) AS nombreEmpleado, " +
                "a.tipoAccion, a.detalleAccion, a.fechaAccion " +
                "FROM acciones a " +
                "JOIN empleado e ON a.idEmpleado = e.idEmpleado";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                int idAccion = rs.getInt("idAccion");
                int idEmpleado = rs.getInt("idEmpleado");
                String nombreEmpleado = rs.getString("nombreEmpleado");
                String tipoAccion = rs.getString("tipoAccion");
                String detalleAccion = rs.getString("detalleAccion");
                Date fechaAccion = rs.getDate("fechaAccion");
                AccionPersonal accion = new AccionPersonal(idAccion, idEmpleado, nombreEmpleado, tipoAccion, detalleAccion, fechaAccion);
                listaAcciones.add(accion);
            }
            agregarAccionesAlJTable(listaAcciones);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void cargarAccionesPorEmpleado(int idEmpleado) {
        ArrayList<AccionPersonal> listaAcciones = new ArrayList<>();
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sql = "SELECT a.idAccion, a.idEmpleado, CONCAT(e.nombres, ' ', e.apellidos) AS nombreEmpleado, " +
                     "a.tipoAccion, a.detalleAccion, a.fechaAccion " +
                     "FROM acciones a " +
                     "JOIN empleado e ON a.idEmpleado = e.idEmpleado " +
                     "WHERE a.idEmpleado = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idEmpleado);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int idAccion = rs.getInt("idAccion");
                    String nombreEmpleado = rs.getString("nombreEmpleado");
                    String tipoAccion = rs.getString("tipoAccion");
                    String detalleAccion = rs.getString("detalleAccion");
                    Date fechaAccion = rs.getDate("fechaAccion");

                    AccionPersonal accion = new AccionPersonal(idAccion, idEmpleado, nombreEmpleado, tipoAccion, detalleAccion, fechaAccion);
                    listaAcciones.add(accion);
                }

                if (listaAcciones.isEmpty()) {
                    agregarAccionesAlJTable(listaAcciones);
                    javax.swing.JOptionPane.showMessageDialog(null, "No se encontraron acciones para este empleado.",
                            "Sin acciones", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                    btnGenerarReporte.setEnabled(false);
                } else {
                    btnGenerarReporte.setEnabled(true);
                    agregarAccionesAlJTable(listaAcciones);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void cargarAccionesPorRangoFecha(Date fechaInicio, Date fechaFinal) {
        ArrayList<AccionPersonal> listaAcciones = new ArrayList<>();
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sql = "SELECT a.idAccion, a.idEmpleado, CONCAT(e.nombres, ' ', e.apellidos) AS nombreEmpleado, " +
                     "a.tipoAccion, a.detalleAccion, a.fechaAccion " +
                     "FROM acciones a " +
                     "JOIN empleado e ON a.idEmpleado = e.idEmpleado " +
                     "WHERE a.fechaAccion BETWEEN ? AND ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, new java.sql.Date(fechaInicio.getTime()));
            pstmt.setDate(2, new java.sql.Date(fechaFinal.getTime()));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int idAccion = rs.getInt("idAccion");
                    int idEmpleado = rs.getInt("idEmpleado");
                    String nombreEmpleado = rs.getString("nombreEmpleado");
                    String tipoAccion = rs.getString("tipoAccion");
                    String detalleAccion = rs.getString("detalleAccion");
                    Date fechaAccion = rs.getDate("fechaAccion");

                    AccionPersonal accion = new AccionPersonal(idAccion, idEmpleado, nombreEmpleado, tipoAccion, detalleAccion, fechaAccion);
                    listaAcciones.add(accion);
                }

                if (listaAcciones.isEmpty()) {
                    agregarAccionesAlJTable(listaAcciones);
                    javax.swing.JOptionPane.showMessageDialog(null, "No se encontraron acciones en el rango de fechas seleccionado.",
                            "Sin acciones", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                    btnGenerarReporte.setEnabled(false);
                } else {
                    btnGenerarReporte.setEnabled(true);
                    agregarAccionesAlJTable(listaAcciones);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conexion.cerrarConexion();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        boxBusqueda = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaAcciones = new javax.swing.JTable();
        btnGenerarReporte = new javax.swing.JButton();
        txtTituloTabla = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btnBuscarFechas = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        fechaDesde = new com.toedter.calendar.JDateChooser();
        fechaHasta = new com.toedter.calendar.JDateChooser();
        jPanel4 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtID = new javax.swing.JTextField();
        btnBuscarID = new javax.swing.JButton();

        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(204, 255, 204));
        jPanel3.setMaximumSize(new java.awt.Dimension(824, 30));
        jPanel3.setPreferredSize(new java.awt.Dimension(824, 30));
        jPanel3.setLayout(null);

        jLabel1.setFont(new java.awt.Font("Broadway", 2, 24)); // NOI18N
        jLabel1.setText("Acciones del personal");
        jPanel3.add(jLabel1);
        jLabel1.setBounds(0, 0, 310, 28);

        boxBusqueda.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(boxBusqueda);
        boxBusqueda.setBounds(150, 50, 150, 30);

        jLabel7.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel7.setText("Tipo de busqueda:");
        jPanel3.add(jLabel7);
        jLabel7.setBounds(10, 60, 190, 17);

        add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 340, 110));

        jPanel1.setBackground(new java.awt.Color(87, 225, 179));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaAcciones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "idAccion", "idEmpleado", "Nombre", "Tipo", "Detalle", "Fecha"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tablaAcciones);
        if (tablaAcciones.getColumnModel().getColumnCount() > 0) {
            tablaAcciones.getColumnModel().getColumn(0).setResizable(false);
            tablaAcciones.getColumnModel().getColumn(1).setResizable(false);
            tablaAcciones.getColumnModel().getColumn(2).setResizable(false);
            tablaAcciones.getColumnModel().getColumn(3).setResizable(false);
            tablaAcciones.getColumnModel().getColumn(4).setResizable(false);
            tablaAcciones.getColumnModel().getColumn(5).setResizable(false);
        }

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 30, 830, 250));

        btnGenerarReporte.setBackground(new java.awt.Color(134, 103, 191));
        btnGenerarReporte.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/archivo-de-texto.png"))); // NOI18N
        btnGenerarReporte.setText("GENERAR REPORTE");
        btnGenerarReporte.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerarReporteActionPerformed(evt);
            }
        });
        jPanel1.add(btnGenerarReporte, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 290, 210, 40));

        txtTituloTabla.setFont(new java.awt.Font("NSimSun", 1, 18)); // NOI18N
        txtTituloTabla.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTituloTabla.setText("Todas las acciones registradas");
        jPanel1.add(txtTituloTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 820, -1));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 110, 830, 340));

        jPanel2.setBackground(new java.awt.Color(255, 153, 153));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("NSimSun", 2, 14)); // NOI18N
        jLabel2.setText("Busqueda por fechas");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        btnBuscarFechas.setBackground(new java.awt.Color(255, 153, 255));
        btnBuscarFechas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/lupa (1).png"))); // NOI18N
        btnBuscarFechas.setText("Buscar");
        btnBuscarFechas.setToolTipText("");
        btnBuscarFechas.setEnabled(false);
        btnBuscarFechas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarFechasActionPerformed(evt);
            }
        });
        jPanel2.add(btnBuscarFechas, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 80, -1, -1));

        jLabel9.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel9.setText("Hasta:");
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        jLabel10.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel10.setText("Desde:");
        jPanel2.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        fechaDesde.setEnabled(false);
        jPanel2.add(fechaDesde, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 20, 170, -1));

        fechaHasta.setEnabled(false);
        jPanel2.add(fechaHasta, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 50, 170, -1));

        add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 0, 260, 110));

        jPanel4.setBackground(new java.awt.Color(153, 255, 255));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("NSimSun", 2, 14)); // NOI18N
        jLabel3.setText("Busqueda por empleado");
        jPanel4.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, -1, -1));

        jLabel8.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel8.setText("ID del empleado:");
        jPanel4.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, -1, -1));

        txtID.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtID.setEnabled(false);
        jPanel4.add(txtID, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 30, 80, 30));

        btnBuscarID.setBackground(new java.awt.Color(255, 153, 255));
        btnBuscarID.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/lupa (1).png"))); // NOI18N
        btnBuscarID.setText("Buscar");
        btnBuscarID.setToolTipText("");
        btnBuscarID.setEnabled(false);
        btnBuscarID.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarIDActionPerformed(evt);
            }
        });
        jPanel4.add(btnBuscarID, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 80, -1, -1));

        add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 0, 230, 110));
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarIDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarIDActionPerformed
        // TODO add your handling code here:
        if (txtID.getText().isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Ingrese un ID valido para la busqueda.", 
                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } else {
            int idEmpleado;
            try {
                idEmpleado = Integer.parseInt(txtID.getText().trim());
                cargarAccionesPorEmpleado(idEmpleado);
                txtTituloTabla.setText("Acciones registradas para el ID: " + txtID.getText().trim());
                
            } catch (NumberFormatException e) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ingrese un ID de empleado válido.", 
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } 
    }//GEN-LAST:event_btnBuscarIDActionPerformed

    private void btnBuscarFechasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarFechasActionPerformed
        // TODO add your handling code here:
        if (fechaHasta.getDate() != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("d/MM/yyyy");
            Date fechaInicio = fechaDesde.getDate();
            Date fechaFin = fechaHasta.getDate();
            cargarAccionesPorRangoFecha(fechaInicio, fechaFin);
            
            String fechaInicioFormateada = dateFormat.format(fechaInicio);
            String fechaFinFormateada = dateFormat.format(fechaFin);
            txtTituloTabla.setText("Acciones registradas desde " + fechaInicioFormateada + " hasta "
                    + fechaFinFormateada);
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "El rango de fechas no es correcto.", 
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        
    }//GEN-LAST:event_btnBuscarFechasActionPerformed

    private void btnGenerarReporteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarReporteActionPerformed
        String rutaArchivo = "C:\\Users\\Admin\\OneDrive\\Escritorio\\Tareas\\Cuarto Semestre\\Programación 2\\PROYECTO IV SEMESTRE\\ProyectoRRHH\\Reportes\\Reportes Acciones del personal\\";
        String seleccion = boxBusqueda.getSelectedItem().toString().trim();
        String tituloReporte = txtTituloTabla.getText().trim();
        try {
            switch (seleccion) {
            case "":
                generarReporte("Todas las acciones", rutaArchivo, tituloReporte);
                break;
            case "Por empleado":
                String id = txtID.getText().trim();
                generarReporte("Todas las acciones de " + id, rutaArchivo, tituloReporte);
                break;
            case "Por rango de fecha":
                SimpleDateFormat dateFormat = new SimpleDateFormat("d-MM-yyyy");
                Date fechaInicio = fechaDesde.getDate();
                Date fechaFin = fechaHasta.getDate();
                String fechaInicioFormateada = dateFormat.format(fechaInicio);
                String fechaFinFormateada = dateFormat.format(fechaFin);
                String titulo = "Desde " + fechaInicioFormateada + " hasta " + fechaFinFormateada;
                generarReporte(titulo, rutaArchivo, tituloReporte);
                break;
            }
        } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error al generar el reporte: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnGenerarReporteActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> boxBusqueda;
    private javax.swing.JButton btnBuscarFechas;
    private javax.swing.JButton btnBuscarID;
    private javax.swing.JButton btnGenerarReporte;
    private com.toedter.calendar.JDateChooser fechaDesde;
    private com.toedter.calendar.JDateChooser fechaHasta;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tablaAcciones;
    private javax.swing.JTextField txtID;
    private javax.swing.JLabel txtTituloTabla;
    // End of variables declaration//GEN-END:variables
}
