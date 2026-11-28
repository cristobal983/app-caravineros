import os
import sys
from reportlab.lib import colors
from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, KeepTogether, PageBreak, HRFlowable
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
            self.draw_page_number(num_pages)
            super().showPage()
        super().save()

    def draw_page_number(self, page_count):
        self.saveState()
        self.setFont("Helvetica", 8)
        self.setFillColor(colors.HexColor("#4A5568"))

        # Header (desde la página 2)
        if self._pageNumber > 1:
            self.drawString(54, 750, "ESFOCAR - App Móvil Académica | Guía de Examen Final (EFT)")
            self.setStrokeColor(colors.HexColor("#CBD5E1"))
            self.setLineWidth(0.5)
            self.line(54, 742, 558, 742)

        # Footer
        footer_text = f"Página {self._pageNumber} de {page_count}"
        self.drawRightString(558, 36, footer_text)
        self.drawString(54, 36, "Duoc UC - DSY1105 Desarrollo de Aplicaciones Móviles")
        self.setStrokeColor(colors.HexColor("#CBD5E1"))
        self.setLineWidth(0.5)
        self.line(54, 48, 558, 48)

        self.restoreState()

def create_guide_pdf(filename):
    doc = SimpleDocTemplate(
        filename,
        pagesize=letter,
        leftMargin=54,
        rightMargin=54,
        topMargin=54,
        bottomMargin=54
    )

    styles = getSampleStyleSheet()

    # Colores institucionales
    c_verde = colors.HexColor("#00512C")      # Verde Carabineros
    c_verde_claro = colors.HexColor("#E8F5E9")
    c_oscuro = colors.HexColor("#1A202C")
    c_gris = colors.HexColor("#4A5568")
    c_borde = colors.HexColor("#CBD5E1")
    c_fondo_codigo = colors.HexColor("#F8FAFC")
    c_dorado = colors.HexColor("#D97706")

    # Estilos de párrafo
    title_style = ParagraphStyle(
        'DocTitle',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=20,
        leading=24,
        textColor=c_verde,
        alignment=1, # Centrado
        spaceAfter=6
    )

    subtitle_style = ParagraphStyle(
        'DocSubtitle',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=11,
        leading=15,
        textColor=c_gris,
        alignment=1,
        spaceAfter=14
    )

    h1_style = ParagraphStyle(
        'Heading1_Custom',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=14,
        leading=18,
        textColor=c_verde,
        spaceBefore=12,
        spaceAfter=6,
        keepWithNext=True
    )

    h2_style = ParagraphStyle(
        'Heading2_Custom',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=11,
        leading=15,
        textColor=colors.HexColor("#1E3A8A"),
        spaceBefore=8,
        spaceAfter=4,
        keepWithNext=True
    )

    body_style = ParagraphStyle(
        'Body_Custom',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=9.5,
        leading=13.5,
        textColor=c_oscuro,
        spaceAfter=6
    )

    body_bold = ParagraphStyle(
        'Body_Bold',
        parent=body_style,
        fontName='Helvetica-Bold'
    )

    code_style = ParagraphStyle(
        'Code_Custom',
        parent=styles['Normal'],
        fontName='Courier',
        fontSize=7.8,
        leading=10.5,
        textColor=colors.HexColor("#0F172A")
    )

    callout_style = ParagraphStyle(
        'Callout_Text',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=9,
        leading=13,
        textColor=colors.HexColor("#1E293B")
    )

    bullet_style = ParagraphStyle(
        'Bullet_Custom',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=9,
        leading=13,
        textColor=c_oscuro,
        leftIndent=12,
        spaceAfter=3
    )

    story = []

    # PORTADA / ENCABEZADO
    story.append(Paragraph("GUÍA MAESTRA DE ESTUDIO Y DEFENSA ANTE EL DOCENTE", title_style))
    story.append(Paragraph("<b>Proyecto:</b> Aplicación Móvil ESFOCAR (Escuela de Formación de Carabineros)<br/><b>Asignatura:</b> DSY1105 - Desarrollo de Aplicaciones Móviles | <b>Institución:</b> Duoc UC", subtitle_style))
    story.append(HRFlowable(width="100%", thickness=1.5, color=c_verde, spaceAfter=10))

    # RESUMEN EJECUTIVO / MATRIZ DE CUMPLIMIENTO
    story.append(Paragraph("1. Matriz de Cumplimiento de Requerimientos de la Rúbrica", h1_style))
    story.append(Paragraph("Esta tabla demuestra cómo el proyecto cumple al 100% con cada ítem exigido por la pauta del examen final (EFT):", body_style))

    matriz_data = [
        [Paragraph("<b>Requisito Exigido</b>", body_bold), Paragraph("<b>Ubicación en el Proyecto</b>", body_bold), Paragraph("<b>Estado y Justificación</b>", body_bold)],
        [
            Paragraph("<b>Consumo de APIs externas</b>", body_style),
            Paragraph("<code>FeriadosApiService.kt</code><br/><code>FeriadosScreen.kt</code>", body_style),
            Paragraph("<b>Cumplido</b>: Consume la API REST pública <i>Nager.Date</i> vía Retrofit + Corrutinas.", body_style)
        ],
        [
            Paragraph("<b>Microservicios propios (Spring Boot)</b>", body_style),
            Paragraph("<code>ComunicadosApiService.kt</code><br/><code>ComunicadosScreen.kt</code>", body_style),
            Paragraph("<b>Cumplido</b>: Cliente Retrofit hacia <code>http://10.0.2.2:8080/api/comunicados</code> con selector de URL IP dinámico.", body_style)
        ],
        [
            Paragraph("<b>Pruebas Unitarias</b>", body_style),
            Paragraph("<code>AsistenteIALogicTest.kt</code><br/>(35 tests automáticos en JVM)", body_style),
            Paragraph("<b>Cumplido</b>: 35 pruebas unitarias locales con JUnit4 (sin emulador) que validan toda la lógica y datos.", body_style)
        ],
        [
            Paragraph("<b>Generación APK firmado (Release)</b>", body_style),
            Paragraph("<code>app/build.gradle.kts</code><br/><code>app-release.apk</code>", body_style),
            Paragraph("<b>Cumplido</b>: Firmado con Keystore <code>esfocar-release.jks</code> (52.8 MB, modo release verificado).", body_style)
        ],
        [
            Paragraph("<b>Almacenamiento Local (Room SQLite)</b>", body_style),
            Paragraph("<code>AppDatabase.kt</code> (v7)<br/>5 Entidades y DAOs", body_style),
            Paragraph("<b>Cumplido</b>: Persistencia offline-first de Usuarios, Documentos (BLOB), Alertas y Retroalimentaciones.", body_style)
        ],
        [
            Paragraph("<b>Diseño Material 3 y Navegación</b>", body_style),
            Paragraph("<code>MainScreen.kt</code><br/><code>Theme.kt</code>", body_style),
            Paragraph("<b>Cumplido</b>: Scaffold, TopAppBar, NavigationBar, ModalNavigationDrawer y colores oficiales ESFOCAR.", body_style)
        ]
    ]

    t_matriz = Table(matriz_data, colWidths=[130, 160, 214])
    t_matriz.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, 0), c_verde_claro),
        ('GRID', (0, 0), (-1, -1), 0.5, c_borde),
        ('VALIGN', (0, 0), (-1, -1), 'TOP'),
        ('BOTTOMPADDING', (0, 0), (-1, -1), 5),
        ('TOPPADDING', (0, 0), (-1, -1), 5),
    ]))
    story.append(t_matriz)
    story.append(Spacer(1, 10))

    # CONSEJO PARA LA DEFENSA
    callout_defensa = Table([
        [Paragraph("<b>💡 Clave de Oro para la Defensa:</b><br/>El profesor evaluará tu dominio individual. Si te pide <i>'muéstrame la API externa'</i>, vas a la pestaña <b>Feriados</b>. Si te pide <i>'muéstrame la conexión al microservicio'</i>, vas a <b>Comunicados</b>. Si te pide <i>'muéstrame la base de datos'</i>, abres <b>Rúbricas</b> o <b>Alertas</b> y explicas que funciona Offline con Room SQLite.", callout_style)]
    ], colWidths=[504])
    callout_defensa.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), colors.HexColor("#FEF3C7")),
        ('BOX', (0, 0), (-1, -1), 1, c_dorado),
        ('PADDING', (0, 0), (-1, -1), 8),
    ]))
    story.append(callout_defensa)
    story.append(Spacer(1, 14))

    # SECCIÓN 2: ARQUITECTURA Y CÓDIGO PARTE A PARTE
    story.append(Paragraph("2. Explicación de Código Parte a Parte (Con Fragmentos)", h1_style))
    story.append(Paragraph("A continuación tienes los bloques fundamentales de código que debes mostrar y explicar al docente:", body_style))

    # PARTE 1: BASE DE DATOS ROOM
    story.append(Paragraph("Parte A: Base de Datos Local Room SQLite (Offline-First)", h2_style))
    story.append(Paragraph("<b>Archivo:</b> <code>AppDatabase.kt</code> | <b>¿Qué hace?</b> Es el corazón del almacenamiento local. Centraliza las 5 entidades y DAOs de la app usando el patrón Singleton para asegurar que solo exista una instancia abierta en memoria.", body_style))

    code_room = """@Database(
    entities = [
        Persona::class, Usuario::class, DocumentoItem::class,
        AlertaItem::class, RetroalimentacionItem::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun personaDao(): PersonaDAO
    abstract fun usuarioDao(): UsuarioDao
    abstract fun documentoDao(): DocumentoDao
    abstract fun alertaDao(): AlertaDao
    abstract fun retroalimentacionDao(): RetroalimentacionDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java, "personas.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}"""
    t_code1 = Table([[Paragraph(f"<pre>{code_room}</pre>", code_style)]], colWidths=[504])
    t_code1.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 6),
    ]))
    story.append(t_code1)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>¿Cómo explicárselo al profe?</b> <i>'Profesor, aquí usamos la anotación @Database con versión 7. El patrón Singleton con synchronized y @Volatile evita condiciones de carrera (race conditions) entre hilos cuando múltiples pantallas acceden a la base de datos simultáneamente.'</i>", bullet_style))
    story.append(Spacer(1, 10))

    # PARTE 2: API EXTERNA FERIADOS
    story.append(Paragraph("Parte B: Consumo de API Externa (Retrofit + Corrutinas)", h2_style))
    story.append(Paragraph("<b>Archivos:</b> <code>FeriadosApiService.kt</code> y <code>FeriadosScreen.kt</code> | <b>¿Qué hace?</b> Consume la API REST internacional <i>Nager.Date</i> para consultar los feriados oficiales de Chile de forma asíncrona sin bloquear la interfaz de usuario.", body_style))

    code_api = """// 1. Interfaz del endpoint REST
interface FeriadosApiService {
    @GET("PublicHolidays/{anio}/CL")
    suspend fun obtenerFeriados(@Path("anio") anio: Int): List<Feriado>
}

// 2. Cliente Singleton con Retrofit y GsonConverter
object RetrofitClient {
    private const val BASE_URL = "https://date.nager.at/api/v3/"
    val feriadosApi: FeriadosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadosApiService::class.java)
    }
}"""
    t_code2 = Table([[Paragraph(f"<pre>{code_api}</pre>", code_style)]], colWidths=[504])
    t_code2.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 6),
    ]))
    story.append(t_code2)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>¿Cómo explicárselo al profe?</b> <i>'Declaramos la función como suspend para ejecutar la petición HTTP en un hilo secundario con Corrutinas (Dispatchers.IO). Gson deserializa el JSON automáticamente al objeto Feriado y la UI en Jetpack Compose reacciona al estado mostrando los 18 feriados o un indicador de carga.'</i>", bullet_style))
    story.append(Spacer(1, 10))

    # PARTE 3: MICROSERVICIO SPRING BOOT
    story.append(Paragraph("Parte C: Conexión con Microservicio Propio en Spring Boot", h2_style))
    story.append(Paragraph("<b>Archivos:</b> <code>ComunicadosApiService.kt</code> y <code>ComunicadosScreen.kt</code> | <b>¿Qué hace?</b> Permite comunicarse con un backend Spring Boot propio en el puerto 8080 para realizar operaciones CRUD (Listar, Crear y Eliminar comunicados institucionales).", body_style))

    code_spring = """interface ComunicadosApiService {
    @GET("api/comunicados")
    suspend fun listar(): List<Comunicado>

    @POST("api/comunicados")
    suspend fun crear(@Body comunicado: Comunicado): Comunicado

    @DELETE("api/comunicados/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}

object BackendClient {
    // 10.0.2.2 es la IP del localhost de la máquina host desde el emulador Android
    const val DEFAULT_BASE_URL = "http://10.0.2.2:8080/"

    fun crearServicio(baseUrl: String = DEFAULT_BASE_URL): ComunicadosApiService {
        val url = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(url)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(ComunicadosApiService::class.java)
    }
}"""
    t_code3 = Table([[Paragraph(f"<pre>{code_spring}</pre>", code_style)]], colWidths=[504])
    t_code3.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 6),
    ]))
    story.append(t_code3)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>¿Cómo explicárselo al profe?</b> <i>'Usamos la dirección especial 10.0.2.2 porque en Android el emulador tiene su propio loopback. Además, incluimos un botón en la interfaz para configurar la IP en caso de probar en un teléfono físico conectado por Wi-Fi.'</i>", bullet_style))
    story.append(Spacer(1, 10))

    # PARTE 4: PRUEBAS UNITARIAS
    story.append(Paragraph("Parte D: Pruebas Unitarias Locales (JUnit4)", h2_style))
    story.append(Paragraph("<b>Archivo:</b> <code>AsistenteIALogicTest.kt</code> | <b>¿Qué hace?</b> Ejecuta 35 pruebas unitarias rápidas en la máquina de desarrollo (sin necesidad de prender el emulador) comprobando la lógica de negocio y las respuestas del asistente.", body_style))

    code_test = """@Test
fun consultaAlertas_conAlertasPendientes_informaCantidad() {
    val respuesta = AsistenteIALogic.generarRespuesta(
        "tengo alguna alerta pendiente?", contextoDocente
    )
    assertTrue(respuesta.contains("2 alerta(s) sin leer"))
}

@Test
fun consultaDocumentos_docenteTienePermisosDeGestion() {
    val respuesta = AsistenteIALogic.generarRespuesta(
        "como puedo subir una rubrica en pdf?", contextoDocente
    )
    assertTrue(respuesta.contains("Como Docente puedes subir y eliminar documentos"))
}"""
    t_code4 = Table([[Paragraph(f"<pre>{code_test}</pre>", code_style)]], colWidths=[504])
    t_code4.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 6),
    ]))
    story.append(t_code4)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>¿Cómo explicárselo al profe?</b> <i>'Para ejecutar las pruebas en vivo frente al docente, se ejecuta en terminal: <code>./gradlew :app:testDebugUnitTest</code> y le muestras los 35 tests pasando en verde.'</i>", bullet_style))
    story.append(Spacer(1, 10))

    # PARTE 5: APK FIRMADO RELEASE
    story.append(Paragraph("Parte E: Generación y Configuración del APK Firmado (Release)", h2_style))
    story.append(Paragraph("<b>Archivo:</b> <code>app/build.gradle.kts</code> | <b>¿Qué hace?</b> Configura el bloque <code>signingConfigs</code> con un almacén de claves criptográficas (Keystore JKS) para generar un binario release listo para producción.", body_style))

    code_apk = """signingConfigs {
    create("release") {
        storeFile = file("esfocar-release.jks")
        storePassword = "esfocar2026"
        keyAlias = "esfocar"
        keyPassword = "esfocar2026"
    }
}
buildTypes {
    release {
        signingConfig = signingConfigs.getByName("release")
        isMinifyEnabled = false
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
}"""
    t_code5 = Table([[Paragraph(f"<pre>{code_apk}</pre>", code_style)]], colWidths=[504])
    t_code5.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 6),
    ]))
    story.append(t_code5)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>Ubicación del APK generado:</b> <code>app/build/outputs/apk/release/app-release.apk</code> (52.8 MB). Se compila con <code>./gradlew :app:assembleRelease</code>.", bullet_style))
    story.append(Spacer(1, 12))

    # SECCIÓN 3: PREGUNTAS TÍPICAS DEL PROFESOR Y CÓMO RESPONDERLAS
    story.append(Paragraph("3. Preguntas Típicas del Profesor en la Defensa y Respuestas Perfectas", h1_style))

    preguntas = [
        ("¿Por qué usaron Jetpack Compose en lugar de XML tradicionales?",
         "Porque Jetpack Compose es el toolkit moderno declarativo recomendado por Google. Permite gestionar la interfaz como una función del estado (State-driven UI), reduciendo código repetitivo y evitando los errores de sincronización típicos de findViewById."),

        ("¿Qué es Offline-First y cómo lo implementaron?",
         "Offline-First significa que la aplicación es completamente funcional sin internet. Lo logramos almacenando todos los usuarios, documentos policiales y alertas en una base de datos local SQLite mediante la librería Room. La conexión externa (APIs) solo se utiliza para enriquecer datos en segundo plano."),

        ("¿Cómo manejan la seguridad y control de acceso por roles?",
         "Al iniciar sesión, guardamos el usuario activo en SessionManager con SharedPreferences cifrado. En la UI, evaluamos si el rol es 'Docente' o 'Alumno': si es Alumno, la pestaña 'Modo Admin' se oculta y las acciones de subir o eliminar archivos quedan deshabilitadas."),

        ("¿Por qué separaron pruebas unitarias de pruebas instrumentadas?",
         "Las pruebas unitarias (JUnit4) corren en la máquina host (JVM) en milisegundos sin emulador para probar lógica de negocio. Las instrumentadas corren dentro del sistema operativo Android y prueban la base de datos real con SQLite.")
    ]

    for p, r in preguntas:
        q_table = Table([
            [Paragraph(f"<b>❓ Pregunta: {p}</b>", body_bold)],
            [Paragraph(f"<b>💬 Respuesta sugerida:</b> {r}", body_style)]
        ], colWidths=[504])
        q_table.setStyle(TableStyle([
            ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor("#F1F5F9")),
            ('BACKGROUND', (0, 1), (-1, 1), colors.white),
            ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
            ('PADDING', (0, 0), (-1, -1), 6),
        ]))
        story.append(q_table)
        story.append(Spacer(1, 6))

    # Construir documento
    doc.build(story, canvasmaker=NumberedCanvas)
    print(f"PDF generado exitosamente en: {filename}")

if __name__ == "__main__":
    output_path = sys.argv[1] if len(sys.argv) > 1 else "Guia_Examen_App_ESFOCAR.pdf"
    create_guide_pdf(output_path)
