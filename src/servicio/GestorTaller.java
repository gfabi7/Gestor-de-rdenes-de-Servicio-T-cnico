/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;
import java.util.ArrayList;
import modelo.EquipoReparacion;
import modelo.EstadoOrden;
/**
 *
 * @author gerso
 */
public class GestorTaller {

    private final ArrayList<EquipoReparacion> listaOrdenes;

    public GestorTaller() {
        this.listaOrdenes = new ArrayList<>();
    }

    public void registrarOrden(EquipoReparacion equipo) {
        if (equipo == null) {
            throw new IllegalArgumentException("La orden no puede ser nula.");
        }
        listaOrdenes.add(equipo);
    }

    public ArrayList<EquipoReparacion> filtrarPorEstado(String estadoFiltro) {
        if (estadoFiltro == null || estadoFiltro.equals("TODOS")) {
            return new ArrayList<>(listaOrdenes);
        }

        ArrayList<EquipoReparacion> filtradas = new ArrayList<>();
        EstadoOrden estadoBuscado = EstadoOrden.valueOf(estadoFiltro);

        for (EquipoReparacion orden : listaOrdenes) {
            if (orden.getEstado() == estadoBuscado) {
                filtradas.add(orden);
            }
        }
        return filtradas;
    }

    public void avanzarEstado(String codigoOrden) {
        for (EquipoReparacion orden : listaOrdenes) {
            if (orden.getCodigoOrden().equals(codigoOrden)) {
                if (orden.getEstado() == EstadoOrden.RECIBIDO) {
                    orden.setEstado(EstadoOrden.EN_DIAGNOSTICO);
                } else if (orden.getEstado() == EstadoOrden.EN_DIAGNOSTICO) {
                    orden.setEstado(EstadoOrden.LISTO_ENTREGA);
                } else {
                    throw new IllegalArgumentException("La orden ya se encuentra en LISTO_ENTREGA.");
                }
                return;
            }
        }
        throw new IllegalArgumentException("No se encontró la orden: " + codigoOrden);
    }

    public double calcularRecaudacionTotal() {
        double total = 0.0;
        for (EquipoReparacion orden : listaOrdenes) {
            total += orden.calcularPresupuesto();
        }
        return total;
    }
}
