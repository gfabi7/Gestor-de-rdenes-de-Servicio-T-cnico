/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author gerso
 */
public class Smartphone extends EquipoReparacion {

    private String sistemaOperativo;
    private boolean cambioPantalla;

    public Smartphone(String nombreCliente, String fallaReportada, NivelUrgencia urgencia,
                      int horasManoObra, boolean respaldoDatos, boolean limpiezaInterna,
                      String sistemaOperativo, boolean cambioPantalla) {
        // Envía los datos generales al constructor de EquipoReparacion
        super(nombreCliente, fallaReportada, urgencia, horasManoObra, respaldoDatos, limpiezaInterna);
        setSistemaOperativo(sistemaOperativo);
        setCambioPantalla(cambioPantalla);
    }

    @Override
    public double calcularPresupuesto() {
        double base = getHorasManoObra() * 250.00;
        if (cambioPantalla) {
            base += 1800.00;
        }
        return aplicarExtrasYUrgencia(base);
    }

    @Override
    public String getEspecificacionTecnica() {
        String detalle = "SO: " + sistemaOperativo;
        if (cambioPantalla) {
            detalle += " | Cambio pantalla";
        }
        return detalle;
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    public void setSistemaOperativo(String sistemaOperativo) {
        if (sistemaOperativo == null || (!sistemaOperativo.equals("Android") && !sistemaOperativo.equals("iOS"))) {
            throw new IllegalArgumentException("El sistema operativo debe ser Android o iOS.");
        }
        this.sistemaOperativo = sistemaOperativo;
    }

    public boolean getCambioPantalla() {
        return cambioPantalla;
    }

    public void setCambioPantalla(boolean cambioPantalla) {
        this.cambioPantalla = cambioPantalla;
    }
}
