package com.graphics; // Reúne la versión final con las otras tres lecciones.

import static org.lwjgl.glfw.GLFW.*; // Permite consultar la tecla que controla el minimapa.
import static org.lwjgl.opengl.GL33.*; // Permite cambiar viewport, recorte y buffers de dibujo.

/**
 * CLASE 4: CIUDAD TERMINADA, ENTREGAS Y MINIMAPA.
 * Orden de lectura: estado, controles, entregas, decoración y segundo pase de dibujo.
 * Hereda clase3, que hereda clase2, que a su vez hereda clase1.
 * Los semáforos son decorativos; el ejemplo no incluye tráfico autónomo.
 */
public class clase4 extends clase3 {

    // ==================== 1. ESTADO DEL JUEGO Y MEJORAS OPCIONALES ====================
    private boolean mostrarMapa = true; // Muestra el minimapa desde el inicio.
    private int entregas = 0; // Cuenta las entregas completadas; también identifica el siguiente destino.
    private float tiempo = 0; // Acumula los segundos de la partida hasta completar el recorrido.
    private static final float[][] DESTINOS = { // Cada fila contiene X y Z de una parada sobre la calle.
        {50, -50}, // Primera entrega: esquina noreste del mapa 11x11.
        {-50, -50}, // Segunda entrega: esquina noroeste del mapa 11x11.
        {-50, 50} // Tercera entrega: regreso al punto inicial suroeste.
    };

    // Representación de vehículos del tráfico autónomo
    private static class AutoTrafico {
        float x, z; // Posición actual en el plano de la ciudad.
        float angulo; // Orientación en radianes.
        float velocidad; // Velocidad de circulación en unidades/segundo.
        float r, g, b; // Color distintivo de la carrocería.
        float[][] ruta; // Puntos de control (waypoints) que sigue estrictamente sobre las calles.
        int indiceRuta = 0; // Siguiente punto de la ruta hacia el que se dirige.

        AutoTrafico(float[][] ruta, float velocidad, float r, float g, float b) {
            this.ruta = ruta;
            this.x = ruta[0][0];
            this.z = ruta[0][1];
            this.velocidad = velocidad;
            this.r = r;
            this.g = g;
            this.b = b;
            this.indiceRuta = 1;
            actualizarOrientacion();
        }

        void actualizarOrientacion() {
            float objetivoX = ruta[indiceRuta][0];
            float objetivoZ = ruta[indiceRuta][1];
            float dx = objetivoX - x;
            float dz = objetivoZ - z;
            // Angulo hacia la dirección de avance (frenteZ = -cos(angulo), frenteX = -sin(angulo))
            angulo = (float) Math.atan2(-dx, -dz);
        }

        void avanzarConColisiones(float deltaTime, AutoTrafico[] otrosAutos, int miIndice, float jugadorX, float jugadorZ) {
            float objetivoX = ruta[indiceRuta][0];
            float objetivoZ = ruta[indiceRuta][1];
            float dx = objetivoX - x;
            float dz = objetivoZ - z;
            float distancia = (float) Math.sqrt(dx * dx + dz * dz);
            float avance = velocidad * deltaTime;

            float proximoX = x;
            float proximoZ = z;

            if (distancia <= avance || distancia < 0.5f) { // Llegó al waypoint
                proximoX = objetivoX;
                proximoZ = objetivoZ;
            } else {
                proximoX += (dx / distancia) * avance;
                proximoZ += (dz / distancia) * avance;
            }

            // Detección de colisión frontal con el jugador (distancia de frenado)
            float distJugadorX = proximoX - jugadorX;
            float distJugadorZ = proximoZ - jugadorZ;
            float distJugadorSq = distJugadorX * distJugadorX + distJugadorZ * distJugadorZ;
            float distSegura = 3.3f; // 2 * RADIO_AUTO aproximado

            if (distJugadorSq < distSegura * distSegura) {
                return; // Frena para no atravesar el auto del jugador
            }

            // Detección de colisión frontal con los otros vehículos del tráfico
            for (int j = 0; j < otrosAutos.length; j++) {
                if (j == miIndice) continue;
                AutoTrafico otro = otrosAutos[j];
                float dOtroX = proximoX - otro.x;
                float dOtroZ = proximoZ - otro.z;
                if (dOtroX * dOtroX + dOtroZ * dOtroZ < distSegura * distSegura) {
                    return; // Frena para no chocar al auto de enfrente en la calle
                }
            }

            // Si el camino está despejado, aplica la posición
            if (distancia <= avance || distancia < 0.5f) {
                x = objetivoX;
                z = objetivoZ;
                indiceRuta = (indiceRuta + 1) % ruta.length;
                actualizarOrientacion();
            } else {
                x = proximoX;
                z = proximoZ;
            }
        }
    }

    // Al menos 3 vehículos autónomos que circulan continuamente por las calles sin salir del mapa ni colisionar
    private AutoTrafico[] trafico = {
        // Vehículo 1: Patrulla azul recorriendo el anillo perimetral exterior comenzando en el noreste (50, -50)
        new AutoTrafico(new float[][] {
            {50, -50}, {50, 50}, {-50, 50}, {-50, -50}
        }, 12.0f, 0.15f, 0.45f, 0.95f),

        // Vehículo 2: Taxi amarillo recorriendo un circuito interior norte-centro
        new AutoTrafico(new float[][] {
            {-30, 10}, {-30, -30}, {30, -30}, {30, 10}
        }, 9.5f, 0.95f, 0.85f, 0.12f),

        // Vehículo 3: Sedán verde recorriendo el circuito interior sur-centro
        new AutoTrafico(new float[][] {
            {10, 50}, {10, -10}, {-10, -10}, {-10, 50}
        }, 10.5f, 0.18f, 0.75f, 0.32f)
    };

    // ==================== 2. CONTROLES Y REINICIO ====================

    /** Añade el interruptor del minimapa a los controles anteriores. */
    @Override // Amplía las teclas definidas por clase3.
    protected void tecla(int key) {
        super.tecla(key); // Conserva salida, cámara, reinicio y luces.
        if (key == GLFW_KEY_M) { // Comprueba si se pulsó la tecla del mapa.
            mostrarMapa = !mostrarMapa; // Alterna entre mostrar y ocultar la vista superior.
        }
    }

    /** Reinicia el vehículo y el progreso de las entregas. */
    @Override // Amplía el reinicio definido en clase2.
    protected void reiniciar() {
        super.reiniciar(); // Restaura posición, velocidad y orientación del vehículo.
        entregas = 0; // Vuelve a seleccionar la primera parada.
        tiempo = 0; // Reinicia el cronómetro de la partida.
        // Restablece los vehículos de tráfico a sus puntos de inicio
        for (AutoTrafico auto : trafico) {
            auto.x = auto.ruta[0][0];
            auto.z = auto.ruta[0][1];
            auto.indiceRuta = 1;
            auto.actualizarOrientacion();
        }
    }

    // ==================== 3. REGLAS DE LAS ENTREGAS, TRÁFICO Y COLISIONES ====================

    /** Comprueba si el vehículo del jugador cabe sin tocar manzanas, bordes ni otros autos. */
    @Override
    protected boolean puedeCircular(float x, float z) {
        if (!super.puedeCircular(x, z)) { // Verifica colisión con aceras, edificios y bordes del mapa.
            return false;
        }
        if (trafico != null) { // Comprueba colisión circular con cada vehículo autónomo
            float distanciaMinima = RADIO_AUTO * 2.0f; // Distancia segura entre centros de dos autos
            for (AutoTrafico otro : trafico) {
                float dx = x - otro.x;
                float dz = z - otro.z;
                if (dx * dx + dz * dz < distanciaMinima * distanciaMinima) {
                    return false; // Colisión detectada con vehículo del tráfico.
                }
            }
        }
        return true;
    }

    /** Actualiza el vehículo, el tráfico autónomo con colisiones entre ellos y entregas. */
    @Override // Añade el objetivo del juego y tráfico al movimiento heredado.
    protected void actualizar(float deltaTime) {
        super.actualizar(deltaTime); // Procesa aceleración, giro, colisiones y título de la ventana.

        // Actualizar cada vehículo de tráfico autónomo verificando colisión con los demás autos
        for (int i = 0; i < trafico.length; i++) {
            AutoTrafico auto = trafico[i];
            auto.avanzarConColisiones(deltaTime, trafico, i, autoX, autoZ);
        }

        if (entregas >= DESTINOS.length) { // Comprueba si ya se completaron todas las paradas.
            return; // Conserva el tiempo final y evita leer fuera del arreglo.
        }
        tiempo += deltaTime; // Suma los segundos de este cuadro al cronómetro.
        float distanciaX = autoX - DESTINOS[entregas][0]; // Calcula la separación horizontal al destino activo.
        float distanciaZ = autoZ - DESTINOS[entregas][1]; // Calcula la separación en profundidad al destino.
        float distanciaCuadrada = distanciaX * distanciaX + distanciaZ * distanciaZ; // Mide cercanía sin calcular raíz cuadrada.
        boolean estaCerca = distanciaCuadrada < 3 * 3; // Acepta un radio de llegada de tres unidades.
        boolean estaFrenando = Math.abs(velocidad) < 1; // Exige circular a menos de una unidad por segundo.
        if (estaCerca && estaFrenando) { // Solo completa la entrega si ambas condiciones se cumplen.
            entregas++; // Selecciona la siguiente parada o completa el juego.
        }
    }

    /** Compone el panel informativo con velocidad, luces, entregas y controles. */
    @Override // Amplía los indicadores de día/noche y faros de clase3.
    protected String estadoExtra() {
        String mensaje = super.estadoExtra(); // Recupera los indicadores de iluminación.
        mensaje += " | M: mapa | Trafico: 3 NPCs | "; // Informa del minimapa y los 3 vehículos autónomos.
        if (entregas == DESTINOS.length) { // Selecciona el texto de victoria al completar las tres paradas.
            mensaje += "GANASTE en " + (int) tiempo + " s! R: jugar otra vez"; // Muestra tiempo final y opción de reinicio.
        } else { // Durante el recorrido muestra progreso e instrucciones.
            mensaje += "Entregas " + entregas + "/3"; // Indica cuántas paradas se completaron.
            mensaje += " | Frena en la marca dorada | " + (int) tiempo + " s"; // Explica la condición de entrega y el tiempo.
        }
        return mensaje; // Entrega el texto a actualizarTitulo() de clase2.
    }

    // ==================== 4. ESCENA FINAL, TRÁFICO Y DESTINO ====================

    /** Añade decoración, tráfico autónomo y señal del destino a la escena iluminada. */
    @Override // Amplía el dibujo acumulado de las tres etapas anteriores.
    protected void escena() {
        super.escena(); // Dibuja la ciudad, el auto y las farolas.
        dibujarTrafico(); // Dibuja los vehículos que circulan de manera autónoma.
        if (!vistaMapa) { // Los detalles pequeños solo son necesarios en la vista principal.
            decorarCiudad(); // Añade árboles, bancos, ventanas, señalización y mobiliario urbano.
            dibujarSenalesUrbanas(); // Nombres de sectores y carteles viales.
        }
        if (entregas < DESTINOS.length) { // Dibuja un objetivo únicamente mientras queden entregas.
            dibujarDestino(); // Coloca la marca dorada en la parada activa.
        }
    }

    /** Dibuja los vehículos del tráfico autónomo en la ciudad con su orientación y piezas. */
    private void dibujarTrafico() {
        for (AutoTrafico auto : trafico) {
            float coseno = (float) Math.cos(auto.angulo);
            float seno = (float) Math.sin(auto.angulo);

            // Carrocería con su color distintivo
            cajaGirada(auto.x, 0.65f, auto.z, 1.65f, 0.55f, 2.6f, auto.r, auto.g, auto.b, auto.angulo);
            // Cabina oscura
            float cabinaX = auto.x + seno * 0.12f;
            float cabinaZ = auto.z + coseno * 0.12f;
            cajaGirada(cabinaX, 1.12f, cabinaZ, 1.3f, 0.55f, 1.25f, 0.15f, 0.20f, 0.25f, auto.angulo);

            // Faros delanteros y traseros
            float frenteX = -(float) Math.sin(auto.angulo);
            float frenteZ = -(float) Math.cos(auto.angulo);
            float lateralX = -(float) Math.cos(auto.angulo);
            float lateralZ = (float) Math.sin(auto.angulo);

            if (!vistaMapa) {
                // Faros delanteros
                for (float sep : new float[] {-0.55f, 0.55f}) {
                    float fx = auto.x + frenteX * 1.32f + lateralX * sep;
                    float fz = auto.z + frenteZ * 1.32f + lateralZ * sep;
                    entero("uEmision", 1);
                    cajaGirada(fx, 0.68f, fz, 0.35f, 0.2f, 0.08f, 1.0f, 0.95f, 0.6f, auto.angulo);
                    entero("uEmision", 0);
                }
            }
        }
    }

    /** Carteles de señalización vial y nombres de sectores urbanos. */
    private void dibujarSenalesUrbanas() {
        // Cartel vial en el cruce central
        caja(0, 2.5f, -1.0f, 0.15f, 5.0f, 0.15f, 0.3f, 0.35f, 0.4f); // Poste del cartel
        caja(0, 4.5f, -1.0f, 2.8f, 0.9f, 0.15f, 0.12f, 0.45f, 0.85f); // Panel azul de señalización
        caja(0, 4.5f, -0.92f, 2.5f, 0.7f, 0.04f, 0.95f, 0.95f, 0.95f); // Letrero reflectante del sector

        // Hidrantes contra incendios en esquinas
        float[][] esquinasHidrantes = {{-36, 14}, {14, -36}, {-14, 36}};
        for (float[] pos : esquinasHidrantes) {
            caja(pos[0], 0.55f, pos[1], 0.4f, 0.75f, 0.4f, 0.9f, 0.15f, 0.1f); // Cuerpo rojo
            caja(pos[0], 0.95f, pos[1], 0.55f, 0.2f, 0.55f, 0.8f, 0.8f, 0.85f); // Tapa metálica
        }
    }

    /** Marca la próxima parada con una plataforma y una baliza flotante. */
    private void dibujarDestino() {
        float x = DESTINOS[entregas][0]; // Lee el X de la próxima entrega.
        float z = DESTINOS[entregas][1]; // Lee el Z de la próxima entrega.
        entero("uEmision", 1); // Hace que el objetivo sea visible incluso de noche.
        caja(x, 0.06f, z, 5, 0.08f, 5, 1, 0.72f, 0.12f); // Dibuja una marca dorada sobre el asfalto.
        if (!vistaMapa) { // Evita añadir una baliza tridimensional al mapa pequeño.
            float alturaBaliza = 3.5f + (float) Math.sin(tiempo * 2) * 0.3f; // Hace oscilar la baliza suavemente.
            cajaGirada(x, alturaBaliza, z, 0.8f, 0.8f, 0.8f, 1, 0.8f, 0.15f, tiempo); // Dibuja el cubo giratorio del objetivo.
        }
        entero("uEmision", 0); // Devuelve a los siguientes objetos su iluminación normal.
    }

    // ==================== 5. DECORACIÓN DE LAS MANZANAS ====================

    /** Decide qué decoración corresponde a cada tipo de parcela. */
    private void decorarCiudad() {
        for (int fila = 0; fila < MAPA.length; fila++) { // Recorre las filas del mapa.
            for (int columna = 0; columna < MAPA[fila].length; columna++) { // Recorre las columnas de esa fila.
                float x = centro(columna); // Obtiene el centro horizontal de la parcela.
                float z = centro(fila); // Obtiene el centro de la parcela en profundidad.
                int tipo = MAPA[fila][columna]; // Lee el contenido de la celda.
                if (tipo == 2) { // Detecta una parcela de parque.
                    dibujarParque(x, z); // Añade árboles y un banco.
                }
                if (tipo == 1) { // Detecta una parcela con edificio.
                    float altura = 5 + (fila * 3 + columna * 7) % 9; // Recupera la misma altura calculada en clase1.
                    dibujarVentanas(x, z, altura); // Coloca ventanas en sus cuatro fachadas.
                }
                if (tipo != 0) { // La señalización se coloca junto a las manzanas, no en celdas de calle.
                    dibujarPasoPeatonal(x, z); // Añade el cruce pintado sobre la calle contigua.
                    dibujarSemaforo(x + 4, z - 4); // Coloca el semáforo dentro de la acera.
                }
            }
        }
    }

    /** Construye cuatro árboles y un banco utilizando cajas. */
    private void dibujarParque(float x, float z) {
        float[] posiciones = {-2.5f, 2.5f}; // Define desplazamientos respecto al centro de la parcela.
        for (float desplazamientoX : posiciones) { // Selecciona el lado izquierdo o derecho del parque.
            for (float desplazamientoZ : posiciones) { // Selecciona el lado delantero o trasero.
                float arbolX = x + desplazamientoX; // Convierte el desplazamiento local en coordenada X mundial.
                float arbolZ = z + desplazamientoZ; // Convierte el desplazamiento local en coordenada Z mundial.
                caja(arbolX, 1.2f, arbolZ, 0.35f, 2, 0.35f, 0.38f, 0.22f, 0.12f); // Dibuja el tronco marrón.
                caja(arbolX, 2.7f, arbolZ, 2, 2.3f, 2, 0.12f, 0.42f, 0.23f); // Dibuja la copa verde del árbol.
            }
        }
        caja(x, 0.65f, z, 3, 0.25f, 0.8f, 0.55f, 0.30f, 0.13f); // Dibuja el asiento de madera del banco.
        caja(x, 0.4f, z, 2, 0.6f, 0.35f, 0.22f, 0.24f, 0.24f); // Dibuja el soporte oscuro del banco.
        caja(x, 1, z + 0.35f, 3, 0.7f, 0.15f, 0.55f, 0.30f, 0.13f); // Dibuja el respaldo detrás del asiento.
    }

    /** Distribuye ventanas por pisos en las cuatro paredes del edificio. */
    private void dibujarVentanas(float x, float z, float altura) {
        if (noche) { // Las ventanas simulan habitaciones encendidas en el ambiente nocturno.
            entero("uEmision", 1); // Permite ver el color de las ventanas sin depender de farolas.
        }
        for (float y = 1.7f; y < altura; y += 2) { // Recorre los pisos separados por dos unidades de altura.
            for (float desplazamiento = -2; desplazamiento <= 2; desplazamiento += 2) { // Coloca tres ventanas por fachada.
                caja(x + desplazamiento, y, z - 3.51f, 0.8f, 0.9f, 0.04f, 0.95f, 0.75f, 0.38f); // Ventana de la fachada norte.
                caja(x + desplazamiento, y, z + 3.51f, 0.8f, 0.9f, 0.04f, 0.95f, 0.75f, 0.38f); // Ventana de la fachada sur.
                caja(x - 3.51f, y, z + desplazamiento, 0.04f, 0.9f, 0.8f, 0.95f, 0.75f, 0.38f); // Ventana de la fachada oeste.
                caja(x + 3.51f, y, z + desplazamiento, 0.04f, 0.9f, 0.8f, 0.95f, 0.75f, 0.38f); // Ventana de la fachada este.
            }
        }
        entero("uEmision", 0); // Restablece la iluminación normal de los demás elementos.
    }

    /** Dibuja las franjas blancas sobre la calle contigua al norte de la manzana. */
    private void dibujarPasoPeatonal(float x, float z) {
        for (int desplazamiento = -3; desplazamiento <= 3; desplazamiento++) { // Coloca siete franjas paralelas.
            caja(x + desplazamiento, 0.045f, z - 8, 0.45f, 0.04f, 2, 0.85f, 0.87f, 0.83f); // Eleva la pintura un poco sobre el suelo.
        }
    }

    /** Construye un semáforo decorativo que alterna rojo, verde y amarillo cada 12 segundos. */
    private void dibujarSemaforo(float x, float z) {
        caja(x, 1.7f, z, 0.18f, 2.8f, 0.18f, 0.18f, 0.20f, 0.22f); // Dibuja el poste sobre la acera.
        caja(x, 3.1f, z, 0.55f, 1.2f, 0.45f, 0.08f, 0.10f, 0.12f); // Dibuja la carcasa de las tres luces.
        int fase = (int) (tiempo % 12); // Repite un ciclo de segundos comprendidos entre 0 y 11.
        for (int indice = 0; indice < 3; indice++) { // Recorre rojo arriba, amarillo al centro y verde abajo.
            boolean encendida = false; // Parte de una bombilla apagada.
            if (indice == 0) { // Selecciona la bombilla roja.
                encendida = fase < 5; // Rojo durante los primeros 5 segundos (0 a 4).
            } else if (indice == 2) { // Selecciona la bombilla verde.
                encendida = fase >= 5 && fase < 10; // Verde durante los siguientes 5 segundos (5 a 9).
            } else { // Selecciona la bombilla amarilla.
                encendida = fase >= 10; // Amarillo durante los últimos 2 segundos (10 y 11) antes de reiniciar a rojo.
            }
            float brillo = 0.15f; // Conserva un color tenue cuando la bombilla está apagada.
            entero("uEmision", 0); // Configura inicialmente una superficie sin emisión.
            if (encendida) { // Comprueba si esta bombilla corresponde a la fase activa.
                brillo = 1; // Usa intensidad completa para su color.
                entero("uEmision", 1); // Hace que la bombilla se vea encendida.
            }
            float rojo = 0; // Componente roja inicialmente ausente.
            float verde = 0; // Componente verde inicialmente ausente.
            if (indice < 2) { // Rojo y amarillo necesitan componente roja.
                rojo = brillo; // Añade rojo con la intensidad elegida.
            }
            if (indice > 0) { // Amarillo y verde necesitan componente verde.
                verde = brillo; // Añade verde; rojo más verde produce amarillo.
            }
            float altura = 3.45f - indice * 0.35f; // Separa verticalmente las tres bombillas.
            caja(x, altura, z - 0.24f, 0.28f, 0.25f, 0.06f, rojo, verde, 0.02f); // Dibuja la bombilla frente a la carcasa.
        }
        entero("uEmision", 0); // Evita que el siguiente objeto herede la emisión del semáforo.
    }

    // ==================== 6. MINIMAPA: SEGUNDO PASE DE DIBUJO ====================

    /** Dibuja la escena principal y después la misma ciudad desde arriba, en un recuadro. */
    @Override // Amplía el cuadro completo definido en clase1.
    protected void dibujarFrame() {
        super.dibujarFrame(); // Dibuja primero la vista normal de la ciudad.
        if (!mostrarMapa) { // Comprueba si el usuario ocultó el minimapa con M.
            return; // Conserva únicamente la imagen principal.
        }
        int dimensionMenor = Math.min(ancho, alto); // Busca la dimensión que limita el espacio disponible.
        int lado = Math.min(260, dimensionMenor / 3); // Limita el mapa a 260 píxeles y a un tercio de la ventana.
        int margen = Math.min(18, dimensionMenor / 20); // Calcula una separación adaptable respecto a los bordes.
        int x = ancho - lado - margen; // Ubica el recuadro cerca del borde derecho.
        int y = alto - lado - margen; // Ubica el recuadro arriba; OpenGL mide Y desde abajo.
        glEnable(GL_SCISSOR_TEST); // Activa el recorte para no borrar el resto de la escena.
        glScissor(x - 3, y - 3, lado + 6, lado + 6); // Selecciona el mapa más un borde de tres píxeles.
        glClearColor(0.8f, 0.87f, 0.94f, 1); // Define un color claro para el marco.
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT); // Borra solo el recuadro exterior gracias al scissor.
        glScissor(x, y, lado, lado); // Reduce el recorte al interior del minimapa.
        glClearColor(0.06f, 0.10f, 0.15f, 1); // Define el fondo oscuro del mapa.
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT); // Limpia color y profundidad dentro del mapa.
        glViewport(x, y, lado, lado); // Redirige la proyección al recuadro cuadrado.
        entero("uMapa", 1); // Selecciona la proyección ortográfica del shader de clase1.
        vistaMapa = true; // Indica a escena() que omita decoración pequeña y baliza flotante.
        try { // Asegura que el estado de dibujo se restaure incluso si el segundo pase falla.
            escena(); // Dibuja otra vez la misma ciudad, ahora vista desde arriba.
            dibujarIndicadorDestinoMapa(); // Resalta el destino activo sobre el mapa superior.
            dibujarIndicadorAuto(); // Resalta la posición y el frente del jugador en el mapa.
        } finally { // El siguiente cuadro debe volver a la configuración de pantalla completa.
            vistaMapa = false; // Reactiva los detalles de la escena principal.
            entero("uMapa", 0); // Recupera la proyección en perspectiva.
            glDisable(GL_SCISSOR_TEST); // Permite que la próxima limpieza abarque toda la pantalla.
            glViewport(0, 0, ancho, alto); // Recupera el área de dibujo de la ventana completa.
        }
        if (glGetError() != GL_NO_ERROR) { // Comprueba que el pase del mapa no haya generado errores OpenGL.
            throw new IllegalStateException("Error OpenGL en minimapa"); // Expone el error en la consola.
        }
    }

    /** Dibuja el marcador de la entrega activa visible en el minimapa por encima de los edificios. */
    private void dibujarIndicadorDestinoMapa() {
        if (entregas < DESTINOS.length) { // Solo dibuja si quedan entregas activas.
            float destX = DESTINOS[entregas][0]; // Coordenada X del destino activo.
            float destZ = DESTINOS[entregas][1]; // Coordenada Z del destino activo.
            caja(destX, 24, destZ, 4.5f, 0.2f, 4.5f, 1.0f, 0.82f, 0.15f); // Resalta el destino con un recuadro dorado luminoso.
        }
    }

    /** Dibuja una marca cian y una punta blanca por encima de los edificios del minimapa, y la chata remolcada. */
    private void dibujarIndicadorAuto() {
        cajaGirada(autoX, 25, autoZ, 2.2f, 0.1f, 3.2f, 0.1f, 1, 1, angulo); // Marca la posición del auto con un rectángulo cian orientado.
        cajaGirada(chataX, 25, chataZ, 1.8f, 0.1f, 2.4f, 0.25f, 0.6f, 0.9f, chataAngulo); // Marca la posición de la chata remolcada.
        float frenteX = -(float) Math.sin(angulo); // Calcula la dirección frontal en el eje X.
        float frenteZ = -(float) Math.cos(angulo); // Calcula la dirección frontal en el eje Z.
        float puntaX = autoX + frenteX * 2; // Desplaza la punta dos unidades hacia delante en X.
        float puntaZ = autoZ + frenteZ * 2; // Desplaza la punta dos unidades hacia delante en Z.
        caja(puntaX, 26, puntaZ, 0.9f, 0.1f, 0.9f, 1, 1, 1); // Dibuja la punta blanca encima del indicador cian.
    }

    /** Punto de entrada del proyecto final. */
    public static void main(String[] args) {
        clase4 aplicacion = new clase4(); // Crea la versión con todas las etapas acumuladas.
        aplicacion.run(); // Inicia el ciclo de vida completo de la aplicación.
    }
}
