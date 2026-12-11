/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package vista;
import java.util.ArrayList;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import modelo.ConsolaVideojuegos;
import modelo.EquipoReparacion;
import modelo.Laptop;
import modelo.NivelUrgencia;
import modelo.Smartphone;
import servicio.GestorTaller;
/**
 *
 * @author gerso
 */
public class FrmTechRepair extends javax.swing.JPanel {
    
   private final GestorTaller gestor = new GestorTaller();
    private final ButtonGroup grupoUrgencia = new ButtonGroup();
   
    public FrmTechRepair() {
        initComponents();
 
        configurarControles();
        actualizarTabla(gestor.filtrarPorEstado("TODOS"));
        actualizarRecaudacionTotal();
    }
    private void configurarControles() {
        
        cmbTipoEquipo.addActionListener(this::cmbTipoEquipoActionPerformed);
        btnRegistrarOrden.addActionListener(this::btnRegistrarOrdenActionPerformed);
        cmbFiltroEstado.addActionListener(e -> cmbFiltroEstadoActionPerformed(e));
        btnAvanzarEstado.addActionListener(this::btnAvanzarEstadoActionPerformed);
        
        grupoUrgencia.add(rdoNormal);
        grupoUrgencia.add(rdoPrioritario);
        grupoUrgencia.add(rdoGarantia);
        rdoNormal.setSelected(true);

        spnHorasManoObra.setModel(new SpinnerNumberModel(1, 1, 40, 1));
        spnCantidadControles.setModel(new SpinnerNumberModel(0, 0, 4, 1));

        tblOrdenes.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{"Orden", "Cliente", "Tipo", "Especificación", "Urgencia", "Estado", "Presupuesto"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        actualizarCamposPorTipoEquipo();
    }

    private void actualizarCamposPorTipoEquipo() {
        String seleccionado = String.valueOf(cmbTipoEquipo.getSelectedItem()).trim();

        boolean esSmartphone = seleccionado.equalsIgnoreCase("Smartphone");
        boolean esLaptop = seleccionado.equalsIgnoreCase("Laptop");
        boolean esConsola = seleccionado.startsWith("Consola");

        cmbSistemaOperativo.setEnabled(esSmartphone);
        chkCambioPantalla.setEnabled(esSmartphone);

        chkEsGamer.setEnabled(esLaptop);
        chkRepuestoImportado.setEnabled(esLaptop);

        spnCantidadControles.setEnabled(esConsola);
    }
    private NivelUrgencia obtenerUrgenciaSeleccionada() {
        if (rdoPrioritario.isSelected()) {
            return NivelUrgencia.PRIORITARIO;
        }
        if (rdoGarantia.isSelected()) {
            return NivelUrgencia.GARANTIA;
        }
        return NivelUrgencia.NORMAL;
    }

    private void actualizarTabla(ArrayList<EquipoReparacion> ordenes) {
        DefaultTableModel modeloTabla = (DefaultTableModel) tblOrdenes.getModel();
        modeloTabla.setRowCount(0);

        for (EquipoReparacion orden : ordenes) {
            String tipo;
            if (orden instanceof Smartphone) {
                tipo = "Smartphone";
            } else if (orden instanceof Laptop) {
                tipo = "Laptop";
            } else if (orden instanceof ConsolaVideojuegos) {
                tipo = "Consola de Videojuegos";
            } else {
                tipo = orden.getClass().getSimpleName();
            }

            String urgenciaTexto = orden.getUrgencia() == NivelUrgencia.NORMAL ? "Normal"
                    : orden.getUrgencia() == NivelUrgencia.PRIORITARIO ? "Prioritario"
                    : "Garantía";

            modeloTabla.addRow(new Object[]{
                orden.getCodigoOrden(),
                orden.getNombreCliente(),
                tipo,
                orden.getEspecificacionTecnica(),
                urgenciaTexto,
                orden.getEstado().name(),
                String.format("L %.2f", orden.calcularPresupuesto())
            });
        }
    }

    private void actualizarRecaudacionTotal() {
        double total = gestor.calcularRecaudacionTotal();
        lblRecaudacionTotal.setText(String.format("L %.2f", total));
    }

    private void limpiarFormulario() {
        txtNombreCliente.setText("");
        txtFallaReportada.setText("");
        cmbTipoEquipo.setSelectedIndex(0);
        cmbSistemaOperativo.setSelectedIndex(0);
        chkCambioPantalla.setSelected(false);
        chkEsGamer.setSelected(false);
        chkRepuestoImportado.setSelected(false);
        spnCantidadControles.setValue(0);
        rdoNormal.setSelected(true);
        chkRespaldoDatos.setSelected(false);
        chkLimpiezaInterna.setSelected(false);
        spnHorasManoObra.setValue(1);
        actualizarCamposPorTipoEquipo();
        txtNombreCliente.requestFocus();
    }
    
    private void cmbTipoEquipoActionPerformed(java.awt.event.ActionEvent evt) {
        actualizarCamposPorTipoEquipo();
    }

    private void btnRegistrarOrdenActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            String cliente = txtNombreCliente.getText();
            String falla = txtFallaReportada.getText();
            NivelUrgencia urgencia = obtenerUrgenciaSeleccionada();
            int horas = (Integer) spnHorasManoObra.getValue();
            boolean respaldo = chkRespaldoDatos.isSelected();
            boolean limpieza = chkLimpiezaInterna.isSelected();

            String tipoSeleccionado = String.valueOf(cmbTipoEquipo.getSelectedItem()).trim();
            EquipoReparacion nuevaOrden;

            if (tipoSeleccionado.equalsIgnoreCase("Smartphone")) {
                String so = String.valueOf(cmbSistemaOperativo.getSelectedItem());
                boolean pantalla = chkCambioPantalla.isSelected();
                nuevaOrden = new Smartphone(cliente, falla, urgencia, horas, respaldo, limpieza, so, pantalla);
            } else if (tipoSeleccionado.equalsIgnoreCase("Laptop")) {
                boolean gamer = chkEsGamer.isSelected();
                boolean repuesto = chkRepuestoImportado.isSelected();
                nuevaOrden = new Laptop(cliente, falla, urgencia, horas, respaldo, limpieza, gamer, repuesto);
            } else {
                int controles = (Integer) spnCantidadControles.getValue();
                nuevaOrden = new ConsolaVideojuegos(cliente, falla, urgencia, horas, respaldo, limpieza, controles);
            }

            gestor.registrarOrden(nuevaOrden);
            String filtroActual = String.valueOf(cmbFiltroEstado.getSelectedItem());
            actualizarTabla(gestor.filtrarPorEstado(filtroActual));
            actualizarRecaudacionTotal();
            limpiarFormulario();

            JOptionPane.showMessageDialog(this,
                    "Orden registrada: " + nuevaOrden.getCodigoOrden(),
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
   private void cmbFiltroEstadoActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            String filtro = String.valueOf(cmbFiltroEstado.getSelectedItem());
            actualizarTabla(gestor.filtrarPorEstado(filtro));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Filtro", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void btnAvanzarEstadoActionPerformed(java.awt.event.ActionEvent evt) {
        int filaSeleccionada = tblOrdenes.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una orden en la tabla para avanzar su estado.",
                    "Sin selección",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String codigoOrden = String.valueOf(tblOrdenes.getValueAt(filaSeleccionada, 0));
        try {
            gestor.avanzarEstado(codigoOrden);
            String filtroActual = String.valueOf(cmbFiltroEstado.getSelectedItem());
            actualizarTabla(gestor.filtrarPorEstado(filtroActual));
            actualizarRecaudacionTotal();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Estado de orden",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
   

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTopRegistro = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtNombreCliente = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtFallaReportada = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cmbTipoEquipo = new javax.swing.JComboBox<>();
        pnlDetallesEspecificos = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        cmbSistemaOperativo = new javax.swing.JComboBox<>();
        chkCambioPantalla = new javax.swing.JCheckBox();
        jLabel6 = new javax.swing.JLabel();
        chkEsGamer = new javax.swing.JCheckBox();
        chkRepuestoImportado = new javax.swing.JCheckBox();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        spnCantidadControles = new javax.swing.JSpinner();
        pnlUrgenciaServicios = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        rdoNormal = new javax.swing.JRadioButton();
        rdoPrioritario = new javax.swing.JRadioButton();
        rdoGarantia = new javax.swing.JRadioButton();
        chkRespaldoDatos = new javax.swing.JCheckBox();
        chkLimpiezaInterna = new javax.swing.JCheckBox();
        jLabel10 = new javax.swing.JLabel();
        spnHorasManoObra = new javax.swing.JSpinner();
        btnRegistrarOrden = new javax.swing.JButton();
        pnlOrdenesRegistradas = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        cmbFiltroEstado = new javax.swing.JComboBox<>();
        btnAvanzarEstado = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblOrdenes = new javax.swing.JTable();
        pnlFooter = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        lblRecaudacionTotal = new javax.swing.JLabel();

        pnlTopRegistro.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Top Panel/ REGISTRO", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(153, 153, 153))); // NOI18N
        pnlTopRegistro.setToolTipText("REGISTRO");

        jLabel1.setText("Nombre de Cliente:");

        jLabel2.setText("Falla Reportada :");

        jLabel3.setText("Tipo de Equipo:");

        cmbTipoEquipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Smartphone", "Laptop", "Consola de Videojuegos " }));

        pnlDetallesEspecificos.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Detalles Especificos", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(153, 153, 153))); // NOI18N

        jLabel4.setText("Smartphone:");

        jLabel5.setText("Sistema Operativo:");

        cmbSistemaOperativo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Android", "iOS" }));

        chkCambioPantalla.setText("Cambio de pantalla");

        jLabel6.setText("Laptop:");

        chkEsGamer.setText("Es Laptop Gamer ");

        chkRepuestoImportado.setText("Repuesto importado");

        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));

        jLabel7.setText("Consola:");

        jLabel8.setText("Cantidad Contorles (0-4):");

        javax.swing.GroupLayout pnlDetallesEspecificosLayout = new javax.swing.GroupLayout(pnlDetallesEspecificos);
        pnlDetallesEspecificos.setLayout(pnlDetallesEspecificosLayout);
        pnlDetallesEspecificosLayout.setHorizontalGroup(
            pnlDetallesEspecificosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetallesEspecificosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlDetallesEspecificosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator1)
                    .addGroup(pnlDetallesEspecificosLayout.createSequentialGroup()
                        .addGroup(pnlDetallesEspecificosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addGroup(pnlDetallesEspecificosLayout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbSistemaOperativo, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(chkCambioPantalla)
                            .addComponent(jLabel6)
                            .addComponent(chkEsGamer)
                            .addComponent(chkRepuestoImportado)
                            .addComponent(jLabel7)
                            .addGroup(pnlDetallesEspecificosLayout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(spnCantidadControles, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 104, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlDetallesEspecificosLayout.setVerticalGroup(
            pnlDetallesEspecificosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetallesEspecificosLayout.createSequentialGroup()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlDetallesEspecificosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmbSistemaOperativo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkCambioPantalla)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkEsGamer)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkRepuestoImportado)
                .addGap(27, 27, 27)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlDetallesEspecificosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(spnCantidadControles, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlUrgenciaServicios.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Urgencia y Servicios Adicionales", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(153, 153, 153))); // NOI18N

        jLabel9.setText("Urgencia:");

        rdoNormal.setText("Normal");

        rdoPrioritario.setText("Prioritario");

        rdoGarantia.setText("Garantia");

        chkRespaldoDatos.setText("Respaldo de datos (+L200)");

        chkLimpiezaInterna.setText("Limpieza Interna (+L150)");

        jLabel10.setText("Horas Mano de Obra (1-40)");

        btnRegistrarOrden.setText("Registrar Orden");

        javax.swing.GroupLayout pnlUrgenciaServiciosLayout = new javax.swing.GroupLayout(pnlUrgenciaServicios);
        pnlUrgenciaServicios.setLayout(pnlUrgenciaServiciosLayout);
        pnlUrgenciaServiciosLayout.setHorizontalGroup(
            pnlUrgenciaServiciosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUrgenciaServiciosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlUrgenciaServiciosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel9)
                    .addComponent(rdoNormal)
                    .addComponent(rdoPrioritario)
                    .addComponent(rdoGarantia)
                    .addComponent(chkRespaldoDatos)
                    .addComponent(chkLimpiezaInterna)
                    .addGroup(pnlUrgenciaServiciosLayout.createSequentialGroup()
                        .addComponent(jLabel10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(spnHorasManoObra, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnRegistrarOrden))
                .addContainerGap(148, Short.MAX_VALUE))
        );
        pnlUrgenciaServiciosLayout.setVerticalGroup(
            pnlUrgenciaServiciosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlUrgenciaServiciosLayout.createSequentialGroup()
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rdoNormal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rdoPrioritario)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(rdoGarantia)
                .addGap(18, 18, 18)
                .addComponent(chkRespaldoDatos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkLimpiezaInterna)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlUrgenciaServiciosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10)
                    .addComponent(spnHorasManoObra, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addComponent(btnRegistrarOrden, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 17, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlTopRegistroLayout = new javax.swing.GroupLayout(pnlTopRegistro);
        pnlTopRegistro.setLayout(pnlTopRegistroLayout);
        pnlTopRegistroLayout.setHorizontalGroup(
            pnlTopRegistroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopRegistroLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlTopRegistroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlTopRegistroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtFallaReportada, javax.swing.GroupLayout.DEFAULT_SIZE, 121, Short.MAX_VALUE)
                    .addComponent(txtNombreCliente)
                    .addComponent(cmbTipoEquipo, 0, 1, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(pnlDetallesEspecificos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlUrgenciaServicios, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlTopRegistroLayout.setVerticalGroup(
            pnlTopRegistroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTopRegistroLayout.createSequentialGroup()
                .addGroup(pnlTopRegistroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlDetallesEspecificos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(pnlTopRegistroLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(pnlTopRegistroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnlTopRegistroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(txtFallaReportada, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(pnlTopRegistroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(cmbTipoEquipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(pnlUrgenciaServicios, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );

        pnlOrdenesRegistradas.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Ordenes Registradas", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(153, 153, 153))); // NOI18N

        jLabel11.setText("Filtrar por Estado:");

        cmbFiltroEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "RECIBIDO", "EN_DIAGNOSTICO", "LISTO_ENTREGA" }));

        btnAvanzarEstado.setText("Avanzar Estado");

        tblOrdenes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Orden ", "Cliente", "Tipo", "Especificacion", "Urgencia", "Estado", "Presupuesto"
            }
        ));
        jScrollPane1.setViewportView(tblOrdenes);

        javax.swing.GroupLayout pnlOrdenesRegistradasLayout = new javax.swing.GroupLayout(pnlOrdenesRegistradas);
        pnlOrdenesRegistradas.setLayout(pnlOrdenesRegistradasLayout);
        pnlOrdenesRegistradasLayout.setHorizontalGroup(
            pnlOrdenesRegistradasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlOrdenesRegistradasLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlOrdenesRegistradasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(pnlOrdenesRegistradasLayout.createSequentialGroup()
                        .addComponent(jLabel11)
                        .addGap(18, 18, 18)
                        .addComponent(cmbFiltroEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnAvanzarEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlOrdenesRegistradasLayout.setVerticalGroup(
            pnlOrdenesRegistradasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlOrdenesRegistradasLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlOrdenesRegistradasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(cmbFiltroEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAvanzarEstado))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(323, 323, 323))
        );

        pnlFooter.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "RECAUDACION", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 0, 12), new java.awt.Color(153, 153, 153))); // NOI18N

        jLabel12.setText("RECAUDACION PROYECTADA TOTAL :");

        lblRecaudacionTotal.setText("L 0.00");

        javax.swing.GroupLayout pnlFooterLayout = new javax.swing.GroupLayout(pnlFooter);
        pnlFooter.setLayout(pnlFooterLayout);
        pnlFooterLayout.setHorizontalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFooterLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblRecaudacionTotal)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFooterLayout.setVerticalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlFooterLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                    .addComponent(lblRecaudacionTotal))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlTopRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlOrdenesRegistradas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(pnlFooter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(pnlTopRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlOrdenesRegistradas, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlFooter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(195, 195, 195))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAvanzarEstado;
    private javax.swing.JButton btnRegistrarOrden;
    private javax.swing.JCheckBox chkCambioPantalla;
    private javax.swing.JCheckBox chkEsGamer;
    private javax.swing.JCheckBox chkLimpiezaInterna;
    private javax.swing.JCheckBox chkRepuestoImportado;
    private javax.swing.JCheckBox chkRespaldoDatos;
    private javax.swing.JComboBox<String> cmbFiltroEstado;
    private javax.swing.JComboBox<String> cmbSistemaOperativo;
    private javax.swing.JComboBox<String> cmbTipoEquipo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblRecaudacionTotal;
    private javax.swing.JPanel pnlDetallesEspecificos;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlOrdenesRegistradas;
    private javax.swing.JPanel pnlTopRegistro;
    private javax.swing.JPanel pnlUrgenciaServicios;
    private javax.swing.JRadioButton rdoGarantia;
    private javax.swing.JRadioButton rdoNormal;
    private javax.swing.JRadioButton rdoPrioritario;
    private javax.swing.JSpinner spnCantidadControles;
    private javax.swing.JSpinner spnHorasManoObra;
    private javax.swing.JTable tblOrdenes;
    private javax.swing.JTextField txtFallaReportada;
    private javax.swing.JTextField txtNombreCliente;
    // End of variables declaration//GEN-END:variables
}
