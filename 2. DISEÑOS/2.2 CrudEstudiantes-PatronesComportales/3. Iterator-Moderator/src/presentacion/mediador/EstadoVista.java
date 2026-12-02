package presentacion.mediador;

import java.awt.Color;
import modelo.Rol;

/**
 * PATRON MEDIATOR (MODERATOR) - Contrato de la vista de estado.
 *
 * El mediador no depende de la ventana completa: solo de esta interfaz para
 * informar mensajes, pedir confirmaciones y actualizar el rol de sesion.
 */
public interface EstadoVista {

    void mostrarEstado(String mensaje, Color color);

    boolean confirmar(String mensaje, String titulo);

    void actualizarSesion(Rol rol);
}
