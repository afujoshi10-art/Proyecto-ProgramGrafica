package com.graphics; // Mantiene esta lección junto a las clases anteriores.

import static org.lwjgl.glfw.GLFW.*; // Incluye las constantes de las teclas N y F.

/**
 * CLASE 3: ILUMINACIÓN DE LA CIUDAD.
 * Conserva ciudad y conducción; añade sol, farolas y focos del vehículo.
 * El shader calcula iluminación local: este ejemplo todavía no proyecta sombras.
 */
public class clase3 extends clase2 {

    // ==================== 1. ESTADO Y POSICIONES DE LAS LUCES ====================
    protected boolean noche = false; // Inicia la escena con iluminación nocturna.
    protected boolean faros = true; // Inicia los focos del auto encendidos.
    // 16 farolas distribuidas en las esquinas de las aceras y calles de la ciudad ampliada 11x11 (mínimo exigido: 9)
    protected static final float[][] LUCES = {
        {-44, 4.5f, -44}, {-24, 4.5f, -44}, {16, 4.5f, -44}, {36, 4.5f, -44},
        {-44, 4.5f, -24}, {-4, 4.5f, -24},  {16, 4.5f, -24}, {36, 4.5f, -24},
        {-44, 4.5f,  16}, {-4, 4.5f,  16},  {16, 4.5f,  16}, {36, 4.5f,  16},
        {-44, 4.5f,  36}, {-24, 4.5f,  36}, {16, 4.5f,  36}, {36, 4.5f,  36}
    };

    // ==================== 2. CONTROLES E INDICADORES ====================

    /** Añade los interruptores de iluminación a los controles existentes. */
    @Override // Amplía el método de teclado de clase2.
    protected void tecla(int key) {
        super.tecla(key); // Conserva ESC, C y R.
        if (key == GLFW_KEY_N) { // Comprueba la tecla de cambio de ambiente.
            noche = !noche; // Alterna entre noche y día.
        }
        if (key == GLFW_KEY_F) { // Comprueba el interruptor de los focos del auto.
            faros = !faros; // Enciende los faros si estaban apagados y viceversa.
        }
    }

    /** Prepara el texto que clase2 incorpora al título de la ventana. */
    @Override // Añade información al espacio reservado para indicadores.
    protected String estadoExtra() {
        String ambiente = "dia"; // Usa día como texto inicial.
        if (noche) { // Comprueba si está seleccionado el ambiente nocturno.
            ambiente = "noche"; // Reemplaza el texto por el estado real.
        }
        String estadoFaros = "OFF"; // Usa apagado como texto inicial de los focos.
        if (faros) { // Comprueba si las luces del auto están activas.
            estadoFaros = "ON"; // Indica que los faros están encendidos.
        }
        return " | N: " + ambiente + " | F: faros " + estadoFaros; // Devuelve ambos indicadores y sus teclas.
    }

    // ==================== 3. DATOS QUE RECIBE EL SHADER ====================

    /** Actualiza los uniforms de iluminación antes de dibujar la ciudad. */
    @Override // Sustituye el método vacío de clase1.
    protected void prepararLuces() {
        entero("uNoche", 0); // Inicialmente configura iluminación diurna.
        if (noche) { // Revisa el modo elegido por el usuario.
            entero("uNoche", 1); // Comunica al shader que debe usar iluminación nocturna.
        }
        entero("uFaros", 0); // Inicialmente desactiva los conos de luz del auto.
        if (faros) { // Revisa el interruptor de los faros.
            entero("uFaros", 1); // Activa el cálculo de los dos focos en el shader.
        }
        entero("uEmision", 0); // Hace que los objetos normales reciban iluminación.

        for (int indice = 0; indice < LUCES.length; indice++) { // Recorre las bombillas de la ciudad.
            float x = LUCES[indice][0]; // Lee la coordenada horizontal de la bombilla.
            float y = LUCES[indice][1]; // Lee su altura sobre el suelo.
            float z = LUCES[indice][2]; // Lee su coordenada en profundidad.
            vector("uLuces[" + indice + "]", x, y, z); // Envía esa posición al arreglo GLSL.
        }

        float frenteX = -(float) Math.sin(angulo); // Calcula hacia dónde apunta el auto en X.
        float frenteZ = -(float) Math.cos(angulo); // Calcula hacia dónde apunta el auto en Z.
        vector("uAuto", autoX, 0.7f, autoZ); // Envía el centro del vehículo a la altura de sus focos.
        vector("uFrente", frenteX, 0, frenteZ); // Envía la dirección frontal del vehículo.
    }

    // ==================== 4. MODELOS DE LAS FAROLAS ====================

    /** Dibuja postes y bombillas en las mismas posiciones usadas para calcular la luz. */
    @Override // Añade geometría a la ciudad y al auto heredados.
    protected void escena() {
        super.escena(); // Dibuja la ciudad y el vehículo de las primeras dos lecciones.
        for (float[] luz : LUCES) { // Selecciona una farola a la vez.
            float x = luz[0]; // Lee la posición horizontal del poste.
            float y = luz[1]; // Lee la altura de la bombilla.
            float z = luz[2]; // Lee la posición del poste en profundidad.
            caja(x, 2.2f, z, 0.18f, 4.4f, 0.18f, 0.20f, 0.24f, 0.28f); // Dibuja el poste delgado y oscuro.
            if (noche) { // Las bombillas aparentan estar encendidas únicamente de noche.
                entero("uEmision", 1); // Evita que la bombilla sea oscurecida por la iluminación.
            }
            caja(x, y, z, 0.7f, 0.35f, 0.7f, 1, 0.83f, 0.42f); // Dibuja la bombilla de color cálido.
            entero("uEmision", 0); // Restablece el material normal para el siguiente objeto.
        }
    }

    // ==================== 5. CÁLCULO DE LUZ EN LA GPU ====================

    /** Devuelve el programa GLSL que calcula el color iluminado de cada fragmento. */
    @Override // Reemplaza el shader de color plano de clase1.
    protected String fragmentShader() {
        return """
            #version 330 core // Selecciona la versión GLSL correspondiente a OpenGL 3.3.
            in vec3 vMundo; // Recibe la posición del fragmento en la ciudad.
            in vec3 vNormal; // Recibe la dirección perpendicular a la superficie.
            uniform vec3 uColor; // Recibe el color base de la caja.
            uniform vec3 uLuces[16]; // Recibe las posiciones de las 16 farolas distribuidas en la ciudad.
            uniform vec3 uAuto; // Recibe la posición del auto a la altura de los faros.
            uniform vec3 uFrente; // Recibe la dirección hacia la que apunta el vehículo.
            uniform int uNoche; // Vale 1 de noche y 0 de día.
            uniform int uFaros; // Vale 1 cuando los focos están encendidos.
            uniform int uEmision; // Vale 1 si el objeto debe conservar su color sin oscurecerse (bombillas, etc.).
            uniform int uMapa; // Vale 1 durante el dibujo del minimapa de clase4.
            out vec4 color; // Entrega el color RGBA final al framebuffer.

            void main() { // Se ejecuta para cada fragmento visible de una caja.
                if (uEmision == 1 || uMapa == 1) { // Bombillas y minimapa usan colores directos emisivos.
                    color = vec4(uColor, 1.0); // Conserva el color base con opacidad completa.
                    return; // Termina el shader sin calcular iluminación externa.
                }

                vec3 normal = normalize(vNormal); // Convierte la normal interpolada en un vector unitario.
                vec3 luz = vec3(0.50); // Define la luz ambiental diurna que llega a todas las caras.
                float intensidadSol = 0.65; // Define la fuerza de la iluminación direccional diurna.
                if (uNoche == 1) { // Ajusta el ambiente si es de noche.
                    luz = vec3(0.12, 0.16, 0.24); // Luz ambiental nocturna tenue que permite visibilidad para conducir.
                    intensidadSol = 0.10; // Luz direccional nocturna (luna) para contraste sutil.
                }
                vec3 direccionSol = normalize(vec3(0.4, 1.0, 0.3)); // Define la fuente direccional del cielo.
                float incidenciaSol = max(dot(normal, direccionSol), 0.0); // Cálculo difuso (Lambert): normal vs dirección de la luz.
                luz += vec3(intensidadSol) * incidenciaSol; // Suma la contribución direccional al ambiente.

                if (uNoche == 1) { // Calcula la iluminación aportada por las farolas al entorno nocturno.
                    for (int indice = 0; indice < 16; indice++) { // Acumula el aporte de cada una de las 16 farolas.
                        vec3 haciaLuz = uLuces[indice] - vMundo; // Vector desde la superficie hacia la bombilla.
                        float distancia = length(haciaLuz); // Distancia Euclidiana hacia la farola.
                        float difusa = max(dot(normal, normalize(haciaLuz)), 0.0); // Luz difusa en el suelo/edificios cercanos.
                        float atenuacion = 1.0 + 0.12 * distancia + 0.045 * distancia * distancia; // Atenuación cuadrática con la distancia.
                        vec3 colorFarola = vec3(1.0, 0.78, 0.40); // Tono cálido emitido por la bombilla hacia el entorno.
                        luz += colorFarola * difusa * 3.2 / atenuacion; // Aporte de iluminación real sobre la superficie.
                    }
                }

                if (uFaros == 1) { // Focos delanteros del vehículo: 2 focos orientados hacia delante.
                    for (int indice = 0; indice < 2; indice++) { // Dos focos (izquierdo y derecho).
                        vec3 lateral = vec3(-uFrente.z, 0.0, uFrente.x); // Vector perpendicular al frente (eje lateral).
                        float separacion = (indice == 0) ? -0.55 : 0.55; // Separación de los dos faros delanteros.
                        vec3 origen = uAuto + uFrente * 1.36 + lateral * separacion; // Origen exacto del faro delantero.
                        vec3 haciaSuperficie = vMundo - origen; // Vector hacia el punto de la escena.
                        float distancia = length(haciaSuperficie); // Distancia al objeto iluminado.
                        vec3 eje = normalize(uFrente + vec3(0.0, -0.08, 0.0)); // Proyección hacia adelante levemente hacia abajo.
                        float alineacion = dot(normalize(haciaSuperficie), eje); // Coseno del ángulo respecto al haz del faro.
                        float cono = smoothstep(0.85, 0.97, alineacion); // Cono de luz focalizado con borde suave.
                        float difusa = max(dot(normal, -normalize(haciaSuperficie)), 0.0); // Cálculo difuso según orientación de la superficie.
                        float atenuacion = 1.0 + 0.04 * distancia * distancia; // Alcance limitado del haz del automóvil.
                        vec3 colorFaro = vec3(1.0, 0.95, 0.75); // Focos de luz cálida y brillante hacia adelante.
                        luz += colorFaro * cono * difusa * 9.0 / atenuacion; // Aporte del foco a la iluminación del entorno.
                    }
                }

                color = vec4(uColor * luz, 1.0); // Multiplica el color base del material por la iluminación total.
            }
            """; // Finaliza el texto GLSL que Java enviará a OpenGL.
    }

    /** Punto de entrada de la tercera lección. */
    public static void main(String[] args) {
        clase3 aplicacion = new clase3(); // Crea la etapa con iluminación.
        aplicacion.run(); // Inicia el ciclo de vida heredado de clase1.
    }
}
