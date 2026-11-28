import sys
import docx
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import nsdecls, qn

def set_cell_background(cell, hex_color):
    shading_elm = parse_xml(f'<w:shd {nsdecls("w")} w:fill="{hex_color}"/>')
    cell._tc.get_or_add_tcPr().append(shading_elm)

def set_cell_margins(cell, top=100, bottom=100, left=150, right=150):
    tcPr = cell._tc.get_or_add_tcPr()
    tcMar = OxmlElement('w:tcMar')
    for m, val in [('top', top), ('bottom', bottom), ('left', left), ('right', right)]:
        node = OxmlElement(f'w:{m}')
        node.set(qn('w:w'), str(val))
        node.set(qn('w:type'), 'dxa')
        tcMar.append(node)
    tcPr.append(tcMar)

def create_study_docx(filename):
    doc = Document()

    # Configuración de márgenes
    sections = doc.sections
    for section in sections:
        section.top_margin = Inches(0.8)
        section.bottom_margin = Inches(0.8)
        section.left_margin = Inches(0.8)
        section.right_margin = Inches(0.8)

    # Colores
    c_verde = RGBColor(0, 81, 44)       # #00512C
    c_oscuro = RGBColor(15, 23, 42)     # #0F172A
    c_azul = RGBColor(30, 58, 138)      # #1E3A8A
    c_dorado = RGBColor(180, 83, 9)     # #B45309

    # TÍTULO PRINCIPAL
    p_title = doc.add_paragraph()
    p_title.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run_title = p_title.add_run("MANUAL DE ESTUDIO Y DEFENSA ANTE EL DOCENTE\nAPLICACIÓN MÓVIL ESFOCAR")
    run_title.font.name = "Arial"
    run_title.font.size = Pt(18)
    run_title.font.bold = True
    run_title.font.color.rgb = c_verde

    p_sub = doc.add_paragraph()
    p_sub.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run_sub = p_sub.add_run("Preparación Integral para Preguntas Aleatorias de Examen (EFT)\nAsignatura: DSY1105 - Desarrollo de Aplicaciones Móviles | Duoc UC")
    run_sub.font.name = "Arial"
    run_sub.font.size = Pt(10.5)
    run_sub.font.color.rgb = RGBColor(71, 85, 105)

    doc.add_paragraph() # Espacio

    # CUADRO DE ADVERTENCIA PARA LA DEFENSA
    t_aviso = doc.add_table(rows=1, cols=1)
    t_aviso.alignment = WD_TABLE_ALIGNMENT.CENTER
    c_aviso = t_aviso.rows[0].cells[0]
    set_cell_background(c_aviso, "FEF3C7")
    set_cell_margins(c_aviso, top=140, bottom=140, left=200, right=200)
    p_av = c_aviso.paragraphs[0]
    r_av1 = p_av.add_run("⚠️ CÓMO TE VA A EVALUAR EL PROFESOR (ESTRATEGIA CLAVE):\n")
    r_av1.font.bold = True
    r_av1.font.size = Pt(10)
    r_av1.font.color.rgb = c_dorado
    r_av2 = p_av.add_run(
        "El profesor te hará DOS preguntas al azar sobre el código o te pedirá mostrar dos funciones en vivo. "
        "La evaluación es individual. Con este documento sabrás responder con seguridad exactamente qué archivo abrir, "
        "qué hace cada línea de código y qué términos técnicos usar (Retrofit, Flow, Corrutinas, Singleton, Room SQLite, Keystore)."
    )
    r_av2.font.size = Pt(9.5)
    r_av2.font.color.rgb = RGBColor(120, 53, 15)

    doc.add_paragraph()

    # ==========================================
    # SECCIÓN 1: LOS 6 PILARES IMPLEMENTADOS
    # ==========================================
    p_h1 = doc.add_paragraph()
    r_h1 = p_h1.add_run("1. Los 6 Componentes Clave que Implementamos")
    r_h1.font.name = "Arial"
    r_h1.font.size = Pt(13)
    r_h1.font.bold = True
    r_h1.font.color.rgb = c_verde

    componentes = [
        ("A. Consumo de API Externa (Feriados Chile)", "FeriadosApiService.kt y FeriadoModel.kt",
         "Consume la API pública Nager.Date mediante Retrofit y Corrutinas. Carga 18 feriados chilenos en tiempo real y categoriza entre Nacionales y Regionales."),
        ("B. Microservicio Propio en Spring Boot", "ComunicadosApiService.kt y ComunicadosScreen.kt",
         "Conexión HTTP cliente-servidor en el puerto 8080 para realizar el CRUD completo de comunicados institucionales. Usa la IP 10.0.2.2 para comunicarse desde el emulador Android."),
        ("C. Base de Datos Room SQLite v7 (Offline-First)", "AppDatabase.kt, AlertaItem, RetroalimentacionItem",
         "Persistencia local estructurada de Usuarios, Documentos policiales en BLOB (PDF/Word), Alertas y Calificaciones en escala chilena (1.0 a 7.0)."),
        ("D. Asistente Académico Inteligente", "AsistenteIALogic.kt y AsistenteIAScreen.kt",
         "Motor en memoria que procesa consultas en lenguaje natural y genera respuestas contextuales dependiendo de si el usuario es Docente o Alumno."),
        ("E. 35 Pruebas Unitarias Automatizadas", "AsistenteIALogicTest.kt (app/src/test/...)",
         "Pruebas unitarias locales ejecutadas en milisegundos con JUnit4 sobre la JVM sin requerir emulador. Comprueba 100% las reglas de negocio."),
        ("F. Generación de APK Firmado (Release)", "app/build.gradle.kts y esfocar-release.jks",
         "Configuración en signingConfigs con certificado Keystore para generar app-release.apk (52.8 MB) listo para instalar.")
    ]

    for titulo, archivos, desc in componentes:
        p_c = doc.add_paragraph()
        r_ct = p_c.add_run(f"• {titulo}\n")
        r_ct.font.bold = True
        r_ct.font.size = Pt(10)
        r_ct.font.color.rgb = c_azul

        r_ca = p_c.add_run(f"  Archivos: {archivos}\n")
        r_ca.font.bold = True
        r_ca.font.size = Pt(9)
        r_ca.font.color.rgb = RGBColor(51, 65, 85)

        r_cd = p_c.add_run(f"  {desc}")
        r_cd.font.size = Pt(9)

    doc.add_paragraph()

    # ==========================================
    # SECCIÓN 2: CÓDIGO PARTE A PARTE Y EXPLICACIÓN
    # ==========================================
    p_h2 = doc.add_paragraph()
    r_h2 = p_h2.add_run("2. Código Parte a Parte: Qué Mostrar y Qué Explicar")
    r_h2.font.name = "Arial"
    r_h2.font.size = Pt(13)
    r_h2.font.bold = True
    r_h2.font.color.rgb = c_verde

    codigos = [
        {
            "num": "Módulo 1",
            "tema": "Consumo de API Externa (Retrofit + Corrutinas)",
            "archivo": "app/src/main/java/com/fabiancg/persistenciaroomsqlite/api/FeriadosApiService.kt",
            "codigo": """// 1. Interfaz del Endpoint REST con función suspendida
interface FeriadosApiService {
    @GET("PublicHolidays/{anio}/CL")
    suspend fun obtenerFeriados(@Path("anio") anio: Int): List<Feriado>
}

// 2. Cliente Singleton con Retrofit
object RetrofitClient {
    private const val BASE_URL = "https://date.nager.at/api/v3/"
    val feriadosApi: FeriadosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadosApiService::class.java)
    }
}""",
            "explicacion": "El modelo Feriado utiliza @SerializedName para desacoplar el JSON de Kotlin. La función suspend fun obtenerFeriados corre en segundo plano en el hilo IO mediante Corrutinas para no congelar la pantalla. Gson deserializa el JSON en objetos Kotlin y Jetpack Compose actualiza la interfaz automáticamente."
        },
        {
            "num": "Módulo 2",
            "tema": "Microservicio Propio en Spring Boot (CRUD)",
            "archivo": "app/src/main/java/com/fabiancg/persistenciaroomsqlite/api/ComunicadosApiService.kt",
            "codigo": """interface ComunicadosApiService {
    @GET("api/comunicados")
    suspend fun listar(): List<Comunicado>

    @POST("api/comunicados")
    suspend fun crear(@Body comunicado: Comunicado): Comunicado

    @DELETE("api/comunicados/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}

object BackendClient {
    // 10.0.2.2 es el localhost del host desde el emulador Android
    const val DEFAULT_BASE_URL = "http://10.0.2.2:8080/"

    fun crearServicio(baseUrl: String = DEFAULT_BASE_URL): ComunicadosApiService {
        val url = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(url)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ComunicadosApiService::class.java)
    }
}""",
            "explicacion": "En Android, el emulador corre en su propia máquina virtual; por eso 127.0.0.1 apunta al celular y 10.0.2.2 apunta a tu PC donde corre Spring Boot en el puerto 8080. Si se prueba en un teléfono físico por Wi-Fi, la app tiene un botón para cambiar la URL a la IP de la computadora."
        },
        {
            "num": "Módulo 3",
            "tema": "Base de Datos Room SQLite v7 (Offline-First)",
            "archivo": "app/src/main/java/com/fabiancg/persistenciaroomsqlite/AppDatabase.kt",
            "codigo": """@Database(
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
}""",
            "explicacion": "Usamos la versión 7 con 5 entidades. El patrón Singleton con synchronized y @Volatile asegura que solo exista una instancia de SQLite abierta, evitando race conditions entre hilos. Los DAOs retornan Flow para que Compose observe cambios en tiempo real."
        },
        {
            "num": "Módulo 4",
            "tema": "Asistente Virtual Inteligente (Procesamiento en Memoria)",
            "archivo": "app/src/main/java/com/fabiancg/persistenciaroomsqlite/logic/AsistenteIALogic.kt",
            "codigo": """data class ContextoAsistente(
    val nombreUsuario: String = "Usuario",
    val rolUsuario: String = "Alumno",
    val totalDocumentos: Int = 0,
    val alertasSinLeer: Int = 0,
    val totalRetroalimentaciones: Int = 0,
    val ultimoDocumento: String? = null,
    val ultimaEvaluacion: String? = null
)

object AsistenteIALogic {
    fun generarRespuesta(consulta: String, ctx: ContextoAsistente): String {
        val texto = consulta.trim().lowercase()
        return when {
            contieneAlguno(texto, "alerta", "aviso") ->
                "Tienes ${ctx.alertasSinLeer} alerta(s) sin leer en la campana superior."
            contieneAlguno(texto, "documento", "rubrica") ->
                "Hay ${ctx.totalDocumentos} documentos guardados. Como ${ctx.rolUsuario} puedes..."
            else -> "Soy tu asistente ESFOCAR. Preguntame sobre rubricas, alertas o notas."
        }
    }
}""",
            "explicacion": "El asistente no es una respuesta fija: recibe el contexto dinámico desde Room (nombre, rol, alertas sin leer y evaluaciones) y personaliza las respuestas según si quien consulta es Alumno o Docente."
        },
        {
            "num": "Módulo 5",
            "tema": "Pruebas Unitarias Automatizadas (35 Tests en JVM)",
            "archivo": "app/src/test/java/com/fabiancg/persistenciaroomsqlite/AsistenteIALogicTest.kt",
            "codigo": """class AsistenteIALogicTest {
    @Test
    fun consultaAlertas_conAlertasPendientes_informaCantidad() {
        val respuesta = AsistenteIALogic.generarRespuesta("tengo alertas?", contextoDocente)
        assertTrue(respuesta.contains("2 alerta(s) sin leer"))
    }

    @Test
    fun consultaDocumentos_docenteTienePermisosDeGestion() {
        val respuesta = AsistenteIALogic.generarRespuesta("como subo una rubrica?", contextoDocente)
        assertTrue(respuesta.contains("Como Docente puedes subir y eliminar documentos"))
    }

    @Test
    fun modeloUsuario_valoresPorDefectoCorrectos() {
        val usuario = Usuario(rut = "12345678-9", nombre = "Prueba", email = "p@esfocar.cl", contrasena = "123", fechaRegistro = "2026-11-27")
        assertEquals("Alumno", usuario.rol)
        assertEquals("Aspirante a Carabinero", usuario.escalafon)
    }
}""",
            "explicacion": "Corren en la computadora (JVM) en milisegundos con JUnit4 sin necesidad de emulador. Verifican que la lógica de roles, alertas y modelos funcione 100% antes de compilar. Se ejecutan con: .\\gradlew.bat :app:testDebugUnitTest."
        },
        {
            "num": "Módulo 6",
            "tema": "Generación de APK Firmado en Modo Release",
            "archivo": "app/build.gradle.kts",
            "codigo": """android {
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
}""",
            "explicacion": "El bloque signingConfigs vincula el certificado digital esfocar-release.jks para firmar criptográficamente el binario de producción. El comando .\\gradlew.bat :app:assembleRelease genera el archivo app-release.apk (52.8 MB) listo para tiendas o distribución."
        }
    ]

    for item in codigos:
        p_t = doc.add_paragraph()
        r_t1 = p_t.add_run(f"{item['num']}: {item['tema']}\n")
        r_t1.font.bold = True
        r_t1.font.size = Pt(11)
        r_t1.font.color.rgb = c_verde
        r_t2 = p_t.add_run(f"Archivo: {item['archivo']}")
        r_t2.font.italic = True
        r_t2.font.size = Pt(8.5)
        r_t2.font.color.rgb = RGBColor(100, 116, 139)

        # Tabla con código
        t_c = doc.add_table(rows=1, cols=1)
        t_c.alignment = WD_TABLE_ALIGNMENT.CENTER
        c_c = t_c.rows[0].cells[0]
        set_cell_background(c_c, "F1F5F9")
        set_cell_margins(c_c, top=80, bottom=80, left=120, right=120)
        p_cod = c_c.paragraphs[0]
        r_cod = p_cod.add_run(item['codigo'])
        r_cod.font.name = "Courier New"
        r_cod.font.size = Pt(8)
        r_cod.font.color.rgb = RGBColor(15, 23, 42)

        # Explicación para el profe
        p_exp = doc.add_paragraph()
        r_e1 = p_exp.add_run("💬 Explicación al Docente: ")
        r_e1.font.bold = True
        r_e1.font.size = Pt(9)
        r_e1.font.color.rgb = c_azul
        r_e2 = p_exp.add_run(f"\"{item['explicacion']}\"")
        r_e2.font.italic = True
        r_e2.font.size = Pt(9)

        doc.add_paragraph() # Espacio

    # ==========================================
    # SECCIÓN 3: BANCO DE PREGUNTAS ALEATORIAS DEL PROFESOR
    # ==========================================
    p_h3 = doc.add_paragraph()
    r_h3 = p_h3.add_run("3. Banco de Preguntas Aleatorias de Examen (Con Respuestas Exactas)")
    r_h3.font.name = "Arial"
    r_h3.font.size = Pt(13)
    r_h3.font.bold = True
    r_h3.font.color.rgb = c_verde

    preguntas_banco = [
        ("Pregunta 1: '¿Qué es Offline-First y cómo se garantiza en esta aplicación?'",
         "Offline-First significa que la base de datos local SQLite (mediante la librería Room) es la fuente única de verdad. La aplicación funciona con todas sus funciones de usuarios, rúbricas y alertas sin necesidad de conexión a internet. Las APIs externas (Feriados o Spring Boot) solo enriquecen la experiencia cuando hay red disponible."),

        ("Pregunta 2: '¿Por qué usaron Retrofit con funciones suspend en lugar de llamadas síncronas o AsyncTask?'",
         "AsyncTask está oficialmente deprecado por Google. Retrofit con Corrutinas (suspend fun) permite ejecutar peticiones HTTP en el despachador de hilos IO (Dispatchers.IO) en segundo plano sin congelar la interfaz de usuario (Main Thread), y se cancela automáticamente si la pantalla se destruye, evitando fugas de memoria."),

        ("Pregunta 3: '¿Cuál es la diferencia entre las pruebas unitarias y las pruebas instrumentadas en tu proyecto?'",
         "Las pruebas unitarias (AsistenteIALogicTest) corren sobre la máquina de desarrollo (JVM) en milisegundos sin emulador para validar algoritmos y modelos de datos. Las pruebas instrumentadas (UsuarioDaoInstrumentedTest) corren dentro del emulador Android para comprobar que las consultas SQL reales interactúen correctamente con el motor SQLite del sistema operativo."),

        ("Pregunta 4: '¿Por qué la dirección del microservicio Spring Boot es 10.0.2.2 y no localhost?'",
         "Porque en Android el emulador corre en su propia máquina virtual donde 127.0.0.1 apunta al propio emulador. La IP virtual 10.0.2.2 es un alias provisto por el SDK de Android que redirige el tráfico hacia el localhost de la máquina anfitriona (Windows) donde corre Spring Boot en el puerto 8080."),

        ("Pregunta 5: '¿Qué ventajas aporta Jetpack Compose y Material 3 frente al sistema antiguo de XML?'",
         "Jetpack Compose es declarativo: la interfaz se redibuja de manera reactiva en función del estado (mutableStateOf), eliminando findViewById y los errores de sincronización de vistas. Material 3 incorpora componentes modernos como NavigationBar, PrimaryTabRow y tarjetas elevadas con la paleta de colores institucional de Carabineros."),

        ("Pregunta 6: '¿Para qué sirve el archivo esfocar-release.jks y qué diferencia hay entre APK Debug y APK Release?'",
         "El archivo .jks es un almacén de claves criptográficas (Keystore) que firma digitalmente la aplicación garantizando la identidad del desarrollador. El APK Debug usa una firma genérica de pruebas; el APK Release está firmado con nuestro Keystore oficial en signingConfigs, optimizado para rendimiento y listo para distribución institucional.")
    ]

    for p, r in preguntas_banco:
        t_q = doc.add_table(rows=2, cols=1)
        t_q.alignment = WD_TABLE_ALIGNMENT.CENTER

        # Celda Pregunta
        c_q = t_q.rows[0].cells[0]
        set_cell_background(c_q, "E2E8F0")
        set_cell_margins(c_q, top=60, bottom=60, left=120, right=120)
        p_q = c_q.paragraphs[0]
        r_qp = p_q.add_run(f"❓ {p}")
        r_qp.font.bold = True
        r_qp.font.size = Pt(9.5)
        r_qp.font.color.rgb = c_oscuro

        # Celda Respuesta
        c_r = t_q.rows[1].cells[0]
        set_cell_background(c_r, "FFFFFF")
        set_cell_margins(c_r, top=80, bottom=80, left=120, right=120)
        p_r = c_r.paragraphs[0]
        r_rp1 = p_r.add_run("💬 Tu Respuesta Ideal: ")
        r_rp1.font.bold = True
        r_rp1.font.size = Pt(9)
        r_rp1.font.color.rgb = c_verde
        r_rp2 = p_r.add_run(r)
        r_rp2.font.size = Pt(9)
        r_rp2.font.color.rgb = c_oscuro

        doc.add_paragraph() # Espacio entre preguntas

    # ==========================================
    # SECCIÓN 4: COMANDOS RÁPIDOS EN VIVO
    # ==========================================
    p_h4 = doc.add_paragraph()
    r_h4 = p_h4.add_run("4. Comandos de Terminal para Demostrar en Vivo al Docente")
    r_h4.font.name = "Arial"
    r_h4.font.size = Pt(13)
    r_h4.font.bold = True
    r_h4.font.color.rgb = c_verde

    comandos = [
        ("Ejecutar y mostrar las 35 pruebas unitarias en verde:", ".\\gradlew.bat :app:testDebugUnitTest"),
        ("Compilar el APK firmado en modo Release:", ".\\gradlew.bat :app:assembleRelease"),
        ("Ruta física del APK Release generado:", "app/build/outputs/apk/release/app-release.apk (52.8 MB)")
    ]

    for desc, cmd in comandos:
        p_cmd = doc.add_paragraph()
        r_cd1 = p_cmd.add_run(f"• {desc}\n")
        r_cd1.font.size = Pt(9)
        r_cd2 = p_cmd.add_run(f"   {cmd}")
        r_cd2.font.name = "Courier New"
        r_cd2.font.bold = True
        r_cd2.font.size = Pt(9.5)
        r_cd2.font.color.rgb = c_azul

    doc.save(filename)
    print(f"Documento Word (.docx) generado con éxito en: {filename}")

if __name__ == "__main__":
    out_name = sys.argv[1] if len(sys.argv) > 1 else "Guia_Estudio_Defensa_ESFOCAR.docx"
    create_study_docx(out_name)
