package com.graphics; // Agrupa las cuatro lecciones dentro del mismo paquete.

import static org.lwjgl.glfw.GLFW.*; // Permite consultar teclas y cambiar el título de la ventana.

/**
 * CLASE 2: CREACIÓN Y MOVIMIENTO DEL AUTO.
 * Hereda la ciudad de clase1 y agrega únicamente lo necesario para conducir.
 * Orden de lectura: variables, teclado, movimiento, colisiones, cámara y dibujo.
 */
public class clase2 extends clase1 {

    // ==================== 1. VARIABLES DEL AUTO  ====================
    protected float autoX = -50; // Posición horizontal inicial: calle periférica oeste del mapa 11x11.
    protected float autoZ = 50; // Posición inicial sobre el eje que recorre la calle sur.
    protected float angulo = 0; // Orientación en radianes; cero apunta hacia -Z.
    protected float velocidad = 0; // Unidades por segundo; un valor negativo significa reversa.
    protected boolean camaraAerea = false; // false: seguir el auto; true: observar toda la ciudad.
    protected static final float RADIO_AUTO = 1.65f; // Radio que contiene al vehículo para las colisiones.

    // Variables de mi chata
    protected float chataX = -50; 
    protected float chataZ = 53.6f; 
    protected float chataAngulo = 0; 
    protected static final float DISTANCIA_ENGANCHE = 2.2f; 
    protected static final float OFFSET_ENGANCHE_AUTO = 1.4f; 
    protected static final float RADIO_CHATA = 1.25f; 
    protected static final float ANGULO_TIJERA_MAX = (float) Math.toRadians(75); 

    // ==================== 2. TECLADO Y REINICIO ====================

    /** Atiende acciones que deben ocurrir una sola vez por pulsación. */
    @Override // Sustituye el método de clase1 y conserva sus acciones mediante super.
    protected void tecla(int key) {
        super.tecla(key); // Ejecuta el control ESC definido en clase1.

        if (key == GLFW_KEY_C) { // Comprueba si se presionó la tecla de cámara.
            camaraAerea = !camaraAerea; // Invierte el modo de cámara actual.
        }

        if (key == GLFW_KEY_R) { // Comprueba si el usuario quiere comenzar de nuevo.
            reiniciar(); // Restaura las variables de conducción.
        }
    }

    /** Coloca nuevamente el auto en su punto de partida. */
    protected void reiniciar() {
        autoX = -50; // Recupera la coordenada X de inicio.
        autoZ = 50; // Recupera la coordenada Z de inicio.
        angulo = 0; // Orienta el frente hacia -Z.


        velocidad = 0; 
        chataAngulo = 0; 
        chataX = autoX - (float) Math.sin(angulo) * (OFFSET_ENGANCHE_AUTO + DISTANCIA_ENGANCHE);
        chataZ = autoZ + (float) Math.cos(angulo) * (OFFSET_ENGANCHE_AUTO + DISTANCIA_ENGANCHE);
    }

    // ==================== 3. MOVIMIENTO POR CUADRO ====================

    /** Actualiza la conducción; deltaTime contiene los segundos transcurridos entre cuadros. */
    @Override // Cambia la cámara orbital de clase1 por el control del vehículo.
    protected void actualizar(float deltaTime) {
        float acelerador = 0; // Sin teclas pulsadas no se aplica aceleración del motor.

        if (pulsada(GLFW_KEY_W) || pulsada(GLFW_KEY_UP)) { // Acepta W o flecha arriba para avanzar.
            acelerador += 1; // Solicita aceleración hacia delante.
        }

        if (pulsada(GLFW_KEY_S) || pulsada(GLFW_KEY_DOWN)) { // Acepta S o flecha abajo para retroceder.
            acelerador -= 1; // Primero reduce la velocidad positiva y después entra en reversa.
        }

        velocidad += acelerador * 9 * deltaTime; // Integra la aceleración de 9 unidades por segundo cuadrado.
        float resistencia = 0.7f; // Define la pérdida de velocidad normal al rodar.

        if (pulsada(GLFW_KEY_SPACE)) { // Detecta si el usuario mantiene presionado el freno.
            resistencia = 7; // Aumenta la pérdida de velocidad para detenerse rápidamente.
        }

        float factorFrenado = (float) Math.exp(-resistencia * deltaTime); // Calcula la fracción de velocidad conservada.
        velocidad *= factorFrenado; // Aplica resistencia de forma proporcional al tiempo transcurrido.
        velocidad = Math.max(-6, Math.min(16, velocidad)); // Limita la reversa a -6 y el avance a 16.
        float direccion = 0; // Sin dirección presionada el volante permanece recto.

        if (pulsada(GLFW_KEY_A) || pulsada(GLFW_KEY_LEFT)) { // Comprueba el giro hacia la izquierda.
            direccion += 1; // Selecciona el sentido positivo de rotación.
        }

        if (pulsada(GLFW_KEY_D) || pulsada(GLFW_KEY_RIGHT)) { // Comprueba el giro hacia la derecha.
            direccion -= 1; // Selecciona el sentido negativo de rotación.
        }

        angulo += direccion * velocidad * 0.11f * deltaTime; // Gira según la velocidad; en reversa invierte el giro.
        float frenteX = -(float) Math.sin(angulo); // Obtiene la componente X del frente del vehículo.
        float frenteZ = -(float) Math.cos(angulo); // Obtiene la componente Z; con ángulo cero vale -1.
        float siguienteX = autoX + frenteX * velocidad * deltaTime; // Propone la nueva posición X del auto.
        float siguienteZ = autoZ + frenteZ * velocidad * deltaTime; // Propone la nueva posición Z del auto.

        // Similuar mi chata
        float hitchX = siguienteX + (float) Math.sin(angulo) * OFFSET_ENGANCHE_AUTO;
        float hitchZ = siguienteZ + (float) Math.cos(angulo) * OFFSET_ENGANCHE_AUTO;
        float dhX = hitchX - chataX;
        float dhZ = hitchZ - chataZ;
        float distanciaHitch = (float) Math.sqrt(dhX * dhX + dhZ * dhZ);

        //mi chata remolcandose :D
        float siguienteChataAngulo = chataAngulo;
        if (distanciaHitch > 0.001f) {
            siguienteChataAngulo = (float) Math.atan2(-dhX, -dhZ);
        }

        // Mantener la distancia
        float dirHitchX = distanciaHitch > 0.001f ? (dhX / distanciaHitch) : -(float) Math.sin(siguienteChataAngulo);
        float dirHitchZ = distanciaHitch > 0.001f ? (dhZ / distanciaHitch) : -(float) Math.cos(siguienteChataAngulo);
        float siguienteChataX = hitchX - dirHitchX * DISTANCIA_ENGANCHE;
        float siguienteChataZ = hitchZ - dirHitchZ * DISTANCIA_ENGANCHE;
        float difAngulo = (float) Math.atan2(Math.sin(angulo - siguienteChataAngulo), Math.cos(angulo - siguienteChataAngulo));
        boolean chocaConVehiculo = Math.abs(difAngulo) > ANGULO_TIJERA_MAX;
        float dAutoChataX = siguienteX - siguienteChataX;
        float dAutoChataZ = siguienteZ - siguienteChataZ;
        float distCentroCuad = dAutoChataX * dAutoChataX + dAutoChataZ * dAutoChataZ;
        float distanciaMinimaSeparacion = 1.9f;
        if (distCentroCuad < distanciaMinimaSeparacion * distanciaMinimaSeparacion) {
            chocaConVehiculo = true;
        }

        // para circular biem
        if (chocaConVehiculo) {
            velocidad = 0;
        } else if (puedeCircular(siguienteX, siguienteZ) && puedeCircularChata(siguienteChataX, siguienteChataZ)) {
            autoX = siguienteX;
            autoZ = siguienteZ;
            chataX = siguienteChataX;
            chataZ = siguienteChataZ;
            chataAngulo = siguienteChataAngulo;
        } else {
            
            velocidad = 0;
        }

        actualizarTitulo(); 
    }

    /** Compone el texto de la ventana sin mezclarlo con las fórmulas de conducción. */
    private void actualizarTitulo() {
        int kilometrosPorHora = Math.round(Math.abs(velocidad) * 3.6f); // Convierte m/s a km/h y redondea.
        String titulo = getClass().getSimpleName(); // Obtiene el nombre de la etapa que se está ejecutando.
        titulo += " | Conduce con chata/remolque | WASD/flechas | Espacio: freno"; // Añade los controles del vehículo.
        titulo += " | C: camara | R: reiniciar | "; // Añade los controles de cámara y reinicio.
        titulo += kilometrosPorHora + " km/h"; // Añade la magnitud de la velocidad.
        titulo += estadoExtra(); // Permite a clase3 y clase4 añadir luces y entregas.
        glfwSetWindowTitle(ventana, titulo); // Publica el texto en la barra superior de la ventana.
    }

    /** Deja un espacio para los indicadores de las próximas lecciones. */
    protected String estadoExtra() {
        return ""; // En clase2 todavía no hay información adicional.
    }

    // ==================== 4. COLISIONES CON LA CIUDAD ====================

    /** Comprueba si el círculo del auto cabe en una posición sin tocar manzanas ni bordes. */
    protected boolean puedeCircular(float x, float z) {
        return puedeCircularRadio(x, z, RADIO_AUTO);
    }

    /** Comprueba si la chata / remolque cabe en una posición sin chocar con manzanas ni bordes. */
    protected boolean puedeCircularChata(float x, float z) {
        return puedeCircularRadio(x, z, RADIO_CHATA);
    }

    /** Comprueba de forma general si una posición con determinado radio no colisiona con el entorno. */
    protected boolean puedeCircularRadio(float x, float z, float radio) {
        float limitePermitido = LIMITE - radio; // Reserva espacio para que el cuerpo completo quede dentro.

        if (Math.abs(x) > limitePermitido || Math.abs(z) > limitePermitido) { // Detecta salida por cualquier borde.
            return false; // Rechaza la posición exterior.
        }

        for (int fila = 0; fila < MAPA.length; fila++) { // Recorre las filas del mapa.
            for (int columna = 0; columna < MAPA[fila].length; columna++) { // Recorre las celdas de cada fila.
                if (MAPA[fila][columna] == 0) { // Una celda con cero representa calle.
                    continue; // Omite la calle porque no es un obstáculo.
                }

                float centroX = centro(columna); // Convierte la columna al centro X de la manzana.
                float centroZ = centro(fila); // Convierte la fila al centro Z de la manzana.
                float cercaX = Math.max(centroX - 5, Math.min(x, centroX + 5)); // Busca el X más cercano dentro de la acera.
                float cercaZ = Math.max(centroZ - 5, Math.min(z, centroZ + 5)); // Busca el Z más cercano dentro de la acera.
                float distanciaX = x - cercaX; // Calcula la separación horizontal al obstáculo.
                float distanciaZ = z - cercaZ; // Calcula la separación en profundidad al obstáculo.
                float distanciaCuadrada = distanciaX * distanciaX + distanciaZ * distanciaZ; // Aplica Pitágoras sin raíz.

                if (distanciaCuadrada < radio * radio) { // Comprueba si el círculo invade la manzana.
                    return false; // Rechaza el movimiento que produciría una colisión.
                }
            }
        }

        return true; // Acepta la posición porque no se encontró ningún obstáculo.
    }

    // ==================== 5. CÁMARA ====================

    /** Elige entre una vista general y una cámara situada detrás del auto y la chata. */
    @Override // Personaliza la cámara creada en clase1.
    protected void configurarCamara() {
        if (camaraAerea) { // Comprueba si está activa la vista general.
            super.configurarCamara(); // Reutiliza la cámara oblicua de la primera lección.
            return; // Evita reemplazarla con la cámara de seguimiento.
        }

        float camaraX = autoX + (float) Math.sin(angulo) * 14; // Coloca la cámara 14 unidades detrás en X para ver auto y chata.
        float camaraZ = autoZ + (float) Math.cos(angulo) * 14; // Coloca la cámara 14 unidades detrás en Z.
        vector("uOjo", camaraX, 9.5f, camaraZ); // Envía la posición de la cámara, con buena perspectiva.
        vector("uObjetivo", autoX, 0.8f, autoZ); // Orienta la cámara hacia la carrocería.
        decimal("uAspecto", (float) ancho / alto); // Mantiene las proporciones al redimensionar la ventana.
    }

    // ==================== 6. DIBUJO DEL AUTO ====================

    /** Dibuja primero la ciudad existente, luego el vehículo y su chata. */
    @Override // Amplía el dibujo de clase1 sin copiar su código.
    protected void escena() {
        super.escena(); // Dibuja asfalto, calles, edificios y parques.
        dibujarAuto(); // Añade el modelo del vehículo sobre la ciudad.
        dibujarChata();
    }

    /** Construye el auto con cajas; argumentos: posición XYZ, tamaño XYZ y color RGB. */
    protected void dibujarAuto() {
        pieza(0, 0.65f, 0, 1.65f, 0.55f, 2.6f, 0.95f, 0.24f, 0.12f); // Dibuja la carrocería roja.
        pieza(0, 1.12f, 0.12f, 1.3f, 0.55f, 1.25f, 0.22f, 0.65f, 0.78f); // Dibuja la cabina azulada.
        float[] ladosRuedas = {-0.88f, 0.88f}; // Ubica ruedas a izquierda y derecha del auto.
        float[] ejesRuedas = {-0.82f, 0.82f}; // Ubica las ruedas delanteras y traseras.

        for (float x : ladosRuedas) { // Selecciona uno de los dos lados del vehículo.
            for (float z : ejesRuedas) { // Selecciona el eje delantero o trasero.
                pieza(x, 0.38f, z, 0.24f, 0.58f, 0.6f, 0.055f, 0.065f, 0.08f); // Dibuja una rueda oscura.
            }
        }

        float[] ladosFaros = {-0.55f, 0.55f}; // Define la separación lateral de las luces.
        for (float x : ladosFaros) { // Repite el dibujo para ambos lados.
            pieza(x, 0.68f, -1.32f, 0.38f, 0.2f, 0.07f, 1, 0.95f, 0.65f); // Dibuja un faro delantero claro.
            pieza(x, 0.68f, 1.32f, 0.35f, 0.17f, 0.07f, 0.85f, 0.05f, 0.05f); // Dibuja una luz trasera roja.
        }

        // Bola de enganche
        pieza(0, 0.42f, 1.38f, 0.16f, 0.16f, 0.22f, 0.3f, 0.3f, 0.35f);
    }

    //chata
    protected void dibujarChata() {
        // Barra de enganche
        float hitchX = autoX + (float) Math.sin(angulo) * OFFSET_ENGANCHE_AUTO;
        float hitchZ = autoZ + (float) Math.cos(angulo) * OFFSET_ENGANCHE_AUTO;
        float midX = (hitchX + chataX) * 0.5f;
        float midZ = (hitchZ + chataZ) * 0.5f;
        float dx = hitchX - chataX;
        float dz = hitchZ - chataZ;
        float largoBarra = (float) Math.sqrt(dx * dx + dz * dz);
        float anguloBarra = (float) Math.atan2(-dx, -dz);
        cajaGirada(midX, 0.42f, midZ, 0.14f, 0.12f, largoBarra, 0.35f, 0.35f, 0.38f, anguloBarra);

        // Plataforma principal de la chata
        piezaChata(0, 0.50f, 0, 1.6f, 0.22f, 2.2f, 0.25f, 0.45f, 0.65f);

        // Barandas
        piezaChata(-0.76f, 0.72f, 0, 0.08f, 0.28f, 2.2f, 0.80f, 0.82f, 0.85f);
        piezaChata(0.76f, 0.72f, 0, 0.08f, 0.28f, 2.2f, 0.80f, 0.82f, 0.85f);
        piezaChata(0, 0.72f, 1.06f, 1.6f, 0.28f, 0.08f, 0.80f, 0.82f, 0.85f); 
        piezaChata(0, 0.72f, -1.06f, 1.6f, 0.28f, 0.08f, 0.80f, 0.82f, 0.85f); 

        // Ruedas de mi chata
        float[] ladosRuedas = {-0.88f, 0.88f};
        for (float rx : ladosRuedas) {
            piezaChata(rx, 0.38f, 0, 0.22f, 0.58f, 0.58f, 0.055f, 0.065f, 0.08f);
        }
    }
//piesa del espacio de chata xdd
    protected void piezaChata(float x, float y, float z, float sx, float sy, float sz, float r, float g, float b) {
        float coseno = (float) Math.cos(chataAngulo);
        float seno = (float) Math.sin(chataAngulo);
        float mundoX = chataX + coseno * x + seno * z;
        float mundoZ = chataZ - seno * x + coseno * z;
        cajaGirada(mundoX, y, mundoZ, sx, sy, sz, r, g, b, chataAngulo);
    }

    /** Transforma una pieza del espacio local del auto al espacio de la ciudad. */
    protected void pieza(float x, float y, float z, float sx, float sy, float sz, float r, float g, float b) {
        float coseno = (float) Math.cos(angulo); // Calcula el coseno de la orientación del auto.
        float seno = (float) Math.sin(angulo); // Calcula el seno de la misma orientación.
        float mundoX = autoX + coseno * x + seno * z; // Gira la posición local y suma la posición X del auto.
        float mundoZ = autoZ - seno * x + coseno * z; // Gira la posición local y suma la posición Z del auto.
        cajaGirada(mundoX, y, mundoZ, sx, sy, sz, r, g, b, angulo); // Dibuja la pieza con la orientación del vehículo.
    }

    /** Punto de entrada para ejecutar únicamente la segunda etapa. */
    public static void main(String[] args) {
        clase2 aplicacion = new clase2(); // Crea la aplicación con ciudad y vehículo.
        aplicacion.run(); // Inicia la ventana y el ciclo de dibujo heredados.
    }
}
