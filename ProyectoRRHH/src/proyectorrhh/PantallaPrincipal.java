 package proyectorrhh;

import Conexion.Conexion;
import java.awt.BorderLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import javax.swing.JPanel;

public class PantallaPrincipal extends javax.swing.JFrame {
    private String tipoDeUsuario;
    public PantallaPrincipal(String userName, String tipoUsuario) {
        initComponents();
        actualizarEstadoContratos();
        tipoDeUsuario = tipoUsuario;
        txtUsuario.setText(userName);
        txtTipoUsuario.setText(tipoUsuario);
        PanelPrincipal p1 = new PanelPrincipal();
        MostrarPanel(p1);
        validarTipoUsuario(tipoUsuario);
    }
    public PantallaPrincipal() {
         initComponents();       
    }
    
    private void MostrarPanel(JPanel p) {
        p.setSize(824, 445);
        p.setLocation(0, 0);
        panelContenedor.removeAll();
        panelContenedor.add(p, BorderLayout.CENTER);
        panelContenedor.revalidate();
        panelContenedor.repaint();
    }
    
    private void validarTipoUsuario(String tipoUsuario) {
        if (tipoUsuario.equals("Reclutador")) {
            menuUsuarios.setEnabled(false);
            menuAcciones.setEnabled(false);
        } else if (tipoUsuario.equals("Operador")) {
            menuGestion.setEnabled(false);
            menuUsuarios.setEnabled(false);
        }
    }
    
    public void actualizarEstadoContratos() {
        Conexion conexion = new Conexion();
        Connection conn = conexion.getConexion();

        String sqlConsulta = "SELECT idContrato, fechaContrato, fechaFinalContrato, estadoContrato FROM contrato";
        String sqlActualizar = "UPDATE contrato SET estadoContrato = ? WHERE idContrato = ?";

        try {
            PreparedStatement pstmtConsulta = conn.prepareStatement(sqlConsulta);
            ResultSet rsContratos = pstmtConsulta.executeQuery();

            Date fechaActual = new Date();

            while (rsContratos.next()) {
                int idContrato = rsContratos.getInt("idContrato");
                Date fechaContrato = rsContratos.getDate("fechaContrato");
                Date fechaFinalContrato = rsContratos.getDate("fechaFinalContrato");
                String estadoContrato = rsContratos.getString("estadoContrato");

                // Verificar si debe cambiar de "En espera" a "Activo"
                if ("En espera".equals(estadoContrato) && fechaContrato != null && fechaContrato.before(fechaActual)) {
                    actualizarEstadoContrato(conn, sqlActualizar, "Activo", idContrato);
                }
                // Verificar si debe cambiar de "Activo" a "Terminado"
                else if ("Activo".equals(estadoContrato) && fechaFinalContrato != null && fechaFinalContrato.before(fechaActual)) {
                    actualizarEstadoContrato(conn, sqlActualizar, "Terminado", idContrato);
                }
            }

        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error al actualizar el estado de los contratos: " + e.getMessage(),
                    "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexion.cerrarConexion();
        }
    }

    private void actualizarEstadoContrato(Connection conn, String sqlActualizar, String nuevoEstado, int idContrato) throws SQLException {
        PreparedStatement pstmtActualizar = conn.prepareStatement(sqlActualizar);
        pstmtActualizar.setString(1, nuevoEstado);
        pstmtActualizar.setInt(2, idContrato);
        pstmtActualizar.executeUpdate();
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelContenedor = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        txtTipoUsuario = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JLabel();
        barraMenu = new javax.swing.JMenuBar();
        menuInicio = new javax.swing.JMenu();
        menuVolver = new javax.swing.JMenuItem();
        menuCerrar = new javax.swing.JMenuItem();
        menuGestion = new javax.swing.JMenu();
        menuContratar = new javax.swing.JMenuItem();
        menuPerfiles = new javax.swing.JMenuItem();
        menuActualizar = new javax.swing.JMenuItem();
        menuMovimientos = new javax.swing.JMenuItem();
        menuVacaciones = new javax.swing.JMenuItem();
        menuContratos = new javax.swing.JMenuItem();
        menuDespidos = new javax.swing.JMenuItem();
        menuAdministrador = new javax.swing.JMenu();
        menuAcciones = new javax.swing.JMenuItem();
        menuReportes = new javax.swing.JMenuItem();
        menuUsuarios = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("EcoThreads");
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        panelContenedor.setBackground(new java.awt.Color(87, 225, 179));

        javax.swing.GroupLayout panelContenedorLayout = new javax.swing.GroupLayout(panelContenedor);
        panelContenedor.setLayout(panelContenedorLayout);
        panelContenedorLayout.setHorizontalGroup(
            panelContenedorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 824, Short.MAX_VALUE)
        );
        panelContenedorLayout.setVerticalGroup(
            panelContenedorLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 445, Short.MAX_VALUE)
        );

        getContentPane().add(panelContenedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 20, -1, -1));

        jPanel1.setBackground(new java.awt.Color(56, 204, 56));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtTipoUsuario.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtTipoUsuario.setForeground(new java.awt.Color(255, 255, 255));
        txtTipoUsuario.setText("Funcion");
        jPanel1.add(txtTipoUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(700, 0, 120, 20));

        jLabel2.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Usuario:");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 70, 20));

        txtUsuario.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        txtUsuario.setForeground(new java.awt.Color(255, 255, 255));
        jPanel1.add(txtUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 0, 330, 20));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 830, 20));

        barraMenu.setBackground(new java.awt.Color(255, 102, 255));

        menuInicio.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/casa (1).png"))); // NOI18N
        menuInicio.setText("Inicio");
        menuInicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuInicioActionPerformed(evt);
            }
        });

        menuVolver.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/flecha-de-respuesta.png"))); // NOI18N
        menuVolver.setText("Volver al inicio");
        menuVolver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuVolverActionPerformed(evt);
            }
        });
        menuInicio.add(menuVolver);

        menuCerrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/boton-de-encendido-apagado.png"))); // NOI18N
        menuCerrar.setText("Cerrar sesión");
        menuCerrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuCerrarActionPerformed(evt);
            }
        });
        menuInicio.add(menuCerrar);

        barraMenu.add(menuInicio);

        menuGestion.setBackground(new java.awt.Color(153, 255, 255));
        menuGestion.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/hombre (1).png"))); // NOI18N
        menuGestion.setText("Gestión de Empleados");

        menuContratar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/usuarios-de-perfil-de-grupo.png"))); // NOI18N
        menuContratar.setText("Nuevos empleados");
        menuContratar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuContratarActionPerformed(evt);
            }
        });
        menuGestion.add(menuContratar);

        menuPerfiles.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/ojo-abierto (1).png"))); // NOI18N
        menuPerfiles.setText("Perfil de empleados");
        menuPerfiles.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuPerfilesActionPerformed(evt);
            }
        });
        menuGestion.add(menuPerfiles);

        menuActualizar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/spinner-de-puntos (1).png"))); // NOI18N
        menuActualizar.setText("Actualizar datos personales");
        menuActualizar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuActualizarActionPerformed(evt);
            }
        });
        menuGestion.add(menuActualizar);

        menuMovimientos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/simbolo-de-flechas-de-retweet.png"))); // NOI18N
        menuMovimientos.setText("Movimientos de personal");
        menuMovimientos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuMovimientosActionPerformed(evt);
            }
        });
        menuGestion.add(menuMovimientos);

        menuVacaciones.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/calendario-con-carpeta-de-primav.png"))); // NOI18N
        menuVacaciones.setText("Vacaciones y Licencias");
        menuVacaciones.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuVacacionesActionPerformed(evt);
            }
        });
        menuGestion.add(menuVacaciones);

        menuContratos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/archivo-de-texto.png"))); // NOI18N
        menuContratos.setText("Nuevos contratos");
        menuContratos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuContratosActionPerformed(evt);
            }
        });
        menuGestion.add(menuContratos);

        menuDespidos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/marca-de-cruz-sobre-un-fondo-de-circulo-negro.png"))); // NOI18N
        menuDespidos.setText("Finalizaciones de contrato");
        menuDespidos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuDespidosActionPerformed(evt);
            }
        });
        menuGestion.add(menuDespidos);

        barraMenu.add(menuGestion);

        menuAdministrador.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/varita-magica.png"))); // NOI18N
        menuAdministrador.setText("Acciones");
        menuAdministrador.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuAdministradorActionPerformed(evt);
            }
        });

        menuAcciones.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/libro.png"))); // NOI18N
        menuAcciones.setText("Acciones de personal");
        menuAcciones.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuAccionesActionPerformed(evt);
            }
        });
        menuAdministrador.add(menuAcciones);

        menuReportes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/archivo-de-texto.png"))); // NOI18N
        menuReportes.setText("Reportes");
        menuReportes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuReportesActionPerformed(evt);
            }
        });
        menuAdministrador.add(menuReportes);

        menuUsuarios.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/candado (1).png"))); // NOI18N
        menuUsuarios.setText("Gestión de usuarios del sistema");
        menuUsuarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                menuUsuariosActionPerformed(evt);
            }
        });
        menuAdministrador.add(menuUsuarios);

        barraMenu.add(menuAdministrador);

        setJMenuBar(barraMenu);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void menuContratarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuContratarActionPerformed
        // TODO add your handling code here:
        PanelContratacion pC = new PanelContratacion();
        MostrarPanel(pC);
    }//GEN-LAST:event_menuContratarActionPerformed

    private void menuInicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuInicioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_menuInicioActionPerformed

    private void menuVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuVolverActionPerformed
        // TODO add your handling code here:
        PanelPrincipal p1 = new PanelPrincipal();
        MostrarPanel(p1);
    }//GEN-LAST:event_menuVolverActionPerformed

    private void menuCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuCerrarActionPerformed
        // TODO add your handling code here:
        System.exit(0);
    }//GEN-LAST:event_menuCerrarActionPerformed

    private void menuActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuActualizarActionPerformed
        // TODO add your handling code here:
        PanelActualizar pA = new PanelActualizar();
        MostrarPanel(pA);
    }//GEN-LAST:event_menuActualizarActionPerformed

    private void menuVacacionesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuVacacionesActionPerformed
        // TODO add your handling code here:
        PanelGestiones pG = new PanelGestiones();
        MostrarPanel(pG);
    }//GEN-LAST:event_menuVacacionesActionPerformed

    private void menuPerfilesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuPerfilesActionPerformed
        // TODO add your handling code here:
        PanelPerfiles pP = new PanelPerfiles();
        MostrarPanel(pP);
    }//GEN-LAST:event_menuPerfilesActionPerformed

    private void menuContratosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuContratosActionPerformed
        // TODO add your handling code here:
        PanelContratos pC = new PanelContratos();
        MostrarPanel(pC);
    }//GEN-LAST:event_menuContratosActionPerformed

    private void menuAccionesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuAccionesActionPerformed
        // TODO add your handling code here:
        PanelAcciones pA = new PanelAcciones();
        MostrarPanel(pA);
        
    }//GEN-LAST:event_menuAccionesActionPerformed

    private void menuAdministradorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuAdministradorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_menuAdministradorActionPerformed

    private void menuUsuariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuUsuariosActionPerformed
        // TODO add your handling code here:
        PanelUsuarios pU = new PanelUsuarios();
        MostrarPanel(pU);
    }//GEN-LAST:event_menuUsuariosActionPerformed

    private void menuReportesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuReportesActionPerformed
        // TODO add your handling code here:
        PanelReportes pR = new PanelReportes(tipoDeUsuario);
        MostrarPanel(pR);
    }//GEN-LAST:event_menuReportesActionPerformed

    private void menuMovimientosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuMovimientosActionPerformed
        // TODO add your handling code here:
        PanelMovimientos pM = new PanelMovimientos();
        MostrarPanel(pM);
    }//GEN-LAST:event_menuMovimientosActionPerformed

    private void menuDespidosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_menuDespidosActionPerformed
        // TODO add your handling code here:
        PanelDespidos pD = new PanelDespidos();
        MostrarPanel(pD);
    }//GEN-LAST:event_menuDespidosActionPerformed

    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(PantallaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(PantallaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(PantallaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(PantallaPrincipal.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        
        
        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new PantallaPrincipal().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenuBar barraMenu;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JMenuItem menuAcciones;
    private javax.swing.JMenuItem menuActualizar;
    private javax.swing.JMenu menuAdministrador;
    private javax.swing.JMenuItem menuCerrar;
    private javax.swing.JMenuItem menuContratar;
    private javax.swing.JMenuItem menuContratos;
    private javax.swing.JMenuItem menuDespidos;
    private javax.swing.JMenu menuGestion;
    private javax.swing.JMenu menuInicio;
    private javax.swing.JMenuItem menuMovimientos;
    private javax.swing.JMenuItem menuPerfiles;
    private javax.swing.JMenuItem menuReportes;
    private javax.swing.JMenuItem menuUsuarios;
    private javax.swing.JMenuItem menuVacaciones;
    private javax.swing.JMenuItem menuVolver;
    private javax.swing.JPanel panelContenedor;
    private javax.swing.JLabel txtTipoUsuario;
    private javax.swing.JLabel txtUsuario;
    // End of variables declaration//GEN-END:variables
}
