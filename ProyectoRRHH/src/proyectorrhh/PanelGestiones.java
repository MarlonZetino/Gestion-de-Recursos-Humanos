package proyectorrhh;

import Conexion.Conexion;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import static Conexion.Conexion.crearAccion;

public class PanelGestiones extends javax.swing.JPanel {

    public PanelGestiones() {
        initComponents();
        
        lblTipo.setVisible(false);
        
        boxGestiones.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Vacaciones", "Ausencias y susepensiones" }));
        boxAusencias.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "Suspensión médica", "Enfermedad",
        "Matrimonio", "Duelo o fallecimiento de familiar", "Maternidad", "Accidente laboral", "Permiso sin sueldo" }));
              
        txtInicioVacaciones.getDateEditor().addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                Date fechaInicio = txtInicioVacaciones.getDate();

                if (fechaInicio != null) {
                    txtFinalVacaciones.setEnabled(true);
                    txtFinalVacaciones.setMinSelectableDate(fechaInicio);
                } else {
                    txtFinalVacaciones.setEnabled(false);
                    txtFinalVacaciones.setDate(null);
                }
            }
        });
        
         txtFinalVacaciones.getDateEditor().addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                Date fechaInicio = txtInicioVacaciones.getDate();
                Date fechaFin = txtFinalVacaciones.getDate();

                if (fechaInicio != null && fechaFin != null) {
                    // Calcular los días hábiles entre las fechas
                    long diasHabiles = calcularDiasHabiles(fechaInicio, fechaFin);

                    // Mostrar la diferencia de días hábiles en el JTextField
                    txtDiasAutorizados.setText(String.valueOf(diasHabiles));
                    int diasRestantes;
                    diasRestantes = Integer.parseInt(txtDiasDisponibles.getText()) - Integer.parseInt(txtDiasAutorizados.getText());
                    txtDiasRestantes.setText(String.valueOf(diasRestantes));
                    btnAprobarVacaciones.setEnabled(true);
                    
                } else {
                    // Limpiar el JTextField si no hay ambas fechas seleccionadas
                    txtDiasAutorizados.setText("");
                    txtDiasRestantes.setText("");
                    btnAprobarVacaciones.setEnabled(false);
                }
            }
        });
        
         txtInicioAusencia.getDateEditor().addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                Date fechaInicio = txtInicioAusencia.getDate();

                if (fechaInicio != null) {
                    txtFinalAusencia.setEnabled(true);
                    txtFinalAusencia.setMinSelectableDate(fechaInicio);
                } else {
                    txtFinalAusencia.setEnabled(false);
                    txtFinalAusencia.setDate(null);
                }
            }
        }); 
         txtFinalAusencia.getDateEditor().addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                Date fechaInicio = txtInicioAusencia.getDate();
                Date fechaFin = txtFinalAusencia.getDate();

                if (fechaInicio != null && fechaFin != null) {
                    long diasHabiles = calcularDiasHabiles(fechaInicio, fechaFin);
                    txtDiasAusencia.setText(String.valueOf(diasHabiles));
                    btnAprobarAusencia.setEnabled(true);
                } else {
                    txtDiasAusencia.setText("");
                    btnAprobarAusencia.setEnabled(false);
                }
            }
        });
 }
    
    public void actualizarDiasVacaciones(int idEmpleado) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlObtenerDatos = "SELECT vacaciones, ultimaActualizacionVacaciones FROM empleado WHERE idEmpleado = ?";
        String sqlActualizarVacaciones = "UPDATE empleado SET vacaciones = ?, ultimaActualizacionVacaciones = ? WHERE idEmpleado = ?";

        try {
            PreparedStatement pstmtObtener = conn.prepareStatement(sqlObtenerDatos);
            pstmtObtener.setInt(1, idEmpleado);
            ResultSet rs = pstmtObtener.executeQuery();

            if (rs.next()) {
                int vacacionesActuales = rs.getInt("vacaciones");
                Date ultimaActualizacionVacaciones = rs.getDate("ultimaActualizacionVacaciones");

                Calendar cal = Calendar.getInstance();
                cal.setTime(ultimaActualizacionVacaciones);
                LocalDate fechaUltimaActualizacion = LocalDate.of(
                    cal.get(Calendar.YEAR), 
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                );

                LocalDate fechaActual = LocalDate.now();

                long mesesTranscurridos = ChronoUnit.MONTHS.between(fechaUltimaActualizacion, fechaActual);
                if (mesesTranscurridos > 0) {
                    int nuevasVacaciones = vacacionesActuales + (int) mesesTranscurridos;

                    PreparedStatement pstmtActualizar = conn.prepareStatement(sqlActualizarVacaciones);
                    pstmtActualizar.setInt(1, nuevasVacaciones);
                    pstmtActualizar.setDate(2, java.sql.Date.valueOf(fechaActual));// Actualizar a la fecha actual
                    pstmtActualizar.setInt(3, idEmpleado);

                    int filasAfectadas = pstmtActualizar.executeUpdate();

                    if (filasAfectadas > 0) {
                    } else {
                        javax.swing.JOptionPane.showMessageDialog(this, "No se pudo actualizar los días de vacaciones.",
                                "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                }
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Empleado no encontrado.",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al actualizar días de vacaciones: " + e.getMessage(),
                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }

    public void cargarInformacionVacaciones(int id) {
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
                String departamento = rsEmpleado.getString("departamentoAsignado");
                Date actualizacionVacas = rsEmpleado.getDate("ultimaActualizacionVacaciones");
                Date fechaContratacion = rsEmpleado.getDate("fechaContratacion");
                int vacaciones = rsEmpleado.getInt("vacaciones");
                
                SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");
                String fechaVacas = formatoFecha.format(actualizacionVacas);
                
                txtIdVacas.setText(String.valueOf(idEmpleado));
                String nombreCompleto = nombres + " " + apellidos;
                txtNombre.setText(nombreCompleto);
                txtDepartamento.setText(departamento);
                txtUltima.setText(fechaVacas);
                txtDiasDisponibles.setText(String.valueOf(vacaciones));
                
                txtInicioVacaciones.setEnabled(true);
                txtInicioVacaciones.setMinSelectableDate(fechaContratacion);
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "ID no encontrado en la base de datos.\n" +
                        "Intente con uno diferente.", 
                                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e, 
                                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void asignarVacaciones(int idEmpleado, int diasARestar) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlObtenerVacaciones = "SELECT vacaciones FROM empleado WHERE idEmpleado = ?";
        String sqlActualizarVacaciones = "UPDATE empleado SET vacaciones = ? WHERE idEmpleado = ?";

        try {
            PreparedStatement pstmtObtener = conn.prepareStatement(sqlObtenerVacaciones);
            pstmtObtener.setInt(1, idEmpleado);
            ResultSet rs = pstmtObtener.executeQuery();

            if (rs.next()) {
                int vacacionesActuales = rs.getInt("vacaciones");

                int nuevasVacaciones = vacacionesActuales - diasARestar;
                PreparedStatement pstmtActualizar = conn.prepareStatement(sqlActualizarVacaciones);
                pstmtActualizar.setInt(1, nuevasVacaciones);
                pstmtActualizar.setInt(2, idEmpleado);

                int filasAfectadas = pstmtActualizar.executeUpdate();
                if (filasAfectadas > 0) {
                    String dias = String.valueOf(diasARestar);
                    String detalleAccion = "Se le han aprobado " + dias + " dias de vacaciones al empleado " +
                            txtNombre.getText();
                    crearAccion(idEmpleado, "Vacaciones aprobadas", detalleAccion);
                    
                    javax.swing.JOptionPane.showMessageDialog(null, "Días de vacaciones asignados exitosamente.",
                            "Éxito", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                } else {
                    javax.swing.JOptionPane.showMessageDialog(null, "No se pudo asignar los días de vacaciones.",
                            "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            } else {
                javax.swing.JOptionPane.showMessageDialog(null, "Empleado no encontrado.",
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al asignar días de vacaciones: " + e.getMessage(),
                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void cargarInformacionSuspension(int id) {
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
                String departamento = rsEmpleado.getString("departamentoAsignado");
                Date fechaContratacion = rsEmpleado.getDate("fechaContratacion");
                
                txtIdPermisos.setText(String.valueOf(idEmpleado));
                String nombreCompleto = nombres + " " + apellidos;
                txtNombre2.setText(nombreCompleto);
                txtDepto.setText(departamento);
                txtInicioAusencia.setEnabled(true);
                boxAusencias.setEnabled(true);
                txtInicioAusencia.setMinSelectableDate(fechaContratacion);
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "ID no encontrado en la base de datos.\n" +
                        "Intente con uno diferente.", "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e, 
                                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void crearAusencia(int idEmpleado, Date fechaInicio, Date fechaFinal, String motivo, int diasTomados) {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlVerificar = "SELECT * FROM ausencias WHERE idEmpleado = ? AND estado != 'Cancelada' AND " +
                          "((FechaIncio <= ? AND FechaFinal >= ?) OR " + 
                          "(FechaIncio <= ? AND FechaFinal >= ?))";

        String sqlInsertar = "INSERT INTO ausencias (idEmpleado, FechaIncio, FechaFinal, motivo, estado, diasTomados) " +
                             "VALUES (?, ?, ?, ?, 'En espera', ?)";

        try {
            PreparedStatement pstmtVerificar = conn.prepareStatement(sqlVerificar);
            pstmtVerificar.setInt(1, idEmpleado);
            pstmtVerificar.setDate(2, new java.sql.Date(fechaInicio.getTime()));
            pstmtVerificar.setDate(3, new java.sql.Date(fechaInicio.getTime()));
            pstmtVerificar.setDate(4, new java.sql.Date(fechaFinal.getTime()));
            pstmtVerificar.setDate(5, new java.sql.Date(fechaFinal.getTime()));

            ResultSet rs = pstmtVerificar.executeQuery();

            if (rs.next()) {
                javax.swing.JOptionPane.showMessageDialog(null, "Error: Ya existe una ausencia que se superpone con las fechas ingresadas.",
                        "Conflicto de fechas", javax.swing.JOptionPane.ERROR_MESSAGE);
            } else {
                PreparedStatement pstmtInsertar = conn.prepareStatement(sqlInsertar);
                pstmtInsertar.setInt(1, idEmpleado);
                pstmtInsertar.setDate(2, new java.sql.Date(fechaInicio.getTime()));
                pstmtInsertar.setDate(3, new java.sql.Date(fechaFinal.getTime()));
                pstmtInsertar.setString(4, motivo);
                pstmtInsertar.setInt(5, diasTomados);

                int filasAfectadas = pstmtInsertar.executeUpdate();

                if (filasAfectadas > 0) {
                    if (motivo.equals("Vacaciones")) {
                        asignarVacaciones(idEmpleado, diasTomados);
                        restaurarCamposVacas();
                        
                    } else {
                        String detalleAccion = "Se ha concedido un permiso de ausencia al empleado " + 
                                txtNombre2.getText() + " con motivo de " + motivo;
                        crearAccion(idEmpleado, "Permiso", detalleAccion);
                        
                        javax.swing.JOptionPane.showMessageDialog(null, "Ausencia creada de forma exitosa.",
                            "Información", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                        restaurarCamposSuspension();
                    } 
                } else {
                    javax.swing.JOptionPane.showMessageDialog(null, "No se pudo crear la ausencia.",
                            "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al crear ausencia: " + e.getMessage(),
                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    public void actualizarEstadoAusencias() {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlActualizarEstado = "UPDATE ausencias SET estado = CASE " +
                                      "WHEN CURDATE() < FechaIncio THEN 'En espera' " +
                                      "WHEN CURDATE() BETWEEN FechaIncio AND FechaFinal THEN 'Activa' " +
                                      "WHEN CURDATE() > FechaFinal THEN 'Finalizada' " +
                                      "ELSE estado END " +
                                      "WHERE estado != 'Cancelada'";

        try {
            PreparedStatement pstmtActualizar = conn.prepareStatement(sqlActualizarEstado);
            int filasActualizadas = pstmtActualizar.executeUpdate();
            if (filasActualizadas > 0) {
                System.out.println("Estado actualizado correctamente");
            } else {
                System.out.println("No hay ausencias para actualizar");
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al actualizar estados de ausencias: " + e.getMessage(),
                    "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }
    
    private long calcularDiasHabiles(Date inicio, Date fin) {
        Calendar calInicio = Calendar.getInstance();
        calInicio.setTime(inicio);
        Calendar calFin = Calendar.getInstance();
        calFin.setTime(fin);
        long diasHabiles = 0;
        while (!calInicio.after(calFin)) {
            int diaSemana = calInicio.get(Calendar.DAY_OF_WEEK);

            if (diaSemana != Calendar.SATURDAY && diaSemana != Calendar.SUNDAY) {
                diasHabiles++;
            }
            calInicio.add(Calendar.DAY_OF_MONTH, 1);
        }
        return diasHabiles;
    }
    
    public void restaurarCamposVacas () {
        boxGestiones.setSelectedIndex(0);
        buscarId.setText("");
        txtIdVacas.setText("");
        txtNombre.setText("");
        txtDiasDisponibles.setText("");
        txtDepartamento.setText("");
        txtUltima.setText("");
        txtInicioVacaciones.setDate(null); txtInicioVacaciones.setEnabled(false);
        txtFinalVacaciones.setDate(null); txtFinalVacaciones.setEnabled(false);
        lblTipo.setEnabled(false);
    }
    
    public void restaurarCamposSuspension() {
        buscarId.setText("");
        boxGestiones.setSelectedIndex(0);
        txtIdPermisos.setText("");
        txtNombre2.setText("");
        txtDepto.setText("");
        boxAusencias.setSelectedIndex(0); boxAusencias.setEnabled(false);
        txtInicioAusencia.setDate(null); txtInicioAusencia.setEnabled(false);
        btnAprobarAusencia.setEnabled(false); lblTipo.setEnabled(false);
    }
     
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        btnBuscarEmpleado = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        boxGestiones = new javax.swing.JComboBox<>();
        buscarId = new javax.swing.JTextField();
        lblTipo = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        txtInicioVacaciones = new com.toedter.calendar.JDateChooser();
        txtFinalVacaciones = new com.toedter.calendar.JDateChooser();
        jLabel11 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        txtDiasRestantes = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        txtIdVacas = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        txtDiasDisponibles = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        txtDiasAutorizados = new javax.swing.JTextField();
        btnAprobarVacaciones = new javax.swing.JButton();
        jLabel23 = new javax.swing.JLabel();
        txtDepartamento = new javax.swing.JTextField();
        jLabel25 = new javax.swing.JLabel();
        txtUltima = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        txtInicioAusencia = new com.toedter.calendar.JDateChooser();
        jLabel12 = new javax.swing.JLabel();
        txtFinalAusencia = new com.toedter.calendar.JDateChooser();
        jLabel19 = new javax.swing.JLabel();
        txtIdPermisos = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        txtNombre2 = new javax.swing.JTextField();
        boxAusencias = new javax.swing.JComboBox<>();
        jLabel21 = new javax.swing.JLabel();
        btnAprobarAusencia = new javax.swing.JButton();
        jLabel24 = new javax.swing.JLabel();
        txtDepto = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        txtDiasAusencia = new javax.swing.JTextField();

        setPreferredSize(new java.awt.Dimension(824, 445));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(204, 255, 204));
        jPanel3.setMaximumSize(new java.awt.Dimension(824, 30));
        jPanel3.setPreferredSize(new java.awt.Dimension(824, 30));
        jPanel3.setLayout(null);

        jLabel1.setFont(new java.awt.Font("Broadway", 2, 24)); // NOI18N
        jLabel1.setText("Gestiones para Empleados");
        jPanel3.add(jLabel1);
        jLabel1.setBounds(0, 0, 370, 28);

        jLabel6.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel6.setText("Seleccionar Gestión:");
        jPanel3.add(jLabel6);
        jLabel6.setBounds(370, 30, 143, 30);

        btnBuscarEmpleado.setBackground(new java.awt.Color(255, 255, 102));
        btnBuscarEmpleado.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/abrir-esquema-de-carpeta.png"))); // NOI18N
        btnBuscarEmpleado.setText("Aceptar");
        btnBuscarEmpleado.setToolTipText("");
        btnBuscarEmpleado.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnBuscarEmpleado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarEmpleadoActionPerformed(evt);
            }
        });
        jPanel3.add(btnBuscarEmpleado);
        btnBuscarEmpleado.setBounds(730, 0, 90, 30);

        jLabel8.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel8.setText("Código del empleado (ID):");
        jPanel3.add(jLabel8);
        jLabel8.setBounds(370, 0, 180, 30);

        boxGestiones.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel3.add(boxGestiones);
        boxGestiones.setBounds(530, 40, 180, 30);

        buscarId.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        buscarId.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        jPanel3.add(buscarId);
        buscarId.setBounds(550, 1, 70, 30);

        lblTipo.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        lblTipo.setForeground(new java.awt.Color(255, 51, 51));
        lblTipo.setText("*Faltante");
        lblTipo.setToolTipText("");
        jPanel3.add(lblTipo);
        lblTipo.setBounds(710, 40, 54, 14);

        add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 70));

        jPanel1.setBackground(new java.awt.Color(87, 225, 179));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel7.setFont(new java.awt.Font("Georgia", 3, 18)); // NOI18N
        jLabel7.setText("VACACIONES");
        jLabel7.setToolTipText("");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 143, 20));

        jLabel10.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel10.setText("Final de Vacaciones:");
        jPanel1.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 110, -1, -1));

        txtInicioVacaciones.setEnabled(false);
        jPanel1.add(txtInicioVacaciones, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 80, 140, -1));

        txtFinalVacaciones.setEnabled(false);
        jPanel1.add(txtFinalVacaciones, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 140, 140, -1));

        jLabel11.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel11.setText("ID Empleado:");
        jPanel1.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 10, -1, -1));

        txtNombre.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtNombre.setEnabled(false);
        jPanel1.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 10, 290, -1));

        jLabel13.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel13.setText("Departamento:");
        jPanel1.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 40, -1, -1));

        txtDiasRestantes.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDiasRestantes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        txtDiasRestantes.setEnabled(false);
        jPanel1.add(txtDiasRestantes, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 130, 80, -1));

        jLabel14.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel14.setText("Inicio de Vacaciones:");
        jPanel1.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 60, -1, -1));

        jLabel15.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel15.setText("Días de vacaciones autorizados:");
        jPanel1.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 100, -1, -1));

        txtIdVacas.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtIdVacas.setEnabled(false);
        jPanel1.add(txtIdVacas, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 10, 140, -1));

        jLabel16.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel16.setText("Días disponibles restantes:");
        jPanel1.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 130, -1, -1));

        txtDiasDisponibles.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDiasDisponibles.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        txtDiasDisponibles.setEnabled(false);
        jPanel1.add(txtDiasDisponibles, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 70, 80, -1));

        jLabel17.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel17.setText("Días disponibles:");
        jPanel1.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 70, -1, -1));

        txtDiasAutorizados.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDiasAutorizados.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        txtDiasAutorizados.setEnabled(false);
        jPanel1.add(txtDiasAutorizados, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 100, 80, -1));

        btnAprobarVacaciones.setBackground(new java.awt.Color(134, 103, 191));
        btnAprobarVacaciones.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/avion (1).png"))); // NOI18N
        btnAprobarVacaciones.setText("Aprobar Vacaciones");
        btnAprobarVacaciones.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAprobarVacaciones.setEnabled(false);
        btnAprobarVacaciones.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAprobarVacacionesActionPerformed(evt);
            }
        });
        jPanel1.add(btnAprobarVacaciones, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 110, 170, 40));

        jLabel23.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel23.setText("Vacaciones calculadas hasta:");
        jPanel1.add(jLabel23, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 40, 190, -1));

        txtDepartamento.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDepartamento.setEnabled(false);
        jPanel1.add(txtDepartamento, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 40, 140, -1));

        jLabel25.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel25.setText("Nombre:");
        jPanel1.add(jLabel25, new org.netbeans.lib.awtextra.AbsoluteConstraints(430, 10, -1, -1));

        txtUltima.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtUltima.setToolTipText("");
        txtUltima.setEnabled(false);
        jPanel1.add(txtUltima, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 40, 190, -1));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 70, 830, 180));

        jPanel2.setBackground(new java.awt.Color(153, 255, 204));
        jPanel2.setForeground(new java.awt.Color(255, 255, 255));
        jPanel2.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel9.setFont(new java.awt.Font("Georgia", 3, 18)); // NOI18N
        jLabel9.setText("LICENCIAS Y SUSPENSIONES");
        jLabel9.setToolTipText("");
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 300, 20));

        jLabel18.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel18.setText("Inicio de ausencia:");
        jPanel2.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 60, -1, -1));

        txtInicioAusencia.setEnabled(false);
        jPanel2.add(txtInicioAusencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 80, 140, -1));

        jLabel12.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel12.setText("Final de ausencia:");
        jPanel2.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, -1, -1));

        txtFinalAusencia.setEnabled(false);
        jPanel2.add(txtFinalAusencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 130, 140, -1));

        jLabel19.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel19.setText("Dias de ausencia:");
        jPanel2.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 130, -1, 20));

        txtIdPermisos.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtIdPermisos.setEnabled(false);
        jPanel2.add(txtIdPermisos, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 10, 90, -1));

        jLabel20.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel20.setText("Nombre:");
        jPanel2.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 10, -1, -1));

        txtNombre2.setEnabled(false);
        jPanel2.add(txtNombre2, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 10, 240, 30));

        boxAusencias.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        boxAusencias.setEnabled(false);
        jPanel2.add(boxAusencias, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 90, 200, 30));

        jLabel21.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel21.setText("Departamento:");
        jPanel2.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 40, -1, -1));

        btnAprobarAusencia.setBackground(new java.awt.Color(134, 103, 191));
        btnAprobarAusencia.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/boton-de-avance (1).png"))); // NOI18N
        btnAprobarAusencia.setText("Aprobar Ausencia");
        btnAprobarAusencia.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAprobarAusencia.setEnabled(false);
        btnAprobarAusencia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAprobarAusenciaActionPerformed(evt);
            }
        });
        jPanel2.add(btnAprobarAusencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 110, 170, 40));

        jLabel24.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel24.setText("ID Empleado:");
        jPanel2.add(jLabel24, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 10, -1, -1));

        txtDepto.setEnabled(false);
        jPanel2.add(txtDepto, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 40, 140, -1));

        jLabel22.setFont(new java.awt.Font("Georgia", 0, 14)); // NOI18N
        jLabel22.setText("Motivo de la ausencia:");
        jPanel2.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 60, -1, 20));

        txtDiasAusencia.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtDiasAusencia.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        txtDiasAusencia.setEnabled(false);
        jPanel2.add(txtDiasAusencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 150, 80, -1));

        add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 830, 200));
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarEmpleadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarEmpleadoActionPerformed
        actualizarEstadoAusencias();
        try {
            int id = Integer.parseInt(buscarId.getText().trim());
            if (boxGestiones.getSelectedIndex() == 0) {
                lblTipo.setVisible(true);
            } else {
                lblTipo.setVisible(false);
                String seleccion = boxGestiones.getSelectedItem().toString();
                switch (seleccion) {
                    case "Vacaciones":
                        actualizarDiasVacaciones(id);
                        restaurarCamposSuspension();
                        cargarInformacionVacaciones(id);
                        break;
                    case "Ausencias y susepensiones":
                        restaurarCamposVacas();
                        cargarInformacionSuspension(id);
                        break;                 
                }
            }
        } catch (NumberFormatException e){
            javax.swing.JOptionPane.showMessageDialog(this, "El ID ingresado es incorrecto...\n"
                    + "Asegurese de ingresar un valor numerico entero para continuar.\n" + e, "Atención", javax.swing.JOptionPane.ERROR_MESSAGE);
        }  
    }//GEN-LAST:event_btnBuscarEmpleadoActionPerformed

    private void btnAprobarVacacionesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAprobarVacacionesActionPerformed
        // TODO add your handling code here:
        int diasSobrantes = Integer.parseInt(txtDiasRestantes.getText().trim());
        if (diasSobrantes < 0) {
            
            javax.swing.JOptionPane.showMessageDialog(this, "No hay suficientes dias disponibles para asignar vacaciones.", 
                        "Información", javax.swing.JOptionPane.ERROR_MESSAGE);
            
        } else {
            
            int diasAutorizados = Integer.parseInt(txtDiasAutorizados.getText().trim());
            int idEmpleado = Integer.parseInt(txtIdVacas.getText().trim());
            Date inicio = txtInicioVacaciones.getDate();
            Date finalVacas = txtFinalVacaciones.getDate();
            String motivo = "Vacaciones";
            
            crearAusencia(idEmpleado, inicio, finalVacas, motivo, diasAutorizados);
            
        }
    }//GEN-LAST:event_btnAprobarVacacionesActionPerformed

    private void btnAprobarAusenciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAprobarAusenciaActionPerformed
        // TODO add your handling code here:
        if (txtFinalAusencia.getDate() != null && boxAusencias.getSelectedIndex() != 0) {
        
            int idEmpleado = Integer.parseInt(txtIdPermisos.getText().trim());
            Date inicio = txtInicioAusencia.getDate();
            Date finalAusencia = txtFinalAusencia.getDate();
            String motivo = boxAusencias.getSelectedItem().toString();
            int diasAutorizados = Integer.parseInt(txtDiasAusencia.getText().trim());
            
            crearAusencia(idEmpleado, inicio, finalAusencia, motivo, diasAutorizados);
            
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "Complete los campos necesarios para autorizar una suspensión", 
                        "Información", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAprobarAusenciaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> boxAusencias;
    private javax.swing.JComboBox<String> boxGestiones;
    private javax.swing.JButton btnAprobarAusencia;
    private javax.swing.JButton btnAprobarVacaciones;
    private javax.swing.JButton btnBuscarEmpleado;
    private javax.swing.JTextField buscarId;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JTextField txtDepartamento;
    private javax.swing.JTextField txtDepto;
    private javax.swing.JTextField txtDiasAusencia;
    private javax.swing.JTextField txtDiasAutorizados;
    private javax.swing.JTextField txtDiasDisponibles;
    private javax.swing.JTextField txtDiasRestantes;
    private com.toedter.calendar.JDateChooser txtFinalAusencia;
    private com.toedter.calendar.JDateChooser txtFinalVacaciones;
    private javax.swing.JTextField txtIdPermisos;
    private javax.swing.JTextField txtIdVacas;
    private com.toedter.calendar.JDateChooser txtInicioAusencia;
    private com.toedter.calendar.JDateChooser txtInicioVacaciones;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtNombre2;
    private javax.swing.JTextField txtUltima;
    // End of variables declaration//GEN-END:variables
}
