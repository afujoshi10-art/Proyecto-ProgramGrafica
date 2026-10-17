import os
import sys
from reportlab.lib.pagesizes import letter
from reportlab.lib.colors import HexColor
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, HRFlowable
)
from reportlab.pdfgen import canvas

class NumberedCanvas(canvas.Canvas):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self._saved_page_states = []

    def showPage(self):
        self._saved_page_states.append(dict(self.__dict__))
        self._startPage()

    def save(self):
        num_pages = len(self._saved_page_states)
        for state in self._saved_page_states:
            self.__dict__.update(state)
            self.draw_page_decorations(num_pages)
            super().showPage()
        super().save()

    def draw_page_decorations(self, total_pages):
        self.saveState()
        self.setFont("Helvetica", 8)
        self.setFillColor(HexColor("#64748B"))
        
        # Header (pages > 1)
        if self._pageNumber > 1:
            self.drawString(42, 756, "Ampliación de una Ciudad Interactiva con OpenGL — Memoria Técnica")
            self.setStrokeColor(HexColor("#CBD5E1"))
            self.setLineWidth(0.5)
            self.line(42, 750, 570, 750)
            
        # Footer (all pages)
        self.setStrokeColor(HexColor("#E2E8F0"))
        self.setLineWidth(0.5)
        self.line(42, 38, 570, 38)
        self.drawString(42, 27, "Programación Gráfica • Java 17 / LWJGL 3.3.3 / OpenGL 3.3 Core")
        self.drawRightString(570, 27, f"Página {self._pageNumber} de {total_pages}")
        self.restoreState()

def generar_pdf():
    pdf_path = r"c:\Users\HP\Desktop\pryecto Grafica\CiudadConduccion\CiudadConduccion\Documento_Ampliacion_Ciudad_OpenGL.pdf"
    doc = SimpleDocTemplate(
        pdf_path,
        pagesize=letter,
        leftMargin=42,
        rightMargin=42,
        topMargin=42,
        bottomMargin=42
    )

    styles = getSampleStyleSheet()

    primary = HexColor("#1E3A8A")   # Azul marino oscuro
    secondary = HexColor("#0284C7") # Azul cielo
    dark_txt = HexColor("#0F172A")

    title_style = ParagraphStyle(
        'DocTitle',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=18,
        leading=22,
        textColor=primary,
        spaceAfter=3
    )
    
    subtitle_style = ParagraphStyle(
        'DocSub',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=10.5,
        leading=14,
        textColor=secondary,
        spaceAfter=9
    )

    h1_style = ParagraphStyle(
        'Heading1_Custom',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=11.5,
        leading=15,
        textColor=primary,
        spaceBefore=10,
        spaceAfter=4,
        keepWithNext=True
    )

    body_style = ParagraphStyle(
        'Body_Custom',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=9,
        leading=13,
        textColor=dark_txt,
        spaceAfter=5
    )

    bullet_style = ParagraphStyle(
        'Bullet_Custom',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8.8,
        leading=12.5,
        textColor=dark_txt,
        leftIndent=11,
        spaceAfter=3.5
    )

    table_header = ParagraphStyle(
        'TableHeader',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=8.2,
        leading=10.5,
        textColor=HexColor("#FFFFFF")
    )

    table_cell = ParagraphStyle(
        'TableCell',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8,
        leading=10.8,
        textColor=dark_txt
    )

    code_inline = ParagraphStyle(
        'CodeInline',
        parent=styles['Normal'],
        fontName='Courier-Bold',
        fontSize=8,
        leading=10.5,
        textColor=HexColor("#0F766E")
    )

    story = []

    # Title & Banner
    story.append(Paragraph("Ampliación de una Ciudad Interactiva con OpenGL", title_style))
    story.append(Paragraph("<b>Actividad Práctica de Programación Gráfica</b> • Memoria Técnica y Manual de Demostración", subtitle_style))
    story.append(HRFlowable(width="100%", thickness=1.2, color=primary, spaceBefore=0, spaceAfter=8))

    # 1. Descripción del Diseño de la Ciudad
    story.append(Paragraph("1. Descripción del Diseño de la Ciudad", h1_style))
    story.append(Paragraph(
        "El entorno virtual se modeló a partir de una matriz procedural ampliada a <b>11 × 11 celdas</b> "
        "(frente al esquema original de 7 × 7), manteniendo rigurosamente la escala de cada celda (10 × 10 unidades de mundo). "
        "El área total abarca <b>110 × 110 unidades</b> con límites de circulación en <b>±55</b> en los ejes X y Z.",
        body_style
    ))
    story.append(Paragraph(
        "• <b>Morfología y zonificación urbana:</b> La metrópoli incorpora <b>17 manzanas con edificios</b> (superando la exigencia mínima de 12) "
        "y <b>4 parques arbolados</b> distribuidos armónicamente. En el centro neurálgico se dispuso un cruce despejado de gran amplitud que garantiza la interconexión completa de la red vial.",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Variación procedural:</b> Cada rascacielos exhibe variaciones matemáticas en altura (de 5 a 13 unidades) y tono cromático calculadas determinísticamente a partir de sus coordenadas matriciales.",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Coherencia del escenario:</b> La base de asfalto se extendió a 110 × 110 unidades, las aceras peatonales delimitan cada parcela construida y se adaptaron las cámaras orbital y de seguimiento junto al frustum de perspectiva para encuadrar la totalidad del mapa sin recortes.",
        bullet_style
    ))

    # 2. Controles de Conducción y Visualización
    story.append(Paragraph("2. Controles de Conducción y Visualización", h1_style))
    table_data = [
        [Paragraph("Control / Tecla", table_header), Paragraph("Acción", table_header), Paragraph("Alcance / Módulo", table_header)],
        [Paragraph("<b>W / S</b> o <b>↑ / ↓</b>", code_inline), Paragraph("Aceleración del motor / frenado y marcha atrás con dirección invertida", table_cell), Paragraph("Conducción dinámica", table_cell)],
        [Paragraph("<b>A / D</b> o <b>← / →</b>", code_inline), Paragraph("Giro de dirección con radio proporcional a la velocidad actual", table_cell), Paragraph("Física del vehículo", table_cell)],
        [Paragraph("<b>ESPACIO</b>", code_inline), Paragraph("Freno de servicio instantáneo con desaceleración exponencial", table_cell), Paragraph("Sistema de frenado", table_cell)],
        [Paragraph("<b>C</b>", code_inline), Paragraph("Alternar entre cámara de seguimiento en 3ª persona y aérea panorámica", table_cell), Paragraph("Cámara interactiva", table_cell)],
        [Paragraph("<b>N</b>", code_inline), Paragraph("Alternar en tiempo real entre ambiente Diurno y Nocturno", table_cell), Paragraph("Iluminación global", table_cell)],
        [Paragraph("<b>F</b>", code_inline), Paragraph("Encender / apagar los dos focos delanteros del automóvil", table_cell), Paragraph("Focos direccionales", table_cell)],
        [Paragraph("<b>M</b>", code_inline), Paragraph("Mostrar / ocultar el minimapa ortográfico superior derecho", table_cell), Paragraph("Minimapa dual", table_cell)],
        [Paragraph("<b>R</b>", code_inline), Paragraph("Reinicio completo: restaura posición (-50, 50), velocidad, ángulo, entregas y tráfico", table_cell), Paragraph("Gestión de partida", table_cell)],
        [Paragraph("<b>ESC</b>", code_inline), Paragraph("Cierre limpio de la ventana GLFW y liberación de memoria GPU (VAO, VBO, shaders)", table_cell), Paragraph("Ciclo de vida", table_cell)]
    ]
    t = Table(table_data, colWidths=[110, 288, 130])
    t.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, 0), primary),
        ('ALIGN', (0, 0), (-1, -1), 'LEFT'),
        ('VALIGN', (0, 0), (-1, -1), 'MIDDLE'),
        ('ROWBACKGROUNDS', (0, 1), (-1, -1), [HexColor("#FFFFFF"), HexColor("#F8FAFC")]),
        ('GRID', (0, 0), (-1, -1), 0.5, HexColor("#CBD5E1")),
        ('TOPPADDING', (0, 0), (-1, -1), 3),
        ('BOTTOMPADDING', (0, 0), (-1, -1), 3),
    ]))
    story.append(t)

    # 3. Funciones Implementadas
    story.append(Paragraph("3. Funciones Implementadas", h1_style))
    story.append(Paragraph(
        "• <b>Iluminación difusa y fuentes puntuales:</b> Cálculo en GLSL (Lambert) sustentado en normales unitarias. "
        "<b>16 farolas activas</b> distribuidas por la ciudad con atenuación cuadrática real sobre asfalto y fachadas. Focos del vehículo con 2 haces cónicos "
        "(smoothstep) orientados dinámicamente con la carrocería. Distinción estricta de emisión visual (uEmision) frente al aporte lumínico real.",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Decoración urbana detallada:</b> Parques equipados con 4 árboles de tronco y follaje volumétrico más bancos de madera; ventanas iluminadas de noche en edificios; franjas de pasos peatonales en las calzadas contiguas.",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Semáforos temporizados:</b> Balizas animadas con secuencia estricta por tiempo: rojo (5 s), verde (5 s) y amarillo (2 s).",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Minimapa simultáneo (2º pase de renderizado):</b> Proyección ortográfica superior aislada mediante glScissor y glViewport, norte arriba, "
        "indicador cian del vehículo orientado, destino activo dorado y encuadre adaptable ante redimensionamiento de ventana.",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Mecánica de entregas:</b> Recorrido secuencial de 3 paradas con detección de proximidad (< 3 m) y frenado (< 1 m/s), baliza giratoria dorada sobre el asfalto y cronómetro de victoria.",
        bullet_style
    ))

    # --- PÁGINA 2 ---
    story.append(Paragraph(
        "• <b>Tráfico autónomo y colisiones entre carros (Mejora Opcional):</b> Se implementaron 3 vehículos autónomos (patrulla azul, taxi amarillo y sedán verde) "
        "con circuitos cerrados por waypoints en calzada, orientación automática y un <b>sistema bidireccional de colisiones vehículo-vehículo</b>: "
        "el automóvil del jugador no puede atravesar a los NPCs y los vehículos autónomos frenan preventivamente ante cualquier auto en su trayectoria.",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Mobiliario urbano y señalización (Mejora Opcional):</b> Carteles viales reflectantes en pórticos elevados del cruce e hidrantes de bomberos en aceras y esquinas.",
        bullet_style
    ))

    # 4. Limitaciones Conocidas
    story.append(Paragraph("4. Limitaciones Conocidas", h1_style))
    story.append(Paragraph(
        "• <b>Iluminación local sin sombras arrojadas:</b> El modelo Lambertiano opera de forma analítica en el fragment shader sin búfer de profundidad adicional para sombras (Shadow Mapping); por ende, las farolas iluminan caras orientadas hacia ellas sin proyectar penumbras tras obstáculos.",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Colisiones por aproximación circular:</b> Para maximizar el rendimiento y evitar problemas de enganche de mallas complejas, los vehículos utilizan esferas/círculos de delimitación (radio 1.65 m), lo cual garantiza detección fluida y robusta sin deformación de carrocerías.",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Física de conducción arcade simplificada:</b> La tracción, desaceleración e inercia se modelan de manera reactiva e intuitiva sin simular suspensión mecánica individual ni deslizamiento lateral complejo en 4 neumáticos.",
        bullet_style
    ))

    # 5. Instrucciones de Ejecución
    story.append(Paragraph("5. Instrucciones de Ejecución", h1_style))
    story.append(Paragraph(
        "El proyecto está desarrollado en <b>Java 17</b> con <b>Apache Maven</b> y <b>LWJGL 3.3.3</b>. Para compilar y ejecutar, abra una terminal en el directorio raíz del proyecto (donde reside <font face='Courier'>pom.xml</font>):",
        body_style
    ))
    exec_box = [
        [Paragraph("<b>Comando de ejecución (Versión Final Completa):</b>", table_header)],
        [Paragraph("<font face='Courier'>mvn compile exec:exec</font>", code_inline)],
        [Paragraph("<b>Ejecución por etapas individuales del guion de enseñanza / Pruebas unitarias:</b>", table_header)],
        [Paragraph("<font face='Courier'>mvn compile exec:exec -DmainClass=com.graphics.clase1</font>  <i>(Etapa 1: Ciudad y mapa)</i><br/>"
                   "<font face='Courier'>mvn compile exec:exec -DmainClass=com.graphics.clase2</font>  <i>(Etapa 2: Conducción y colisiones)</i><br/>"
                   "<font face='Courier'>mvn compile exec:exec -DmainClass=com.graphics.clase3</font>  <i>(Etapa 3: Iluminación y faros)</i><br/>"
                   "<font face='Courier'>mvn compile exec:exec -DmainClass=com.graphics.clase4</font>  <i>(Etapa 4: Versión final)</i><br/>"
                   "<b>Ejecución de la suite de pruebas automatizadas:</b> <font face='Courier'>mvn test</font>", table_cell)]
    ]
    t_exec = Table(exec_box, colWidths=[528])
    t_exec.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, 0), primary),
        ('BACKGROUND', (0, 1), (-1, 1), HexColor("#F8FAFC")),
        ('BACKGROUND', (0, 2), (-1, 2), secondary),
        ('BACKGROUND', (0, 3), (-1, 3), HexColor("#F8FAFC")),
        ('GRID', (0, 0), (-1, -1), 0.5, HexColor("#CBD5E1")),
        ('TOPPADDING', (0, 0), (-1, -1), 3),
        ('BOTTOMPADDING', (0, 0), (-1, -1), 3),
    ]))
    story.append(t_exec)

    # 6. Identificación de Recursos y Fragmentos Externos
    story.append(Paragraph("6. Identificación de Recursos y Fragmentos Externos", h1_style))
    story.append(Paragraph(
        "• <b>Base pedagógica:</b> Estructura arquitectónica inicial inspirada en las plantillas docentes <i>AppCamara.java</i> y <i>AppLaberinto.java</i>, empleando GLFW y bindings de OpenGL 3.3 suministrados por la biblioteca <b>LWJGL 3.3.3</b>.",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Geometría 100% procedural:</b> No se emplean imágenes externas, texturas descargadas ni archivos de mallas 3D (.obj, .gltf, .fbx). Cada prisma, acera, edificio, árbol, semáforo, vehículo y cartel vial se genera exclusivamente en código Java primitivo mediante traslaciones y escalados del cubo unitario (36 vértices cargados en VBO/VAO).",
        bullet_style
    ))
    story.append(Paragraph(
        "• <b>Herramientas y bibliotecas de terceros:</b> Apache Maven 3.9 (gestión de dependencias y ciclo de compilación) y JUnit 3.8.1 (verificación de colisiones, límites y lógica de reinicio).",
        bullet_style
    ))

    doc.build(story, canvasmaker=NumberedCanvas)
    print(f"PDF generado exitosamente y balanceado en: {pdf_path}")

if __name__ == "__main__":
    generar_pdf()
