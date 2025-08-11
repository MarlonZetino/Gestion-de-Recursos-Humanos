package proyectorrhh;
public class PanelPrincipal extends javax.swing.JPanel {
    public PanelPrincipal() {
        initComponents();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblImagen = new javax.swing.JLabel();
        lblNombre = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblNombre1 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(87, 225, 179));
        setPreferredSize(new java.awt.Dimension(824, 385));
        setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblImagen.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/LogoEmpresa.jpg"))); // NOI18N
        add(lblImagen, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 180, 180));

        lblNombre.setFont(new java.awt.Font("Corbel", 3, 36)); // NOI18N
        lblNombre.setText("¿Quienes somos?");
        add(lblNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 50, 290, -1));

        jPanel1.setBackground(new java.awt.Color(87, 225, 179));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/Foto 1 (1).jpg"))); // NOI18N
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 0, -1, -1));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/Foto 2 (1).png"))); // NOI18N
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(334, 0, -1, -1));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Iconos/Foto 3 (1).jpg"))); // NOI18N
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(645, 0, -1, -1));

        add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 270, 830, 170));

        lblNombre1.setFont(new java.awt.Font("Corbel", 3, 36)); // NOI18N
        lblNombre1.setText("EcoThreads");
        add(lblNombre1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel4.setText("Los valores que manejamos nos posicionan como una empresa socialmente responsable.");
        add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 160, 660, 50));

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel5.setText("Somos una empresa que innova en calidad y lidera el mercado textil en Guatemala");
        add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 80, 660, 50));

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel6.setText("Nuestra filosofía organizacional nos llevará mas lejos.");
        add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 120, 660, 50));
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblImagen;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblNombre1;
    // End of variables declaration//GEN-END:variables
}
