import sys
from reportlab.lib import colors
from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak, HRFlowable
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

    def draw_page_decorations(self, page_count):
        self.saveState()
        self.setFont("Helvetica", 8)
        self.setFillColor(colors.HexColor("#4A5568"))

        # Header (desde la página 2 en adelante)
        if self._pageNumber > 1:
            self.drawString(54, 750, "ESFOCAR - App Móvil Académica | Dossier de Funcionalidades Nuevas")
            self.setStrokeColor(colors.HexColor("#CBD5E1"))
            self.setLineWidth(0.5)
            self.line(54, 742, 558, 742)

        # Footer en todas las páginas
        footer_text = f"Página {self._pageNumber} de {page_count}"
        self.drawRightString(558, 36, footer_text)
        self.drawString(54, 36, "Duoc UC - DSY1105 Desarrollo de Aplicaciones Móviles | Examen Final (EFT)")
        self.setStrokeColor(colors.HexColor("#CBD5E1"))
        self.setLineWidth(0.5)
        self.line(54, 48, 558, 48)

        self.restoreState()

def create_new_features_pdf(filename):
    doc = SimpleDocTemplate(
        filename,
        pagesize=letter,
        leftMargin=54,
        rightMargin=54,
        topMargin=54,
        bottomMargin=54
    )

    styles = getSampleStyleSheet()

    # Paleta de colores institucional
    c_verde_policial = colors.HexColor("#00512C")   # Verde ESFOCAR
    c_verde_fondo = colors.HexColor("#E8F5E9")
    c_texto_oscuro = colors.HexColor("#0F172A")
    c_subtexto = colors.HexColor("#475569")
    c_borde = colors.HexColor("#CBD5E1")
    c_fondo_codigo = colors.HexColor("#F8FAFC")
    c_azul_acento = colors.HexColor("#1D4ED8")
    c_amarillo_fondo = colors.HexColor("#FEF3C7")
    c_amarillo_borde = colors.HexColor("#D97706")

    # Estilos tipográficos
    title_style = ParagraphStyle(
        'DocTitle',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=18,
        leading=22,
        textColor=c_verde_policial,
        alignment=1, # Centrado
        spaceAfter=4
    )

    subtitle_style = ParagraphStyle(
        'DocSubtitle',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=10,
        leading=14,
        textColor=c_subtexto,
        alignment=1,
        spaceAfter=12
    )

    h1_style = ParagraphStyle(
        'H1',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=12,
        leading=16,
        textColor=c_verde_policial,
        spaceBefore=10,
        spaceAfter=4,
        keepWithNext=True
    )

    h2_style = ParagraphStyle(
        'H2',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=10.5,
        leading=14,
        textColor=c_azul_acento,
        spaceBefore=6,
        spaceAfter=3,
        keepWithNext=True
    )

    body_style = ParagraphStyle(
        'Body',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8.5,
        leading=12,
        textColor=c_texto_oscuro,
        spaceAfter=4
    )

    body_bold = ParagraphStyle(
        'BodyBold',
        parent=body_style,
        fontName='Helvetica-Bold'
    )

    code_style = ParagraphStyle(
        'CodeSnippet',
        parent=styles['Normal'],
        fontName='Courier',
        fontSize=7.2,
        leading=9.5,
        textColor=colors.HexColor("#0F172A")
    )

    callout_style = ParagraphStyle(
        'CalloutText',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8.5,
        leading=12,
        textColor=colors.HexColor("#1E293B")
    )

    story = []

    # ENCABEZADO PRINCIPAL
    story.append(Paragraph("DOSSIER TÉCNICO DE NOVEDADES Y FUNCIONALIDADES IMPLEMENTADAS", title_style))
    story.append(Paragraph("<b>Proyecto:</b> Escuela de Formación de Carabineros (ESFOCAR) | <b>Asignatura:</b> DSY1105 - Duoc UC<br/><b>Tecnologías:</b> Kotlin, Jetpack Compose, Material 3, Room SQLite (v7), Retrofit, Spring Boot, JUnit4", subtitle_style))
    story.append(HRFlowable(width="100%", thickness=1.5, color=c_verde_policial, spaceAfter=8))

    # RESUMEN DE NOVEDADES
    story.append(Paragraph("1. Resumen de Todo lo Nuevo Incorporado", h1_style))
    story.append(Paragraph("Este informe detalla las 6 incorporaciones arquitectónicas que completan los requerimientos del Examen Final (EFT):", body_style))

    resumen_data = [
        [Paragraph("<b>Componente Nuevo</b>", body_bold), Paragraph("<b>Archivos Involucrados</b>", body_bold), Paragraph("<b>Propósito y Aporte al Proyecto</b>", body_bold)],
        [
            Paragraph("<b>1. Consumo API Feriados</b>", body_style),
            Paragraph("<code>FeriadosApiService.kt</code><br/><code>FeriadoModel.kt</code><br/><code>FeriadosScreen.kt</code>", body_style),
            Paragraph("Consume la API REST <i>Nager.Date</i> con Retrofit y Corrutinas para obtener los feriados de Chile en tiempo real de forma asíncrona.", body_style)
        ],
        [
            Paragraph("<b>2. Microservicio Spring Boot</b>", body_style),
            Paragraph("<code>ComunicadosApiService.kt</code><br/><code>ComunicadoModel.kt</code><br/><code>ComunicadosScreen.kt</code>", body_style),
            Paragraph("Permite comunicar la app con un backend Spring Boot (puerto 8080) para el CRUD completo de comunicados institucionales.", body_style)
        ],
        [
            Paragraph("<b>3. Alertas y Retroalimentación</b>", body_style),
            Paragraph("<code>AlertaItem.kt</code> / <code>AlertaDao.kt</code><br/><code>RetroalimentacionItem.kt</code><br/><code>AlertasScreen.kt</code>", body_style),
            Paragraph("Tablas en Room SQLite para avisos de evaluaciones y retroalimentación académica según la escala de 1.0 a 7.0.", body_style)
        ],
        [
            Paragraph("<b>4. Asistente Académico IA</b>", body_style),
            Paragraph("<code>AsistenteIALogic.kt</code><br/><code>AsistenteIAScreen.kt</code>", body_style),
            Paragraph("Motor de procesamiento de lenguaje natural en memoria que analiza el contexto de usuario (rol, alertas y notas) y responde consultas.", body_style)
        ],
        [
            Paragraph("<b>5. 35 Pruebas Unitarias</b>", body_style),
            Paragraph("<code>AsistenteIALogicTest.kt</code><br/><code>app/src/test/...</code>", body_style),
            Paragraph("Batería de 35 pruebas automatizadas ejecutadas en la JVM con JUnit4 sin emulador (100% pasando en verde).", body_style)
        ],
        [
            Paragraph("<b>6. APK Firmado Release</b>", body_style),
            Paragraph("<code>app/build.gradle.kts</code><br/><code>esfocar-release.jks</code>", body_style),
            Paragraph("Configuración criptográfica oficial para generar el APK Release final (52.8 MB) listo para distribución.", body_style)
        ]
    ]

    t_res = Table(resumen_data, colWidths=[110, 150, 244])
    t_res.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, 0), c_verde_fondo),
        ('GRID', (0, 0), (-1, -1), 0.5, c_borde),
        ('VALIGN', (0, 0), (-1, -1), 'TOP'),
        ('BOTTOMPADDING', (0, 0), (-1, -1), 4),
        ('TOPPADDING', (0, 0), (-1, -1), 4),
    ]))
    story.append(t_res)
    story.append(Spacer(1, 10))

    # SECCIÓN 2: DETALLE CÓDIGO POR CÓDIGO
    story.append(Paragraph("2. Explicación Técnica y Código de las Nuevas Implementaciones", h1_style))

    # 1. API FERIADOS
    story.append(Paragraph("A. Módulo de API Externa (Feriados Nacionales)", h2_style))
    story.append(Paragraph("<b>Problema resuelto:</b> La antigua API gubernamental quedó fuera de servicio. Se migró a la API de alta disponibilidad <b>Nager.Date</b> con soporte chileno.", body_style))

    c_api_code = """// Modelo de datos seguro contra nulos (Null-Safety Gson)
data class Feriado(
    @SerializedName("date") val fecha: String? = null,
    @SerializedName("localName") val nombre: String? = null,
    @SerializedName("name") val nombreIngles: String? = null,
    @SerializedName("global") val esNacional: Boolean? = true
) {
    val fechaSegura: String get() = fecha ?: ""
    val nombreSeguro: String get() = nombre ?: nombreIngles ?: "Feriado Oficial"
    val tipo: String get() = if (esNacional != false) "Nacional" else "Regional"
}

// Interfaz Retrofit con función suspendida para Corrutinas
interface FeriadosApiService {
    @GET("PublicHolidays/{anio}/CL")
    suspend fun obtenerFeriados(@Path("anio") anio: Int): List<Feriado>
}"""
    t_c1 = Table([[Paragraph(f"<pre>{c_api_code}</pre>", code_style)]], colWidths=[504])
    t_c1.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 5),
    ]))
    story.append(t_c1)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>¿Cómo explicárselo al profesor?</b><br/><i>'Profesor, definimos el modelo con @SerializedName para desacoplar el JSON de Kotlin. La función suspend fun corre en segundo plano mediante Retrofit y Corrutinas, evitando bloquear el hilo principal (UI Thread). Al retornar, Jetpack Compose actualiza la lista automáticamente con un LazyColumn.'</i>", callout_style))
    story.append(Spacer(1, 8))

    # 2. MICROSERVICIO SPRING BOOT
    story.append(Paragraph("B. Integración con Microservicio Spring Boot", h2_style))
    story.append(Paragraph("<b>Arquitectura:</b> Conexión cliente-servidor REST hacia un microservicio propio en Spring Boot en el puerto 8080 con manejo de IP host para emulador y dispositivos físicos.", body_style))

    c_spring_code = """interface ComunicadosApiService {
    @GET("api/comunicados")
    suspend fun listar(): List<Comunicado>

    @POST("api/comunicados")
    suspend fun crear(@Body comunicado: Comunicado): Comunicado

    @DELETE("api/comunicados/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}

object BackendClient {
    // 10.0.2.2 es la dirección IP alias para acceder al localhost de Windows desde el emulador Android
    const val DEFAULT_BASE_URL = "http://10.0.2.2:8080/"

    fun crearServicio(baseUrl: String = DEFAULT_BASE_URL): ComunicadosApiService {
        val url = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(url)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ComunicadosApiService::class.java)
    }
}"""
    t_c2 = Table([[Paragraph(f"<pre>{c_spring_code}</pre>", code_style)]], colWidths=[504])
    t_c2.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 5),
    ]))
    story.append(t_c2)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>¿Cómo explicárselo al profesor?</b><br/><i>'Profesor, en Android el emulador tiene su propio espacio de red, por lo que 127.0.0.1 apunta al propio teléfono; para llegar al servidor Spring Boot en la PC se usa 10.0.2.2. Además, agregamos un diálogo en la interfaz para poder cambiar la IP si probamos con un celular físico por Wi-Fi.'</i>", callout_style))
    story.append(Spacer(1, 8))

    # 3. BASE DE DATOS ROOM v7 CON ALERTAS Y RETROALIMENTACIÓN
    story.append(Paragraph("C. Expansión de Room SQLite (Versión 7)", h2_style))
    story.append(Paragraph("<b>Nuevas Entidades:</b> Se incorporaron las tablas <code>AlertaItem</code> y <code>RetroalimentacionItem</code>, permitiendo almacenar calificaciones policiales y notificaciones internas de forma 100% Offline.", body_style))

    c_room_code = """@Database(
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
    ...
}"""
    t_c3 = Table([[Paragraph(f"<pre>{c_room_code}</pre>", code_style)]], colWidths=[504])
    t_c3.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 5),
    ]))
    story.append(t_c3)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>¿Cómo explicárselo al profesor?</b><br/><i>'Profesor, subimos la base de datos a la versión 7 para soportar Alertas y Retroalimentaciones. Usamos DAOs con retorno de Flow para que la interfaz se redibuje automáticamente ante cualquier inserción o cambio sin tener que recargar manualmente.'</i>", callout_style))
    story.append(Spacer(1, 8))

    # 4. ASISTENTE VIRTUAL IA
    story.append(Paragraph("D. Asistente Académico Inteligente (Lógica en Memoria)", h2_style))
    story.append(Paragraph("<b>Motor:</b> <code>AsistenteIALogic.kt</code> procesa preguntas en lenguaje natural y analiza el contexto dinámico del usuario activo para generar respuestas precisas.", body_style))

    c_ia_code = """data class ContextoAsistente(
    val nombreUsuario: String, val rolUsuario: String,
    val totalDocumentos: Int, val alertasSinLeer: Int,
    val totalRetroalimentaciones: Int, val ultimoDocumento: String?,
    val ultimaEvaluacion: String?
)

object AsistenteIALogic {
    fun generarRespuesta(consulta: String, ctx: ContextoAsistente): String {
        val texto = consulta.trim().lowercase()
        return when {
            contieneAlguno(texto, "alerta", "aviso") ->
                "Tienes ${ctx.alertasSinLeer} alerta(s) sin leer en la campana superior."
            contieneAlguno(texto, "documento", "rubrica") ->
                "Hay ${ctx.totalDocumentos} documentos guardados. Como ${ctx.rolUsuario} puedes..."
            else -> "Soy tu asistente ESFOCAR. Pregúntame sobre notas, alertas o feriados."
        }
    }
}"""
    t_c4 = Table([[Paragraph(f"<pre>{c_ia_code}</pre>", code_style)]], colWidths=[504])
    t_c4.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 5),
    ]))
    story.append(t_c4)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>¿Cómo explicárselo al profesor?</b><br/><i>'El asistente no es solo un chat estático: extrae en tiempo real el contexto de la base de datos Room (nombre del alumno, documentos cargados, alertas pendientes) y responde adaptándose a si el usuario es Docente o Alumno.'</i>", callout_style))
    story.append(Spacer(1, 8))

    # 5. PRUEBAS UNITARIAS (JUNIT 4)
    story.append(Paragraph("E. Batería de 35 Pruebas Unitarias Automatizadas", h2_style))
    story.append(Paragraph("<b>Archivo:</b> <code>AsistenteIALogicTest.kt</code> | Valida que la lógica de negocio y permisos por rol funcionen sin margen de error.", body_style))

    c_unit_code = """@Test
fun consultaDocumentos_docenteTienePermisosDeGestion() {
    val respuesta = AsistenteIALogic.generarRespuesta("como puedo subir una rubrica?", contextoDocente)
    assertTrue(respuesta.contains("Como Docente puedes subir y eliminar documentos"))
}

@Test
fun consultaAlertas_conAlertasPendientes_informaCantidad() {
    val respuesta = AsistenteIALogic.generarRespuesta("tengo alertas?", contextoDocente)
    assertTrue(respuesta.contains("2 alerta(s) sin leer"))
}"""
    t_c5 = Table([[Paragraph(f"<pre>{c_unit_code}</pre>", code_style)]], colWidths=[504])
    t_c5.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 5),
    ]))
    story.append(t_c5)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>Comando para ejecutar en vivo ante el docente:</b> <code>.\\gradlew.bat :app:testDebugUnitTest</code> (35 passed, 0 failed).", callout_style))
    story.append(Spacer(1, 8))

    # 6. APK RELEASE FIRMADO
    story.append(Paragraph("F. Generación de APK Firmado en Modo Release", h2_style))
    story.append(Paragraph("<b>Configuración Gradle:</b> Se configuró el Keystore <code>esfocar-release.jks</code> en <code>signingConfigs</code> para generar el binario compilado de producción.", body_style))

    c_rel_code = """android {
    signingConfigs {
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
    }
}"""
    t_c6 = Table([[Paragraph(f"<pre>{c_rel_code}</pre>", code_style)]], colWidths=[504])
    t_c6.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), c_fondo_codigo),
        ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
        ('PADDING', (0, 0), (-1, -1), 5),
    ]))
    story.append(t_c6)
    story.append(Spacer(1, 4))
    story.append(Paragraph("<b>Comando de generación:</b> <code>.\\gradlew.bat :app:assembleRelease</code><br/><b>Archivo generado:</b> <code>app/build/outputs/apk/release/app-release.apk</code> (52.8 MB).", callout_style))
    story.append(Spacer(1, 10))

    # SECCIÓN 3: PREGUNTAS TÍPICAS DEL PROFESOR
    story.append(Paragraph("3. Preguntas de Examen que Hará el Docente y Cómo Defenderlas", h1_style))

    faq_data = [
        ("1. ¿Qué diferencia hay entre una prueba unitaria y una instrumentada en este proyecto?",
         "Las pruebas unitarias (AsistenteIALogicTest) corren sobre la JVM de la computadora en milisegundos sin emulador para probar algoritmos y validaciones. Las instrumentadas (UsuarioDaoInstrumentedTest) corren dentro del emulador Android para probar transacciones reales en SQLite con el motor de Android."),
        ("2. ¿Por qué usamos Retrofit con Corrutinas en vez de AsyncTask o llamadas síncronas?",
         "AsyncTask está deprecado en Android moderno. Retrofit con funciones 'suspend' permite ejecutar llamadas asíncronas de red de manera reactiva y limpia, cancelando las peticiones si el usuario sale de la pantalla sin bloquear la interfaz."),
        ("3. ¿Cómo garantizan que la app funcione si se cae el servidor o no hay internet?",
         "Mediante la arquitectura Offline-First: la aplicación utiliza Room SQLite como fuente única de verdad para usuarios, rúbricas y alertas. Si no hay internet, la app sigue funcionando al 100% y solo las consultas a endpoints externos muestran un mensaje de error amigable sin crashear.")
    ]

    for p, r in faq_data:
        t_faq = Table([
            [Paragraph(f"<b>❓ {p}</b>", body_bold)],
            [Paragraph(f"<b>💬 Defensa recomendada:</b> {r}", body_style)]
        ], colWidths=[504])
        t_faq.setStyle(TableStyle([
            ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor("#F1F5F9")),
            ('BACKGROUND', (0, 1), (-1, 1), colors.white),
            ('BOX', (0, 0), (-1, -1), 0.5, c_borde),
            ('PADDING', (0, 0), (-1, -1), 5),
        ]))
        story.append(t_faq)
        story.append(Spacer(1, 4))

    # Construir documento PDF
    doc.build(story, canvasmaker=NumberedCanvas)
    print(f"PDF generado exitosamente en: {filename}")

if __name__ == "__main__":
    out_file = sys.argv[1] if len(sys.argv) > 1 else "Dossier_Novedades_ESFOCAR.pdf"
    create_new_features_pdf(out_file)
