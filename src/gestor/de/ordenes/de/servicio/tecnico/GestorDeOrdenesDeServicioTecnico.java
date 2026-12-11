/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package gestor.de.ordenes.de.servicio.tecnico;

import javax.swing.JFrame;
import vista.FrmTechRepair;

/**
 *
 * @author gerso
 */
public class GestorDeOrdenesDeServicioTecnico {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
       java.awt.EventQueue.invokeLater(() -> {
            JFrame frame = new JFrame("Gestor de Órdenes de Servicio Técnico");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new FrmTechRepair());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });

    }
    
}
