package proyectorrhh;
import Conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Inicio extends javax.swing.JFrame {
    
    public Inicio() {
        initComponents();
    }
    public void limpiarCampos() {
        txtUsuario.setText("");
        txtContra.setText("");
        txtUsuario.requestFocusInWindow();
    }  
    
    //VALIDAR EL USUARIO Y LA CONTRASEÑA EN LA BASE DE DATOS
    public void validarUsuarios(String nombreUsuario, String contraseña) {
        //ESTABLECER LA CONEXION
        Conexion conexionDB = new Conexion();
        Connection conn = conexionDB.getConexion();

        //VALIDAR LA CONEXION
        if (conn == null) {
            System.out.println("Error: la conexión a la base de datos no se estableció.");
            return;
        }
        //SENTENCIA PARA EJECUTAR DENTRO DE LA CONEXION
        String sql = "SELECT contraseña, tipoUsuario FROM Usuarios WHERE BINARY usuario = ?";

        try {
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nombreUsuario);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Valida la contraseña
                String contraseñaAlmacenada = rs.getString("contraseña");
                if (contraseñaAlmacenada.equals(contraseña)) {
                    String tipoUsuario = rs.getString("tipoUsuario");

                    javax.swing.JOptionPane.showMessageDialog(this, "Bienvenido " + nombreUsuario, 
                            "Éxito", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                        this.dispose();
                        PantallaPrincipal pantallaPrincipal = new PantallaPrincipal(nombreUsuario, tipoUsuario);
                        pantallaPrincipal.setVisible(true);

                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "Contraseña incorrecta", 
                            "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                    limpiarCampos();
                }
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Usuario no encontrado", 
                        "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                limpiarCampos();

            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e, 
                            "Información", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            conexionDB.cerrarConexion(); // Cierra la conexión al final
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtUsuario = new java.awt.TextField();
        txtContra = new java.awt.TextField();
        jPanel1 = new javax.swing.JPanel();
        btnIngresar = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Inicio de Sesión");
        setBackground(new java.awt.Color(51, 255, 255));
        setFocusTraversalPolicyProvider(true);
        setName("Inicio"); // NOI18N
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Lucida Fax", 1, 18)); // NOI18N
        jLabel1.setText("INICIO DE SESIÓN");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(102, 39, -1, -1));

        jLabel2.setFont(new java.awt.Font("Lucida Fax", 0, 14)); // NOI18N
        jLabel2.setText("Usuario:");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(44, 87, -1, -1));

        jLabel3.setFont(new java.awt.Font("Lucida Fax", 0, 14)); // NOI18N
        jLabel3.setText("Contraseña:");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(44, 125, -1, -1));

        txtUsuario.setPreferredSize(new java.awt.Dimension(150, 20));
        getContentPane().add(txtUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(173, 84, -1, -1));

        txtContra.setEchoChar('*');
        txtContra.setPreferredSize(new java.awt.Dimension(150, 20));
        getContentPane().add(txtContra, new org.netbeans.lib.awtextra.AbsoluteConstraints(173, 122, -1, -1));

        jPanel1.setBackground(new java.awt.Color(204, 255, 204));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnIngresar.setBackground(new java.awt.Color(2, 231, 155));
        btnIngresar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/desbloqueo-de-candado.png"))); // NOI18N
        btnIngresar.setText("INGRESAR");
        btnIngresar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnIngresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIngresarActionPerformed(evt);
            }
        });
        jPanel1.add(btnIngresar, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 160, 120, 30));

        btnSalir.setBackground(new java.awt.Color(2, 231, 155));
        btnSalir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/flecha-de-respuesta.png"))); // NOI18N
        btnSalir.setText("SALIR");
        btnSalir.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });
        jPanel1.add(btnSalir, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 160, 120, 30));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 360, 220));

        setBounds(500, 200, 371, 251);
    }// </editor-fold>//GEN-END:initComponents

    private void btnIngresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIngresarActionPerformed
        // TODO add your handling code here:
        String usuario = txtUsuario.getText();
        String password = txtContra.getText();
        validarUsuarios(usuario, password);
    }//GEN-LAST:event_btnIngresarActionPerformed

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        // TODO add your handling code here:
        System.exit(0);
    }//GEN-LAST:event_btnSalirActionPerformed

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
            java.util.logging.Logger.getLogger(Inicio.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Inicio.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Inicio.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Inicio.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Inicio().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnIngresar;
    private javax.swing.JButton btnSalir;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private java.awt.TextField txtContra;
    private java.awt.TextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
