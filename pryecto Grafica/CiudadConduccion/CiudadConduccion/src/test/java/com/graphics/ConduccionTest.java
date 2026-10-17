package com.graphics; // Permite probar los métodos protegidos del juego desde el mismo paquete.

import junit.framework.TestCase; // Proporciona las comprobaciones de JUnit usadas por Maven.

/** Comprueba las reglas de conducción sin abrir una ventana OpenGL. */
public class ConduccionTest extends TestCase {

    /** Comprueba que las calles del recorrido conectan el inicio y las entregas en la ciudad ampliada 11x11. */
    public void testCallesYDestinosTransitables() {
        clase2 juego = new clase2(); // Crea el estado del juego sin ejecutar run().
        for (float z = -50; z <= 50; z += 0.5f) { // Recorre posiciones a lo largo de la calle periférica oeste.
            assertTrue(juego.puedeCircular(-50, z)); // Exige que cada punto del tramo sea transitable.
        }
        for (float x = -50; x <= 50; x += 0.5f) { // Recorre la avenida del borde norte.
            assertTrue(juego.puedeCircular(x, -50)); // Comprueba la conexión entre las dos primeras entregas.
        }
        assertTrue(juego.puedeCircular(0, 0)); // Cruce amplio central de la ciudad es transitable.
    }

    /** Comprueba edificios, parques, aceras y bordes del mapa 11x11. */
    public void testObstaculosYLimites() {
        clase2 juego = new clase2(); // Crea un vehículo con su radio de colisión inicial.
        assertFalse(juego.puedeCircular(-40, -40)); // Rechaza el centro de una manzana ocupada.
        assertFalse(juego.puedeCircular(-40, 20)); // Rechaza una manzana con parque.
        assertFalse(juego.puedeCircular(54.5f, 0)); // Rechaza una posición demasiado cercana al borde derecho (límite 55).
        assertFalse(juego.puedeCircular(0, -56)); // Rechaza una posición exterior al borde norte.
        assertTrue(juego.puedeCircular(-50, 0)); // Acepta una posición despejada sobre la calle.
    }

    /** Comprueba que el reinicio restaura la posición y detiene el vehículo. */
    public void testReinicio() {
        clase4 juego = new clase4(); // Crea la versión final sin inicializar OpenGL.
        juego.autoX = 12; // Simula que el auto se desplazó horizontalmente.
        juego.autoZ = 4; // Simula un desplazamiento en profundidad.
        juego.velocidad = 10; // Simula que el auto está avanzando.
        juego.angulo = 2; // Simula que el vehículo cambió de orientación.
        juego.reiniciar(); // Ejecuta el mismo reinicio que se activa con R.
        assertEquals(-50f, juego.autoX, 0f); // Exige recuperar la coordenada X inicial (-50).
        assertEquals(50f, juego.autoZ, 0f); // Exige recuperar la coordenada Z inicial (50).
        assertEquals(0f, juego.velocidad, 0f); // Exige que el vehículo quede detenido.
        assertEquals(0f, juego.angulo, 0f); // Exige recuperar la dirección frontal inicial.
    }

    /** Comprueba que el auto del jugador no puede invadir la posición de otro vehículo autónomo. */
    public void testColisionConTrafico() {
        clase4 juego = new clase4();
        // El auto 1 del tráfico ahora inicia en (50, -50), el punto del jugador (-50, 50) está despejado
        assertTrue(juego.puedeCircular(-50, 50));
        // Intentar ocupar exactamente la posición del auto 1 en (50, -50) debe ser rechazado por colisión
        assertFalse(juego.puedeCircular(50, -50));
        // A una distancia prudencial sobre la calle despejada debe poder circular
        assertTrue(juego.puedeCircular(50, -40));
    }
}
