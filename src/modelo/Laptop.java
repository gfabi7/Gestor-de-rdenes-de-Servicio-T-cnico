/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author gerso
 */

public class Laptop extends EquipoReparacion {

    private boolean esGamer;
    private boolean requiereRepuestoImportado;

    public Laptop(String nombreCliente, String fallaReportada, NivelUrgencia urgencia,
                  int horasManoObra, boolean respaldoDatos, boolean limpiezaInterna,
                  boolean esGamer, boolean requiereRepuestoImportado) {
        super(nombreCliente, fallaReportada, urgencia, horasManoObra, respaldoDatos, limpiezaInterna);
        setEsGamer(esGamer);
        setRequiereRepuestoImportado(requiereRepuestoImportado);
    }

    @Override
    public double calcularPresupuesto() {
        double tarifaHora = 350.00;
        if (esGamer) {
            tarifaHora = 500.00;
        }
        
        double base = getHorasManoObra() * tarifaHora;
        if (requiereRepuestoImportado) {
            base += 1200.00;
        }
        return aplicarExtrasYUrgencia(base);
    }

    @Override
    public String getEspecificacionTecnica() {
        String detalle = "Estándar";
        if (esGamer) {
            detalle = "Gamer";
        }
        if (requiereRepuestoImportado) {
            detalle += " | Repuesto importado";
        }
        return detalle;
    }

    public boolean getEsGamer() {
        return esGamer;
    }

    public void setEsGamer(boolean esGamer) {
        this.esGamer = esGamer;
    }

    public boolean getRequiereRepuestoImportado() {
        return requiereRepuestoImportado;
    }

    public void setRequiereRepuestoImportado(boolean requiereRepuestoImportado) {
        this.requiereRepuestoImportado = requiereRepuestoImportado;
    }
}

