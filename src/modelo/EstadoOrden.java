/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package modelo;

/**
 *
 * @author gerso
 */
public enum EstadoOrden {
    RECIBIDO,
    EN_DIAGNOSTICO,
    LISTO_ENTREGA;

    public EstadoOrden siguiente() {
        return switch (this) {
            case RECIBIDO -> EN_DIAGNOSTICO;
            case EN_DIAGNOSTICO -> LISTO_ENTREGA;
            case LISTO_ENTREGA -> LISTO_ENTREGA;
        };
    }
}
