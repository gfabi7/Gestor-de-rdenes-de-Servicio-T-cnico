/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package modelo;

/**
 *
 * @author gerso
 */
public enum NivelUrgencia {
    NORMAL("Normal"),
    PRIORITARIO("Prioritario"),
    GARANTIA("Garantía");

    private final String etiqueta;

    NivelUrgencia(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
