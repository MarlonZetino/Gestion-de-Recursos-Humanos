package proyectorrhh;

import Conexion.Conexion;
import com.toedter.calendar.JDateChooser;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import static Conexion.Conexion.crearAccion;

public class PanelMovimientos extends javax.swing.JPanel {
    
    public PanelMovimientos() {
        initComponents();
        btnEliminar.setVisible(false);
        lblSalario.setVisible(false); lblTipo.setVisible(false); lblEliminado.setVisible(false);
        boxTipoMovimiento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Nuevo movimiento", "Ultimo movimiento"}));
        boxMotivo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Promoción", "Transferencia", "Ascenso", "Cambio de puesto"}));
        selecDepartamento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Recursos Humanos", "Contabilidad", 
                "Ventas", "Producción"}));
        
        limitarFechaDesdeHoy(fechaCambio);
    }
    
    public void limitarFechaDesdeHoy(JDateChooser dateChooser) {
        Date fechaActual = new Date();
        dateChooser.setMinSelectableDate(fechaActual);
    }
    
    public void cargarInformacion(int id) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlEmpleado = "SELECT * FROM Empleado WHERE idEmpleado = ?";

        try {
            PreparedStatement pstmtEmpleado = conn.prepareStatement(sqlEmpleado);
            pstmtEmpleado.setInt(1, id);
            ResultSet rsEmpleado = pstmtEmpleado.executeQuery();

            if (rsEmpleado.next()) {
                int idEmpleado = rsEmpleado.getInt("idEmpleado");
                String nombres = rsEmpleado.getString("nombres");
                String apellidos = rsEmpleado.getString("apellidos");
                String nivelAcademico = rsEmpleado.getString("nivelAcademico");
                String titulo = rsEmpleado.getString("tituloObtenido");
                String departamento = rsEmpleado.getString("departamentoAsignado");
                String puesto = rsEmpleado.getString("puestoAsignado");
                double salario = rsEmpleado.getDouble("salario");

                txtId.setText(String.valueOf(idEmpleado));
                String nombreCompleto = nombres + " " + apellidos;
                txtNombre.setText(nombreCompleto);
                txtNivel.setText(nivelAcademico);
                txtTitulo.setText(titulo);
                
                txtDepartamento.setText(departamento);
                txtPuesto.setText(puesto);
                txtSalario.setText(String.valueOf(salario));
                
                boxMotivo.setEnabled(true);
                fechaCambio.setEnabled(true);
                selecDepartamento.setEnabled(true);
                txtNuevoPuesto.setEnabled(true);
                txtNuevoSalario.setEnabled(true);
                btnNuevoMovimiento.setEnabled(true);
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "ID no encontrado en la base de datos.\n" +
                        "Intente con uno diferente.", 
                                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
                restaurarCampos();
            }

        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e, 
                                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
            restaurarCampos();
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void restaurarCampos() {
        buscarId.setText("");
        boxTipoMovimiento.setSelectedIndex(0);
        
        txtId.setText(""); txtNivel.setText("");
        txtNombre.setText(""); txtTitulo.setText("");
        
        txtDepartamento.setText(""); txtPuesto.setText(""); txtSalario.setText("");
        
        boxMotivo.setSelectedIndex(0); boxMotivo.setEnabled(false);
        fechaCambio.setDate(null); fechaCambio.setEnabled(false);
        btnEliminar.setVisible(false);
        lblSalario.setVisible(false); lblTipo.setVisible(false); lblEliminado.setVisible(false);
        
        selecDepartamento.setSelectedIndex(0); selecDepartamento.setEnabled(false);
        txtNuevoSalario.setText(""); txtNuevoSalario.setEnabled(false);
        txtNuevoPuesto.setText(""); txtNuevoPuesto.setEnabled(false);
        btnNuevoMovimiento.setEnabled(false);
    }
    
    public void guardarNuevoMovimiento() {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        int idEmpleado = Integer.parseInt(txtId.getText());
        String departamentoAnterior = txtDepartamento.getText();
        String puestoAnterior = txtPuesto.getText();
        double salarioAnterior = Double.parseDouble(txtSalario.getText());

        String motivo = (String) boxMotivo.getSelectedItem();
        java.util.Date fechaMovimiento = fechaCambio.getDate();
        String nuevoDepartamento = (String) selecDepartamento.getSelectedItem();
        String nuevoPuesto = txtNuevoPuesto.getText();
        double nuevoSalario = Double.parseDouble(txtNuevoSalario.getText());

        java.sql.Date sqlFechaMovimiento = new java.sql.Date(fechaMovimiento.getTime());

        String sqlInsertarMovimiento = "INSERT INTO movimientoPersonal (idEmpleado, departamentoAnterior, puestoAnterior, " +
                "salarioAnterior, motivo, fechaMovimiento, nuevoDepartamento, nuevoPuesto, nuevoSalario) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlActualizarEmpleado = "UPDATE empleado SET departamentoAsignado = ?, puestoAsignado = ?, salario = ? " +
                "WHERE idEmpleado = ?";

        try {
            PreparedStatement pstmtInsertar = conn.prepareStatement(sqlInsertarMovimiento);
            pstmtInsertar.setInt(1, idEmpleado);
            pstmtInsertar.setString(2, departamentoAnterior);
            pstmtInsertar.setString(3, puestoAnterior);
            pstmtInsertar.setBigDecimal(4, BigDecimal.valueOf(salarioAnterior));
            pstmtInsertar.setString(5, motivo);
            pstmtInsertar.setDate(6, sqlFechaMovimiento);
            pstmtInsertar.setString(7, nuevoDepartamento);
            pstmtInsertar.setString(8, nuevoPuesto);
            pstmtInsertar.setBigDecimal(9, BigDecimal.valueOf(nuevoSalario));

            int filasAfectadasMovimiento = pstmtInsertar.executeUpdate();

            if (filasAfectadasMovimiento > 0) {
                PreparedStatement pstmtActualizarEmpleado = conn.prepareStatement(sqlActualizarEmpleado);
                pstmtActualizarEmpleado.setString(1, nuevoDepartamento);
                pstmtActualizarEmpleado.setString(2, nuevoPuesto);
                pstmtActualizarEmpleado.setBigDecimal(3, BigDecimal.valueOf(nuevoSalario));
                pstmtActualizarEmpleado.setInt(4, idEmpleado);

                int filasAfectadasEmpleado = pstmtActualizarEmpleado.executeUpdate();
                if (filasAfectadasEmpleado > 0) {
                    String detalleAccion = "Se ha creado un nuevo movimiento para el empleado: " + txtNombre.getText();
                    crearAccion(idEmpleado, "Nuevo movimiento de personal", detalleAccion);
                    
                    javax.swing.JOptionPane.showMessageDialog(this, "Movimiento y actualización guardados exitosamente.", 
                            "Éxito", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                    restaurarCampos();
                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "No se pudo actualizar la información del empleado.", 
                            "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "No se pudo guardar el movimiento.", 
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al guardar el movimiento o actualizar al empleado: " + e.getMessage(), 
                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }

    public boolean validarInformacion () {
        if (txtNuevoPuesto.getText().trim().isEmpty() ||
                txtNuevoSalario.getText().trim().isEmpty()) {
            return false;
        }
        if (boxMotivo.getSelectedIndex() == 0 ||
                selecDepartamento.getSelectedIndex() == 0 ||
                fechaCambio.getDate() == null) {
            return false;
        }
        try {
            double salario;
            salario = Double.parseDouble(txtNuevoSalario.getText().trim());
            lblSalario.setVisible(false);
        } catch (NumberFormatException e){
            lblSalario.setVisible(true);
            return false;
        }
        return true;
    }
    
    public void buscarUltimoMovimiento(int idEmpleado) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        // SQL para obtener el último movimiento del empleado basado en el idMovimiento más alto
        String sqlUltimoMovimiento = "SELECT * FROM movimientoPersonal " +
                "WHERE idEmpleado = ? " +
                "ORDER BY idMovimiento DESC LIMIT 1";

        // SQL para obtener los datos adicionales del empleado
        String sqlDatosEmpleado = "SELECT nombres, apellidos, tituloObtenido, nivelAcademico " +
                "FROM empleado WHERE idEmpleado = ?";

        try {
            PreparedStatement pstmtMovimiento = conn.prepareStatement(sqlUltimoMovimiento);
            pstmtMovimiento.setInt(1, idEmpleado);
            ResultSet rsMovimiento = pstmtMovimiento.executeQuery();

            // Verificar si existe al menos un movimiento
            if (rsMovimiento.next()) {
                String departamentoAnterior = rsMovimiento.getString("departamentoAnterior");
                String puestoAnterior = rsMovimiento.getString("puestoAnterior");
                double salarioAnterior = rsMovimiento.getDouble("salarioAnterior");
                String motivo = rsMovimiento.getString("motivo");
                Date fechaMovimiento = rsMovimiento.getDate("fechaMovimiento");
                String nuevoDepartamento = rsMovimiento.getString("nuevoDepartamento");
                String nuevoPuesto = rsMovimiento.getString("nuevoPuesto");
                double nuevoSalario = rsMovimiento.getDouble("nuevoSalario");
                String estadoActual = rsMovimiento.getString("estadoActual");

                txtId.setText(String.valueOf(idEmpleado));
                txtDepartamento.setText(departamentoAnterior);
                txtPuesto.setText(puestoAnterior);
                txtSalario.setText(String.valueOf(salarioAnterior));
                boxMotivo.setSelectedItem(motivo);
                fechaCambio.setDate(fechaMovimiento);
                selecDepartamento.setSelectedItem(nuevoDepartamento);
                txtNuevoPuesto.setText(nuevoPuesto);
                txtNuevoSalario.setText(String.valueOf(nuevoSalario));

                if ("Eliminado".equals(estadoActual)) {
                    lblEliminado.setVisible(true);
                } else {
                    lblEliminado.setVisible(false);
                    btnEliminar.setVisible(true);
                }

                PreparedStatement pstmtEmpleado = conn.prepareStatement(sqlDatosEmpleado);
                pstmtEmpleado.setInt(1, idEmpleado);
                ResultSet rsEmpleado = pstmtEmpleado.executeQuery();

                if (rsEmpleado.next()) {
                    String nombres = rsEmpleado.getString("nombres");
                    String apellidos = rsEmpleado.getString("apellidos");
                    String tituloObtenido = rsEmpleado.getString("tituloObtenido");
                    String nivelAcademico = rsEmpleado.getString("nivelAcademico");

                    txtNombre.setText(nombres + " " + apellidos);
                    txtTitulo.setText(tituloObtenido);
                    txtNivel.setText(nivelAcademico);
                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "No se encontró información del empleado.",
                            "Advertencia", javax.swing.JOptionPane.WARNING_MESSAGE);
                }
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "No hay movimientos registrados para este empleado.",
                        "Información", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al buscar el último movimiento: " + e.getMessage(),
                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }

    public void eliminarMovimiento(int idEmpleado) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlUltimoMovimiento = "SELECT * FROM movimientoPersonal " +
                "WHERE idEmpleado = ? AND estadoActual = 'Activo' " +
                "ORDER BY idMovimiento DESC LIMIT 1";

        String sqlEliminarMovimiento = "UPDATE movimientoPersonal SET estadoActual = 'Eliminado' WHERE idMovimiento = ?";

        String sqlActualizarEmpleado = "UPDATE empleado SET departamentoAsignado = ?, puestoAsignado = ?, salario = ? " +
                "WHERE idEmpleado = ?";

        try {
            PreparedStatement pstmtMovimiento = conn.prepareStatement(sqlUltimoMovimiento);
            pstmtMovimiento.setInt(1, idEmpleado);
            ResultSet rsMovimiento = pstmtMovimiento.executeQuery();

            if (rsMovimiento.next()) {
                int idMovimiento = rsMovimiento.getInt("idMovimiento");
                String departamentoAnterior = rsMovimiento.getString("departamentoAnterior");
                String puestoAnterior = rsMovimiento.getString("puestoAnterior");
                double salarioAnterior = rsMovimiento.getDouble("salarioAnterior");

                PreparedStatement pstmtEliminar = conn.prepareStatement(sqlEliminarMovimiento);
                pstmtEliminar.setInt(1, idMovimiento);
                int filasAfectadas = pstmtEliminar.executeUpdate();
                if (filasAfectadas > 0) {
                    PreparedStatement pstmtActualizarEmpleado = conn.prepareStatement(sqlActualizarEmpleado);
                    pstmtActualizarEmpleado.setString(1, departamentoAnterior);
                    pstmtActualizarEmpleado.setString(2, puestoAnterior);
                    pstmtActualizarEmpleado.setDouble(3, salarioAnterior);
                    pstmtActualizarEmpleado.setInt(4, idEmpleado);
                    pstmtActualizarEmpleado.executeUpdate();
                    String idMovimientos = String.valueOf(idMovimiento);
                    String detalleAccion = "Se ha eliminado el movimiento con el id" + idMovimientos + " para el empleado " + txtNombre.getText();
                    crearAccion(idEmpleado, "Movimiento eliminado", detalleAccion);
                    javax.swing.JOptionPane.showMessageDialog(this, "Movimiento eliminado y datos del empleado restaurados correctamente.",
                            "Éxito", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "No se pudo eliminar el movimiento.", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "No se encontró un movimiento activo para este empleado.", "Información", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al eliminar el movimiento: " + e.getMessage(),"Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnBuscarEmpleado = new javax.swing.JButton();
        jLabel26 = new javax.swing.JLabel();
        buscarId = new javax.swing.JTextField();
        jLabel27 = new javax.swing.JLabel();
        boxTipoMovimiento = new javax.swing.JComboBox<>();
        lblTipo = new javax.swing.JLabel();
        JPanel7 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        txtNuevoPuesto = new javax.swing.JTextField();
        txtNuevoSalario = new javax.swing.JTextField();
        selecDepartamento = new javax.swing.JComboBox<>();
        btnNuevoMovimiento = new javax.swing.JButton();
        lblSalario = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        txtTitulo = new javax.swing.JTextField();
        txtId = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtNivel = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        txtPuesto = new javax.swing.JTextField();
        txtSalario = new javax.swing.JTextField();
        txtDepartamento = new javax.swing.JTextField();
        jPanel5 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        boxMotivo = new javax.swing.JComboBox<>();
        jLabel38 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        fechaCambio = new com.toedter.calendar.JDateChooser();
        btnEliminar = new javax.swing.JButton();
        lblEliminado = new javax.swing.JLabel();

        setPreferredSize(new java.awt.Dimension(824, 445));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(204, 255, 204));
        jPanel3.setMaximumSize(new java.awt.Dimension(824, 30));
        jPanel3.setPreferredSize(new java.awt.Dimension(824, 30));
        jPanel3.setLayout(null);

        jLabel1.setFont(new java.awt.Font("Broadway", 2, 24)); // NOI18N
        jLabel1.setText("Movimientos del personal");
        jPanel3.add(jLabel1);
        jLabel1.setBounds(0, 0, 360, 28);

        btnBuscarEmpleado.setBackground(new java.awt.Color(255, 255, 102));
        btnBuscarEmpleado.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/abrir-esquema-de-carpeta.png"))); // NOI18N
        btnBuscarEmpleado.setText("Mostrar");
        btnBuscarEmpleado.setToolTipText("");
        btnBuscarEmpleado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarEmpleadoActionPerformed(evt);
            }
        });
        jPanel3.add(btnBuscarEmpleado);
        btnBuscarEmpleado.setBounds(730, 50, 90, 30);

        jLabel26.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel26.setText("Tipo de movimiento:");
        jPanel3.add(jLabel26);
        jLabel26.setBounds(360, 40, 140, 17);

        buscarId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jPanel3.add(buscarId);
        buscarId.setBounds(530, 10, 60, 30);

        jLabel27.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel27.setText("Código del empleado (ID):");
        jPanel3.add(jLabel27);
        jLabel27.setBounds(360, 10, 180, 20);

        boxTipoMovimiento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(boxTipoMovimiento);
        boxTipoMovimiento.setBounds(500, 40, 170, 30);

        lblTipo.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        lblTipo.setForeground(new java.awt.Color(255, 51, 51));
        lblTipo.setText("*Faltante");
        lblTipo.setToolTipText("");
        jPanel3.add(lblTipo);
        lblTipo.setBounds(670, 40, 54, 14);

        add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 80));

        JPanel7.setBackground(new java.awt.Color(87, 225, 179));
        JPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Broadway", 2, 18)); // NOI18N
        jLabel2.setText("Nuevas atribuciones");
        JPanel7.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        jLabel32.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel32.setText("Puesto asignado:");
        JPanel7.add(jLabel32, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, -1));

        jLabel33.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel33.setText("Salario mensual:");
        JPanel7.add(jLabel33, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 130, -1, -1));

        jLabel34.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel34.setText("Departamento:");
        JPanel7.add(jLabel34, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, -1, -1));

        txtNuevoPuesto.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNuevoPuesto.setEnabled(false);
        JPanel7.add(txtNuevoPuesto, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 100, 170, -1));

        txtNuevoSalario.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNuevoSalario.setEnabled(false);
        JPanel7.add(txtNuevoSalario, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 150, 170, -1));

        selecDepartamento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        selecDepartamento.setEnabled(false);
        JPanel7.add(selecDepartamento, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 50, 170, 30));

        btnNuevoMovimiento.setBackground(new java.awt.Color(153, 255, 153));
        btnNuevoMovimiento.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/opcion-de-guardar-archivo.png"))); // NOI18N
        btnNuevoMovimiento.setText("Guardar nuevo Movimiento");
        btnNuevoMovimiento.setEnabled(false);
        btnNuevoMovimiento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoMovimientoActionPerformed(evt);
            }
        });
        JPanel7.add(btnNuevoMovimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 210, 200, 30));

        lblSalario.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        lblSalario.setForeground(new java.awt.Color(255, 51, 51));
        lblSalario.setText("\"\"Salario Incorrecto\"\"");
        lblSalario.setToolTipText("");
        JPanel7.add(lblSalario, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 170, -1, -1));

        add(JPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 180, 320, 270));

        jPanel1.setBackground(new java.awt.Color(87, 225, 179));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Broadway", 2, 18)); // NOI18N
        jLabel3.setText("Información del empleado");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 0, 270, -1));

        jLabel28.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel28.setText("Código del empleado (ID):");
        jPanel1.add(jLabel28, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, -1, -1));

        jLabel29.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel29.setText("Nombre:");
        jPanel1.add(jLabel29, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, -1, -1));

        jLabel30.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel30.setText("Nivel academico:");
        jPanel1.add(jLabel30, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 30, -1, -1));

        jLabel31.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel31.setText("Título obtenido:");
        jPanel1.add(jLabel31, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 60, -1, -1));

        txtTitulo.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtTitulo.setEnabled(false);
        jPanel1.add(txtTitulo, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 60, 290, -1));

        txtId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtId.setEnabled(false);
        jPanel1.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 30, 170, -1));

        txtNombre.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNombre.setEnabled(false);
        jPanel1.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 60, 270, -1));

        txtNivel.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNivel.setEnabled(false);
        jPanel1.add(txtNivel, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 30, 290, -1));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 80, 830, 100));

        jPanel4.setBackground(new java.awt.Color(180, 225, 209));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setFont(new java.awt.Font("Broadway", 2, 18)); // NOI18N
        jLabel4.setText("Atribuciones anteriores");
        jPanel4.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        jLabel35.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel35.setText("Puesto asignado:");
        jPanel4.add(jLabel35, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, -1));

        jLabel36.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel36.setText("Salario mensual:");
        jPanel4.add(jLabel36, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 130, -1, -1));

        jLabel37.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel37.setText("Departamento:");
        jPanel4.add(jLabel37, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, -1, -1));

        txtPuesto.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPuesto.setEnabled(false);
        jPanel4.add(txtPuesto, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 100, 170, -1));

        txtSalario.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtSalario.setEnabled(false);
        jPanel4.add(txtSalario, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 150, 170, -1));

        txtDepartamento.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDepartamento.setEnabled(false);
        jPanel4.add(txtDepartamento, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 50, 170, -1));

        add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 180, 310, 270));

        jPanel5.setBackground(new java.awt.Color(135, 225, 193));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/png-transparent-arrow-right-arrow-icon (1) (1).png"))); // NOI18N
        jPanel5.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 10, -1, -1));

        boxMotivo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        boxMotivo.setEnabled(false);
        jPanel5.add(boxMotivo, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 150, 30));

        jLabel38.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel38.setText("Fecha:");
        jPanel5.add(jLabel38, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, -1, -1));

        jLabel39.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel39.setText("Motivo:");
        jPanel5.add(jLabel39, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, -1, -1));

        fechaCambio.setEnabled(false);
        jPanel5.add(fechaCambio, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 170, 150, 30));

        btnEliminar.setBackground(new java.awt.Color(255, 51, 102));
        btnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/flecha-de-respuesta.png"))); // NOI18N
        btnEliminar.setText("Eliminar movimiento");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
        jPanel5.add(btnEliminar, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 210, 170, 30));

        lblEliminado.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        lblEliminado.setForeground(new java.awt.Color(255, 51, 51));
        lblEliminado.setText("\"\"MOVIMIENTO ELIMINADO\"\"");
        lblEliminado.setToolTipText("");
        jPanel5.add(lblEliminado, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 230, -1, 30));

        add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 180, 190, 270));
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarEmpleadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarEmpleadoActionPerformed
        try {
            int id = Integer.parseInt(buscarId.getText().trim());
            if (boxTipoMovimiento.getSelectedIndex() == 0) {
                restaurarCampos();
                lblTipo.setVisible(true);
            } else {
                lblTipo.setVisible(false);
                String seleccion = boxTipoMovimiento.getSelectedItem().toString();
                switch (seleccion) {
                    case "Nuevo movimiento":
                        restaurarCampos();
                        cargarInformacion(id); 
                        break;
                    case "Ultimo movimiento":
                        restaurarCampos();
                        buscarUltimoMovimiento(id);
                        break;  
                }
            }
        } catch (NumberFormatException e){
            javax.swing.JOptionPane.showMessageDialog(this, "El ID ingresado es incorrecto...\n"
                    + "Asegurese de ingresar un valor numerico entero para continuar.\n" + e, 
                                "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
            restaurarCampos();
        }   
    }//GEN-LAST:event_btnBuscarEmpleadoActionPerformed

    private void btnNuevoMovimientoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoMovimientoActionPerformed
        // TODO add your handling code here:
        if (!validarInformacion()){
            javax.swing.JOptionPane.showMessageDialog(this, "Complete la información necesaria de manera correcta para continuar.", 
                                "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } else {
            if (selecDepartamento.getSelectedItem().toString().trim().equals(txtDepartamento.getText().trim()) &&
                    txtNuevoPuesto.getText().trim().equals(txtPuesto.getText().trim()) &&
                    txtNuevoSalario.getText().trim().equals(txtSalario.getText().trim())) {
                javax.swing.JOptionPane.showMessageDialog(this, "No se puede crear un nuevo movimiento con la misma información ", 
                                "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
            } else {
                guardarNuevoMovimiento();
            }        
        }      
    }//GEN-LAST:event_btnNuevoMovimientoActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:
        int opcion = javax.swing.JOptionPane.showConfirmDialog(this, 
            "Esta seguro que desea eliminar este movimiento para el empleado " + txtNombre.getText(), 
            "Atención", 
            javax.swing.JOptionPane.OK_CANCEL_OPTION);
        
            if (opcion == javax.swing.JOptionPane.OK_OPTION) {
                // Acción cuando se presiona "Aceptar"
                int idEliminar = Integer.parseInt(txtId.getText().trim());
                eliminarMovimiento(idEliminar);
                restaurarCampos();
                
            } else if (opcion == javax.swing.JOptionPane.CANCEL_OPTION) {
                // Acción cuando se presiona "Cancelar"
            } 
    }//GEN-LAST:event_btnEliminarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel JPanel7;
    private javax.swing.JComboBox<String> boxMotivo;
    private javax.swing.JComboBox<String> boxTipoMovimiento;
    private javax.swing.JButton btnBuscarEmpleado;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnNuevoMovimiento;
    private javax.swing.JTextField buscarId;
    private com.toedter.calendar.JDateChooser fechaCambio;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JLabel lblEliminado;
    private javax.swing.JLabel lblSalario;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JComboBox<String> selecDepartamento;
    private javax.swing.JTextField txtDepartamento;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtNivel;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtNuevoPuesto;
    private javax.swing.JTextField txtNuevoSalario;
    private javax.swing.JTextField txtPuesto;
    private javax.swing.JTextField txtSalario;
    private javax.swing.JTextField txtTitulo;
    // End of variables declaration//GEN-END:variables
}
