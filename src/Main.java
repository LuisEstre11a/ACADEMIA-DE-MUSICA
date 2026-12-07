import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * Sistema de Cotización e Inscripciones - Academia de Música "Casa del Acorde"
 *
 * Proyecto Final de Programación Estructurada (Java - Consola).
 * Implementado bajo programación estructurada:
 * - Constantes y catálogos con arreglos unidimensionales y matriz 2D.
 * - Arreglos paralelos para almacenar múltiples inscripciones (sin POO ni colecciones).
 * - Funciones modulares con parámetros, retorno y recursividad.
 * - Validaciones de entrada con manejo de excepciones (try/catch/finally y throw).
 * - Búsqueda (secuencial/recursiva y binaria) y ordenamiento sincronizado.
 * - Persistencia en archivos de texto plano (BufferedReader y PrintWriter).
 */
public class Main {

    // =========================================================================
    // 1. CONSTANTES Y CATÁLOGOS DEL SISTEMA (Módulo Producto / Servicio)
    // =========================================================================
    static final String NOMBRE_APP = "ACADEMIAPP";
    static final String  NOMBRE_ACADEMIA = "CASA DEL ACORDE";

    static final double CUOTA_INSCRIPCION = 450.00;
    static final double RENTA_MENSUAL = 300.00;
    static final double DESC_HERMANO = 0.15;
    static final double DESC_TRIMESTRE = 0.10;
    static final int MAX_INSCRIPCIONES = 50;
    static final int EDAD_MINIMA = 4;
    static final int EDAD_MAXIMA = 90;

    static final String ARCHIVO_INSCRIPCIONES = "inscripciones.txt";
    static final String ARCHIVO_REPORTE = "reporte_casa_del_acorde.txt";

    // Scanner global para lectura desde teclado (no se cierra durante la ejecución)
    static Scanner sc = new Scanner(System.in);

    // --- Familias de instrumentos (4 familias, índices 0..3) ---
    static final String[] nombreFamilia = {
        "Guitarras y Cuerdas",
        "Piano y Teclados",
        "Bateria y Percusion",
        "Canto"
    };
    static final int[] familiaInicio = { 0, 4, 7, 10 }; // primer índice de curso por familia
    static final int[] familiaFin    = { 3, 6, 9, 12 }; // último índice de curso por familia

    // --- Cursos (13 especialidades, índices 0..12) ---
    static final String[] nombreCurso = {
        "Guitarra Acustica",
        "Guitarra Electrica",
        "Guitarra Clasica",
        "Bajo Electrico",
        "Piano Clasico (Acustico)",
        "Piano Moderno / Jazz",
        "Teclado Sintetizador",
        "Bateria Acustica (Rock / Pop)",
        "Bateria Electrica",
        "Percusion Latina (Congas y Timbales)",
        "Canto Popular / Contemporaneo",
        "Canto Lirico / Opera",
        "Canto Coral (Ensamble Vocal)"
    };
    static final double[] precioCurso = {
        850.00, 1050.00, 900.00, 1000.00,
        1300.00, 1250.00, 1100.00,
        1350.00, 1150.00, 1050.00,
        950.00, 1200.00, 800.00
    };

    // RENTA MENSUAL DE INSTRUMENTO POR CURSO
    static final double[] rentaCurso = {
        150.00, 250.00, 150.00, 250.00,
        400.00, 350.00, 250.00,
        450.00, 400.00, 300.00,
        0.00, 0.00, 0.00
    };

    // --- Horarios (5 bloques, índices 0..4) ---
    static final String[] nombreHorario = {
        "Matutino Lun y Mie 9:00 AM - 10:30 AM",
        "Matutino Mar y Jue 10:00 AM - 11:30 AM",
        "Vespertino Lun y Mie 4:00 PM - 5:30 PM",
        "Vespertino Mar y Jue 6:00 PM - 7:30 PM",
        "Sabatino intensivo 10:00 AM - 1:00 PM"
    };
    static final double[] ajusteHorario = { -100.00, -100.00, 0.00, 0.00, 150.00 };

    // --- Sedes (3 sucursales, índices 0..2) ---
    static final String[] nombreSede = {
        "Sede Centro",
        "Sede Norte",
        "Sede Poniente"
    };
    static final String[] direccionSede = {
        "Calle 60 #412, Col. Centro",
        "Av. Prolongacion Montejo #215",
        "Av. Jacinto Canek #890"
    };
    static final double[] cargoSede = { 0.00, 100.00, 50.00 };

    // =========================================================================
    // 2. ARREGLOS PARALELOS PARA MÚLTIPLES INSCRIPCIONES
    //    Regla de oro: la posición i en todos los arreglos corresponde al
    //    mismo registro. Siempre se recorre hasta i < totalInscripciones.
    // =========================================================================
    static int[] regFolio          = new int[MAX_INSCRIPCIONES];
    static String[] regAlumno      = new String[MAX_INSCRIPCIONES];
    static int[] regEdad           = new int[MAX_INSCRIPCIONES];
    static int[] regCurso          = new int[MAX_INSCRIPCIONES];
    static int[] regHorario        = new int[MAX_INSCRIPCIONES];
    static int[] regSede           = new int[MAX_INSCRIPCIONES];
    static boolean[] regNuevo      = new boolean[MAX_INSCRIPCIONES];
    static boolean[] regRenta      = new boolean[MAX_INSCRIPCIONES];
    static boolean[] regHermano    = new boolean[MAX_INSCRIPCIONES];
    static boolean[] regTrimestre  = new boolean[MAX_INSCRIPCIONES];
    static double[] regTotal       = new double[MAX_INSCRIPCIONES];

    static int totalInscripciones = 0;
    static int siguienteFolio = 1001;
    static boolean ordenadoPorFolio = true;

    // =========================================================================
    // 3. FUNCIONES DE VALIDACIÓN Y LECTURA (Herramientas del Sistema)
    // =========================================================================

    // F1 (RECURSIVA): revisa que la cadena contenga únicamente dígitos (0-9)
    static boolean soloDigitos(String texto, int pos) {
        if (texto.isEmpty()) {
            return false;
        }
        if (pos >= texto.length()) {
            return true; // caso base: revisó toda la cadena
        }
        char c = texto.charAt(pos);
        if (c < '0' || c > '9') {
            return false; // caso base: caracter inválido
        }
        return soloDigitos(texto, pos + 1); // llamada recursiva
    }

    // F2 (RECURSIVA): revisa que el texto solo tenga letras y espacios (sin comas ni números)
    static boolean soloLetras(String texto, int pos) {
        if (pos >= texto.length()) {
            return true; // caso base
        }
        char c = Character.toUpperCase(texto.charAt(pos));
        boolean esLetraEspanol = (c >= 'A' && c <= 'Z')
                || c == ' '
                || c == 'Ñ'
                || c == 'Á' || c == 'É' || c == 'Í' || c == 'Ó' || c == 'Ú'
                || c == 'Ü';
        if (esLetraEspanol) {
            return soloLetras(texto, pos + 1); // llamada recursiva
        }
        return false; // caso base: caracter inválido
    }

    // Verifica que una cadena tenga al menos una letra (evita cadenas de puros espacios)
    static boolean tieneAlMenosUnaLetra(String texto) {
        for (char c : texto.toCharArray()) {
            if (Character.isLetter(c)) {
                return true;
            }
        }
        return false;
    }

    // F3: decide si un nombre es válido (3 a 40 caracteres, solo letras y espacios)
    static boolean esNombreValido(String texto) {
        int largo = texto.length();
        return largo >= 3
                && largo <= 40
                && tieneAlMenosUnaLetra(texto)
                && soloLetras(texto, 0);
    }

    // F4: lee un entero dentro de [minimo, maximo] con try/catch y throw para no caerse
    static int leerOpcion(String mensaje, int minimo, int maximo) {
        while (true) {
            System.out.print(mensaje + " (" + minimo + " a " + maximo + "): ");
            String texto = sc.nextLine().trim();
            try {
                if (!soloDigitos(texto, 0)) {
                    throw new NumberFormatException("No es un entero positivo");
                }
                int valor = Integer.parseInt(texto);
                if (valor < minimo || valor > maximo) {
                    throw new IllegalArgumentException(
                            "El numero debe estar entre " + minimo + " y " + maximo + ".");
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Dato invalido. Escriba solo numeros enteros sin letras ni simbolos.");
            } catch (IllegalArgumentException e) {
                System.out.println("Fuera de rango. " + e.getMessage());
            }
        }
    }

    // F5: lee un nombre válido usando ciclo do...while hasta que cumpla las reglas
    static String leerNombre(String mensaje) {
        String nombre;
        boolean valido;
        do {
            System.out.print(mensaje + " ");
            nombre = sc.nextLine().trim();
            // Normaliza múltiples espacios seguidos a un solo espacio
            nombre = nombre.replaceAll("\\s+", " ");
            valido = esNombreValido(nombre);
            if (!valido) {
                System.out.println("Nombre invalido (3 a 40 caracteres, solo letras y espacios, sin comas ni numeros).");
            }
        } while (!valido);
        return nombre;
    }

    // F6: lee una respuesta S/N y la convierte a booleano
    static boolean leerSiNo(String mensaje) {
        String texto;
        do {
            System.out.print(mensaje + " (S/N): ");
            texto = sc.nextLine().trim().toUpperCase();
            if (!texto.equals("S") && !texto.equals("N")) {
                System.out.println("Respuesta invalida. Responda solo S o N.");
            }
        } while (!texto.equals("S") && !texto.equals("N"));
        return texto.equals("S");
    }

    // =========================================================================
    // 4. FUNCIONES DE CÁLCULO (Módulo Cálculos - no imprimen ni leen nada)
    // =========================================================================

    // F7: ajuste fijo del horario (descuento negativo o recargo positivo)
    static double calcularAjusteHorario(int h) {
        return ajusteHorario[h];
    }

    // F8: cargo mensual por instalaciones de la sede
    static double calcularCargoSede(int s) {
        return cargoSede[s];
    }

    // Renta mensual del instrumento según el curso
    static double calcularCostoRenta(int curso) {
        return rentaCurso[curso];
    }

    // F9: mensualidad antes de descuentos = curso + ajuste horario + cargo sede + renta (si aplica)
    static double calcularMensualidadBase(int curso, int h, int s, boolean renta) {
        double base = precioCurso[curso] + calcularAjusteHorario(h) + calcularCargoSede(s);
        if (renta) {
            base = base + RENTA_MENSUAL;
        }
        return base;
    }

    // F10: porcentaje total de descuento (si aplican ambos, los porcentajes se suman: 15% + 10% = 25%)
    static double calcularPorcentajeDescuento(boolean hermano, boolean trimestre) {
        double pct = 0.0;
        if (hermano) {
            pct = pct + DESC_HERMANO;
        }
        if (trimestre) {
            pct = pct + DESC_TRIMESTRE;
        }
        return pct;
    }

    // F11: mensualidad final ya con el porcentaje de descuento aplicado
    static double calcularMensualidadFinal(double base, double pct) {
        return base - (base * pct);
    }

    // F12: total a pagar (si paga trimestre: 3 mensualidades; la inscripción NO lleva descuento)
    static double calcularTotal(double mensFinal, boolean trimestre, boolean nuevo) {
        double total;
        if (trimestre) {
            total = mensFinal * 3;
        } else {
            total = mensFinal;
        }
        if (nuevo) {
            total = total + CUOTA_INSCRIPCION;
        }
        return total;
    }

    // F13 (RECURSIVA): suma lo recaudado desde el índice i hasta totalInscripciones - 1
    static double sumarTotales(int i) {
        if (i >= totalInscripciones) {
            return 0.0; // caso base
        }
        return regTotal[i] + sumarTotales(i + 1); // llamada recursiva
    }

    // F14 (RECURSIVA): cuenta cuántas inscripciones pertenecen a una sede dada
    static int contarPorSede(int sede, int i) {
        if (i >= totalInscripciones) {
            return 0; // caso base
        }
        if (regSede[i] == sede) {
            return 1 + contarPorSede(sede, i + 1);
        }
        return contarPorSede(sede, i + 1);
    }

    // Obtiene el índice de la familia a la que pertenece un curso
    static int obtenerFamiliaDeCurso(int curso) {
        for (int f = 0; f < nombreFamilia.length; f++) {
            if (curso >= familiaInicio[f] && curso <= familiaFin[f]) {
                return f;
            }
        }
        return 0;
    }

    // =========================================================================
    // 5. FUNCIONES DE BÚSQUEDA Y ORDENAMIENTO (Arreglos Paralelos)
    // =========================================================================

    // F15 (RECURSIVA): búsqueda secuencial por número de folio (retorna índice o -1)
    static int buscarPorFolioRecursivo(int folio, int i) {
        if (i >= totalInscripciones) {
            return -1; // caso base: no encontrado
        }
        if (regFolio[i] == folio) {
            return i; // caso base: encontrado
        }
        return buscarPorFolioRecursivo(folio, i + 1);
    }

    // Búsqueda binaria por folio (requiere que regFolio esté ordenado ascendentemente)
    static int busquedaBinariaFolio(int folio) {
        int ini = 0;
        int fin = totalInscripciones - 1;
        while (ini <= fin) {
            int mid = (ini + fin) / 2;
            if (regFolio[mid] == folio) {
                return mid;
            } else if (regFolio[mid] < folio) {
                ini = mid + 1;
            } else {
                fin = mid - 1;
            }
        }
        return -1;
    }

    // Busca un folio eligiendo búsqueda binaria si está ordenado por folio, o recursiva si no
    static int buscarPorFolio(int folio) {
        if (ordenadoPorFolio) {
            return busquedaBinariaFolio(folio);
        }
        return buscarPorFolioRecursivo(folio, 0);
    }

    // F16: búsqueda secuencial por nombre a partir del índice "desde" (ignora mayúsculas)
    static int buscarPorNombre(String nombre, int desde) {
        int i = desde;
        while (i < totalInscripciones) {
            if (regAlumno[i].equalsIgnoreCase(nombre)) {
                return i;
            }
            i++;
        }
        return -1;
    }

    // Intercambia dos registros completos en TODOS los arreglos paralelos
    static void intercambiarRegistros(int a, int b) {
        int tmpInt;
        String tmpStr;
        boolean tmpBool;
        double tmpDbl;

        tmpInt = regFolio[a];        regFolio[a] = regFolio[b];        regFolio[b] = tmpInt;
        tmpStr = regAlumno[a];       regAlumno[a] = regAlumno[b];      regAlumno[b] = tmpStr;
        tmpInt = regEdad[a];         regEdad[a] = regEdad[b];          regEdad[b] = tmpInt;
        tmpInt = regCurso[a];        regCurso[a] = regCurso[b];        regCurso[b] = tmpInt;
        tmpInt = regHorario[a];      regHorario[a] = regHorario[b];    regHorario[b] = tmpInt;
        tmpInt = regSede[a];         regSede[a] = regSede[b];          regSede[b] = tmpInt;
        tmpBool = regNuevo[a];       regNuevo[a] = regNuevo[b];        regNuevo[b] = tmpBool;
        tmpBool = regRenta[a];       regRenta[a] = regRenta[b];        regRenta[b] = tmpBool;
        tmpBool = regHermano[a];     regHermano[a] = regHermano[b];    regHermano[b] = tmpBool;
        tmpBool = regTrimestre[a];   regTrimestre[a] = regTrimestre[b]; regTrimestre[b] = tmpBool;
        tmpDbl = regTotal[a];        regTotal[a] = regTotal[b];        regTotal[b] = tmpDbl;
    }

    // Ordenamiento Burbuja (menor a mayor por total pagado) sobre todos los arreglos paralelos
    static void ordenarPorTotalBurbuja() {
        for (int i = 0; i < totalInscripciones - 1; i++) {
            for (int j = 0; j < totalInscripciones - 1 - i; j++) {
                if (regTotal[j] > regTotal[j + 1]) {
                    intercambiarRegistros(j, j + 1);
                }
            }
        }
        ordenadoPorFolio = false;
    }

    // Ordenamiento por Selección (alfabético A-Z por nombre de alumno) en arreglos paralelos
    static void ordenarPorNombreSeleccion() {
        for (int i = 0; i < totalInscripciones - 1; i++) {
            int min = i;
            for (int j = i + 1; j < totalInscripciones; j++) {
                if (regAlumno[j].compareToIgnoreCase(regAlumno[min]) < 0) {
                    min = j;
                }
            }
            if (min != i) {
                intercambiarRegistros(i, min);
            }
        }
        ordenadoPorFolio = false;
    }

    // Ordenamiento Burbuja por número de folio ascendente (restaura orden para búsqueda binaria)
    static void ordenarPorFolioBurbuja() {
        for (int i = 0; i < totalInscripciones - 1; i++) {
            for (int j = 0; j < totalInscripciones - 1 - i; j++) {
                if (regFolio[j] > regFolio[j + 1]) {
                    intercambiarRegistros(j, j + 1);
                }
            }
        }
        ordenadoPorFolio = true;
    }

    // =========================================================================
    // 6. FUNCIONES DE CAPTURA (Módulos Cliente, Curso y Trámite)
    // =========================================================================

    // Captura nombre del alumno (Módulo Cliente)
    static String registrarNombreAlumno() {
        return leerNombre("Nombre completo del alumno:");
    }

    // Captura edad del alumno (Módulo Cliente)
    static int registrarEdadAlumno() {
        return leerOpcion("Edad del alumno", EDAD_MINIMA, EDAD_MAXIMA);
    }

    // Captura la familia de instrumento (menú anidado nivel 1)
    static int capturarFamilia() {
        System.out.println("\n--- Familias de Instrumentos ---");
        for (int f = 0; f < nombreFamilia.length; f++) {
            System.out.println((f + 1) + ". " + nombreFamilia[f]);
        }
        return leerOpcion("Elija la familia de instrumento", 1, nombreFamilia.length) - 1;
    }

    // Captura la especialidad exacta dentro de la familia elegida (menú anidado nivel 2)
    static int capturarCurso(int fam) {
        mostrarFamilia(fam);
        int minUsuario = familiaInicio[fam] + 1;
        int maxUsuario = familiaFin[fam] + 1;
        return leerOpcion("Elija la especialidad", minUsuario, maxUsuario) - 1;
    }

    // Captura el bloque de horario
    static int capturarHorario() {
        mostrarHorarios();
        return leerOpcion("Elija el horario", 1, nombreHorario.length) - 1;
    }

    // Captura la sucursal / sede
    static int capturarSede() {
        mostrarSedes();
        return leerOpcion("Elija la sede", 1, nombreSede.length) - 1;
    }

    // Captura si es alumno de nuevo ingreso (cuota única de inscripción)
    static boolean capturarTramite() {
        return leerSiNo("Es alumno de nuevo ingreso? (se cobra inscripcion de $"
                + String.format("%.2f", CUOTA_INSCRIPCION) + ")");
    }

    // Si la familia es Canto (índice 3) NO se pregunta y la renta es falsa automáticamente
    static boolean capturarRenta(int curso) {
        if (calcularCostoRenta(curso) == 0.0) {
            System.out.println("(En especialidades de Canto no aplica renta de instrumento/equipo.)");
            return false;
        }
        return leerSiNo("Desea rentar instrumento/equipo? (+$"
                + String.format("%.2f", calcularCostoRenta(curso)) + " /mes)");
    }

    // Captura si aplica descuento por hermano inscrito (15%)
    static boolean capturarDescuentoHermano() {
        return leerSiNo("Tiene un hermano inscrito? (15% de descuento)");
    }

    // Captura si paga trimestre completo por adelantado (10%)
    static boolean capturarPagoTrimestral() {
        return leerSiNo("Pagara el trimestre completo por adelantado? (10% de descuento)");
    }

    // =========================================================================
    // 7. ALMACENAMIENTO EN MEMORIA Y PERSISTENCIA EN ARCHIVOS (Unidad III)
    // =========================================================================

    static boolean hayEspacio() {
        return totalInscripciones < MAX_INSCRIPCIONES;
    }

    // Guarda una inscripción en la siguiente posición libre y devuelve su índice
    static int guardarInscripcionEnMemoria(
            String nombre, int edad, int curso, int h, int s,
            boolean nuevo, boolean renta, boolean hermano, boolean trim, double total) {

        int pos = totalInscripciones;
        regFolio[pos]     = siguienteFolio;
        regAlumno[pos]    = nombre;
        regEdad[pos]      = edad;
        regCurso[pos]     = curso;
        regHorario[pos]   = h;
        regSede[pos]      = s;
        regNuevo[pos]     = nuevo;
        regRenta[pos]     = renta;
        regHermano[pos]   = hermano;
        regTrimestre[pos] = trim;
        regTotal[pos]     = total;

        siguienteFolio++;
        totalInscripciones++;
        return pos;
    }

    // Sobrescribe el archivo de texto con todas las inscripciones registradas (CSV simple)
    static void guardarArchivoInscripciones(String rutaArchivo) throws IOException {
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter(rutaArchivo));
            for (int i = 0; i < totalInscripciones; i++) {
                pw.println(
                    regFolio[i] + ","
                    + regAlumno[i] + ","
                    + regEdad[i] + ","
                    + regCurso[i] + ","
                    + regHorario[i] + ","
                    + regSede[i] + ","
                    + regNuevo[i] + ","
                    + regRenta[i] + ","
                    + regHermano[i] + ","
                    + regTrimestre[i] + ","
                    + String.format(java.util.Locale.US, "%.2f", regTotal[i])
                );
            }
        } finally {
            if (pw != null) {
                pw.close();
            }
        }
    }

        // Carga inscripciones guardadas al iniciar el programa si el archivo existe
    static int cargarArchivoInscripciones(String rutaArchivo) throws IOException {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            return 0;
        }

        BufferedReader br = null;
        int leidos = 0;
        int folioAnterior = -1;
        ordenadoPorFolio = true;

        try {
            br = new BufferedReader(new FileReader(archivo));
            String linea;
            while (leidos < MAX_INSCRIPCIONES && (linea = br.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }
                String[] partes = linea.split(",");
                if (partes.length != 11) {
                    continue; // ignora líneas mal formadas
                }
                try {
                    int folio    = Integer.parseInt(partes[0].trim());
                    String nom   = partes[1].trim();
                    int edad     = Integer.parseInt(partes[2].trim());
                    int curso    = Integer.parseInt(partes[3].trim());
                    int horario  = Integer.parseInt(partes[4].trim());
                    int sede     = Integer.parseInt(partes[5].trim());
                    boolean nvo  = Boolean.parseBoolean(partes[6].trim());
                    boolean rnt  = Boolean.parseBoolean(partes[7].trim());
                    boolean hrm  = Boolean.parseBoolean(partes[8].trim());
                    boolean trm  = Boolean.parseBoolean(partes[9].trim());
                    double tot   = Double.parseDouble(partes[10].trim());

                    // Validar rangos básicos de los índices cargados
                    if (curso < 0 || curso >= nombreCurso.length
                            || horario < 0 || horario >= nombreHorario.length
                            || sede < 0 || sede >= nombreSede.length) {
                        continue;
                    }

                    regFolio[leidos]     = folio;
                    regAlumno[leidos]    = nom;
                    regEdad[leidos]      = edad;
                    regCurso[leidos]     = curso;
                    regHorario[leidos]   = horario;
                    regSede[leidos]      = sede;
                    regNuevo[leidos]     = nvo;
                    regRenta[leidos]     = rnt;
                    regHermano[leidos]   = hrm;
                    regTrimestre[leidos] = trm;
                    regTotal[leidos]     = tot;

                    if (folio < folioAnterior) {
                        ordenadoPorFolio = false;
                    }
                    folioAnterior = folio;

                    if (folio >= siguienteFolio) {
                        siguienteFolio = folio + 1;
                    }
                    leidos++;
                } catch (NumberFormatException e) {
                    // Si una línea tiene datos numéricos inválidos, se omite de forma segura
                }
            }
        } finally {
            if (br != null) {
                br.close();
            }
        }
        return leidos;
    }

    // Exporta el reporte general de inscripciones a un archivo de texto
    static void exportarReporteArchivo(String rutaArchivo) throws IOException {
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter(rutaArchivo));
            pw.println("==========================================================");
            pw.println("       REPORTE GENERAL - ACADEMIA CASA DEL ACORDE         ");
            pw.println("==========================================================");
            pw.println("Total de inscripciones registradas: " + totalInscripciones);
            pw.println();
            pw.println("Inscripciones por sede:");
            for (int s = 0; s < nombreSede.length; s++) {
                pw.println("  - " + nombreSede[s] + ": " + contarPorSede(s, 0) + " inscripcion(es)");
            }
            double totalRecaudado = sumarTotales(0);
            pw.println();
            pw.printf("Total recaudado: $%.2f%n", totalRecaudado);
            if (totalInscripciones > 0) {
                double promedio = totalRecaudado / totalInscripciones;
                int idxMax = obtenerIndiceMayorTotal();
                int idxMin = obtenerIndiceMenorTotal();
                pw.printf("Promedio por inscripcion: $%.2f%n", promedio);
                pw.printf("Mayor monto: $%.2f (Folio %d - %s)%n",
                        regTotal[idxMax], regFolio[idxMax], regAlumno[idxMax]);
                pw.printf("Menor monto: $%.2f (Folio %d - %s)%n",
                        regTotal[idxMin], regFolio[idxMin], regAlumno[idxMin]);
                pw.println();
                pw.println("Detalle de inscripciones:");
                pw.println("----------------------------------------------------------");
                for (int i = 0; i < totalInscripciones; i++) {
                    pw.printf("Folio %d | %-22s | %-28s | %-13s | $%.2f%n",
                            regFolio[i],
                            regAlumno[i],
                            nombreCurso[regCurso[i]],
                            nombreSede[regSede[i]],
                            regTotal[i]);
                }
            }
            pw.println("==========================================================");
        } finally {
            if (pw != null) {
                pw.close();
            }
        }
    }

    // =========================================================================
    // 8. SUBPROCESOS DE PANTALLA (Menú, Catálogo, Comprobante)
    // =========================================================================

    static void mostrarMenu() {
        System.out.println("\n====================================================");
        System.out.println("        ACADEMIA DE MUSICA - CASA DEL ACORDE        ");
        System.out.println("====================================================");
        System.out.println("1. Consultar catalogo completo por familia");
        System.out.println("2. Ver horarios y sedes disponibles");
        System.out.println("3. Cotizar y registrar inscripcion completa");
        System.out.println("4. Comparar presupuestos por horario y sede");
        System.out.println("5. Buscar inscripcion (por nombre o folio)");
        System.out.println("6. Listar y ordenar inscripciones registradas");
        System.out.println("7. Reporte general de inscripciones y exportar");
        System.out.println("8. Salir");
        System.out.println("====================================================");
    }

    static void mostrarFamilia(int fam) {
        System.out.println("\n--- " + nombreFamilia[fam] + " ---");
        for (int c = familiaInicio[fam]; c <= familiaFin[fam]; c++) {
            System.out.printf("  %2d. %-38s $%,8.2f /mes%n",
                    (c + 1), nombreCurso[c], precioCurso[c]);
        }
    }

    static void mostrarHorarios() {
        System.out.println("\n--- Horarios Disponibles ---");
        for (int h = 0; h < nombreHorario.length; h++) {
            String nota;
            if (ajusteHorario[h] < 0) {
                nota = String.format("(descuento de $%.2f)", -ajusteHorario[h]);
            } else if (ajusteHorario[h] > 0) {
                nota = String.format("(recargo de $%.2f por alta demanda)", ajusteHorario[h]);
            } else {
                nota = "(tarifa normal)";
            }
            System.out.printf("  %d. %-40s %s%n", (h + 1), nombreHorario[h], nota);
        }
    }

    static void mostrarSedes() {
        System.out.println("\n--- Sedes de la Academia ---");
        for (int s = 0; s < nombreSede.length; s++) {
            String cargoTexto;
            if (cargoSede[s] == 0.0) {
                cargoTexto = "Sin cargo adicional ($0.00)";
            } else {
                cargoTexto = String.format("Cargo adicional: $%.2f /mes", cargoSede[s]);
            }
            System.out.printf("  %d. %-13s - %-32s - %s%n",
                    (s + 1), nombreSede[s], direccionSede[s], cargoTexto);
        }
    }

    // Módulo Reporte: arma el comprobante detallado leyendo el registro guardado en pos
    static void mostrarComprobante(int pos) {
        int curso = regCurso[pos];
        int fam = obtenerFamiliaDeCurso(curso);
        int h = regHorario[pos];
        int s = regSede[pos];
        double base = calcularMensualidadBase(curso, h, s, regRenta[pos]);
        double pct = calcularPorcentajeDescuento(regHermano[pos], regTrimestre[pos]);
        double montoDesc = base * pct;
        double mensF = calcularMensualidadFinal(base, pct);

        System.out.println("\n======================= COMPROBANTE =======================");
        System.out.println("Academia: Casa del Acorde");
        System.out.println("Folio:    " + regFolio[pos]);
        System.out.println("Alumno:   " + regAlumno[pos] + "   (Edad: " + regEdad[pos] + " anios)");
        System.out.println("Tramite:  " + (regNuevo[pos] ? "Nuevo ingreso" : "Reinscripcion / Alumno regular"));
        System.out.println("Familia:  " + nombreFamilia[fam]);
        System.out.println("-----------------------------------------------------------");
        System.out.printf("%-48s $%8.2f%n", "Curso: " + nombreCurso[curso], precioCurso[curso]);
        System.out.printf("%-48s $%8.2f%n", "Horario: " + nombreHorario[h], calcularAjusteHorario(h));
        System.out.printf("%-48s $%8.2f%n", "Sede: " + nombreSede[s], calcularCargoSede(s));
        if (regRenta[pos]) {
            System.out.printf("%-48s $%8.2f%n", "Renta de instrumento/equipo:", RENTA_MENSUAL);
        } else {
            System.out.printf("%-48s %s%n", "Renta de instrumento/equipo:", "No aplica");
        }
        System.out.println("-----------------------------------------------------------");
        System.out.printf("%-48s $%8.2f%n", "Mensualidad base:", base);
        if (pct > 0) {
            String motivo;
            if (regHermano[pos] && regTrimestre[pos]) {
                motivo = "Hermano 15% + Trimestre 10%";
            } else if (regHermano[pos]) {
                motivo = "Hermano 15%";
            } else {
                motivo = "Pago trimestral 10%";
            }
            String descLabel = String.format("Descuento (%.0f%% - %s):", pct * 100, motivo);
            System.out.printf("%-47s -$%8.2f%n", descLabel, montoDesc);
        } else {
            System.out.printf("%-47s -$%8.2f%n", "Descuento (0%):", 0.0);
        }
        System.out.printf("%-48s $%8.2f%n", "Mensualidad final:", mensF);
        if (regTrimestre[pos]) {
            System.out.printf("%-48s $%8.2f%n", "Pago trimestral (3 mensualidades):", mensF * 3);
        }
        if (regNuevo[pos]) {
            System.out.printf("%-48s $%8.2f%n", "Cuota unica de inscripcion:", CUOTA_INSCRIPCION);
        }
        System.out.println("===========================================================");
        System.out.printf("%-48s $%8.2f%n", "TOTAL A PAGAR:", regTotal[pos]);
        System.out.println("===========================================================");
    }

    // =========================================================================
    // 9. OPCIONES DEL MENÚ PRINCIPAL
    // =========================================================================

    // OPCIÓN 1: Consultar catálogo completo o filtrado por familia
    static void menuCatalogo() {
        System.out.println("\n--- Consulta de Catalogo ---");
        System.out.println("0. Ver catalogo completo (todas las familias)");
        for (int f = 0; f < nombreFamilia.length; f++) {
            System.out.println((f + 1) + ". " + nombreFamilia[f]);
        }
        int op = leerOpcion("Elija una opcion", 0, nombreFamilia.length);
        if (op == 0) {
            for (int f = 0; f < nombreFamilia.length; f++) {
                mostrarFamilia(f);
            }
        } else {
            mostrarFamilia(op - 1);
        }
        System.out.println("\n--- Tarifas Adicionales y Descuentos ---");
        System.out.printf("Cuota unica de inscripcion (nuevo ingreso): $%.2f%n", CUOTA_INSCRIPCION);
        System.out.printf("Renta de instrumento/equipo (no aplica en Canto): $%.2f /mes%n", RENTA_MENSUAL);
        System.out.println("Descuento por hermano inscrito: 15% sobre la mensualidad");
        System.out.println("Descuento por pago trimestral adelantado: 10% sobre la mensualidad");
    }

    // OPCIÓN 2: Ver horarios y sedes disponibles
    static void verHorariosYSedes() {
        mostrarHorarios();
        mostrarSedes();
    }
// OPCIÓN 3: Proceso principal - Cotizar y registrar inscripción completa
    static void cotizarInscripcion() {
        if (!hayEspacio()) {
            System.out.println("\nNo hay espacio para mas inscripciones (capacidad maxima: "
                    + MAX_INSCRIPCIONES + ").");
            return;
        }

        System.out.println("\n--- Nueva Cotizacion e Inscripcion ---");
        String nombre   = registrarNombreAlumno();
        int edad        = registrarEdadAlumno();
        int fam         = capturarFamilia();
        int curso       = capturarCurso(fam);
        int h           = capturarHorario();
        int s           = capturarSede();
        boolean nuevo   = capturarTramite();
        boolean renta   = capturarRenta(fam);
        boolean hermano = capturarDescuentoHermano();
        boolean trim    = capturarPagoTrimestral();

        double base  = calcularMensualidadBase(curso, h, s, renta);
        double pct   = calcularPorcentajeDescuento(hermano, trim);
        double mensF = calcularMensualidadFinal(base, pct);
        double total = calcularTotal(mensF, trim, nuevo);

        int pos = guardarInscripcionEnMemoria(
                nombre, edad, curso, h, s, nuevo, renta, hermano, trim, total);

        // Si estaba desordenado por folio al agregar al final, revalidamos el estado
        if (pos > 0 && regFolio[pos] < regFolio[pos - 1]) {
            ordenadoPorFolio = false;
        }

        mostrarComprobante(pos);

        // Persistencia automática en disco
        try {
            guardarArchivoInscripciones(ARCHIVO_INSCRIPCIONES);
            System.out.println(">> Inscripcion guardada correctamente en '" + ARCHIVO_INSCRIPCIONES + "'.");
        } catch (IOException e) {
            System.out.println("Aviso: se registro en memoria, pero no se pudo guardar en archivo: "
                    + e.getMessage());
        }
    }

    // OPCIÓN 4: Comparar presupuestos por horario y sede usando una MATRIZ 2D (5x3)
    static void compararPresupuestos() {
        System.out.println("\n--- Comparador de Presupuestos por Horario y Sede ---");
        for (int f = 0; f < nombreFamilia.length; f++) {
            mostrarFamilia(f);
        }
        int curso = leerOpcion("\nElija la especialidad a comparar", 1, nombreCurso.length) - 1;

        // Construcción de la matriz 2D: filas = 5 horarios, columnas = 3 sedes
        double[][] matrizTarifas = new double[nombreHorario.length][nombreSede.length];
        double minTarifa = Double.MAX_VALUE;
        double maxTarifa = Double.MIN_VALUE;
        int minH = 0, minS = 0, maxH = 0, maxS = 0;

        for (int h = 0; h < nombreHorario.length; h++) {
            for (int s = 0; s < nombreSede.length; s++) {
                matrizTarifas[h][s] = calcularMensualidadBase(curso, h, s, false);
                if (matrizTarifas[h][s] < minTarifa) {
                    minTarifa = matrizTarifas[h][s];
                    minH = h;
                    minS = s;
                }
                if (matrizTarifas[h][s] > maxTarifa) {
                    maxTarifa = matrizTarifas[h][s];
                    maxH = h;
                    maxS = s;
                }
            }
        }

        // Impresión de la matriz comparativa (mensualidad base sin renta ni descuentos)
        System.out.println("\nCurso seleccionado: " + nombreCurso[curso]
                + String.format(" (Precio base: $%.2f /mes)", precioCurso[curso]));
        System.out.println("(Mensualidad estimada sin renta de instrumento ni descuentos)");
        System.out.println("-------------------------------------------------------------------------------");
        System.out.printf("%-40s | %-11s | %-11s | %-11s%n",
                "Horario", nombreSede[0], nombreSede[1], nombreSede[2]);
        System.out.println("-------------------------------------------------------------------------------");
        for (int h = 0; h < matrizTarifas.length; h++) {
            System.out.printf("%-40s | $%9.2f | $%9.2f | $%9.2f%n",
                    nombreHorario[h],
                    matrizTarifas[h][0],
                    matrizTarifas[h][1],
                    matrizTarifas[h][2]);
        }
        System.out.println("-------------------------------------------------------------------------------");
        System.out.printf("Opcion mas economica: $%.2f/mes (%s, %s)%n",
                minTarifa, nombreHorario[minH], nombreSede[minS]);
        System.out.printf("Opcion mas alta:      $%.2f/mes (%s, %s)%n",
                maxTarifa, nombreHorario[maxH], nombreSede[maxS]);
    }

    // OPCIÓN 5: Búsqueda de información (por nombre o por número de folio)
    static void menuBusqueda() {
        if (totalInscripciones == 0) {
            System.out.println("\nAun no hay inscripciones registradas.");
            return;
        }
        System.out.println("\n--- Busqueda de Inscripciones ---");
        System.out.println("1. Buscar por nombre del alumno");
        System.out.println("2. Buscar por numero de folio");
        int op = leerOpcion("Opcion", 1, 2);

        if (op == 1) {
            String nombre = leerNombre("Nombre completo a buscar:");
            int pos = buscarPorNombre(nombre, 0);
            if (pos == -1) {
                System.out.println("No se encontro ningun alumno con el nombre '" + nombre + "'.");
            } else {
                int coincidencias = 0;
                while (pos != -1) {
                    mostrarComprobante(pos);
                    coincidencias++;
                    pos = buscarPorNombre(nombre, pos + 1);
                }
                System.out.println("Total de coincidencias encontradas: " + coincidencias);
            }
        } else {
            int maxFolio = Math.max(1000 + MAX_INSCRIPCIONES, siguienteFolio);
            int folio = leerOpcion("Folio a buscar", 1001, maxFolio);
            int pos = buscarPorFolio(folio);
            if (pos == -1) {
                System.out.println("No existe una inscripcion con el folio " + folio + ".");
            } else {
                mostrarComprobante(pos);
            }
        }
    }

    // OPCIÓN 6: Listar y ordenar inscripciones registradas (arreglos paralelos sincronizados)
    static void menuListarYOrdenar() {
        if (totalInscripciones == 0) {
            System.out.println("\nAun no hay inscripciones registradas.");
            return;
        }
        System.out.println("\n--- Listado y Ordenamiento de Inscripciones ---");
        System.out.println("1. Mostrar listado actual");
        System.out.println("2. Ordenar por folio (menor a mayor - Burbuja)");
        System.out.println("3. Ordenar por nombre del alumno (A-Z - Seleccion)");
        System.out.println("4. Ordenar por total a pagar (menor a mayor - Burbuja)");
        int op = leerOpcion("Elija una opcion", 1, 4);

        switch (op) {
            case 2:
                ordenarPorFolioBurbuja();
                System.out.println(">> Inscripciones ordenadas por numero de folio.");
                break;
            case 3:
                ordenarPorNombreSeleccion();
                System.out.println(">> Inscripciones ordenadas alfabeticamente por nombre.");
                break;
            case 4:
                ordenarPorTotalBurbuja();
                System.out.println(">> Inscripciones ordenadas por total a pagar.");
                break;
            default:
                break;
        }

        mostrarTablaInscripciones();
    }

    static void mostrarTablaInscripciones() {
        System.out.println("\n---------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-22s | %-4s | %-26s | %-13s | %-10s%n",
                "Folio", "Alumno", "Edad", "Curso", "Sede", "Total");
        System.out.println("---------------------------------------------------------------------------------------");
        for (int i = 0; i < totalInscripciones; i++) {
            String cursoCorto = nombreCurso[regCurso[i]];
            if (cursoCorto.length() > 26) {
                cursoCorto = cursoCorto.substring(0, 23) + "...";
            }
            String alumnoCorto = regAlumno[i];
            if (alumnoCorto.length() > 22) {
                alumnoCorto = alumnoCorto.substring(0, 19) + "...";
            }
            System.out.printf("%-6d | %-22s | %-4d | %-26s | %-13s | $%9.2f%n",
                    regFolio[i], alumnoCorto, regEdad[i], cursoCorto, nombreSede[regSede[i]], regTotal[i]);
        }
        System.out.println("---------------------------------------------------------------------------------------");
    }

    static int obtenerIndiceMayorTotal() {
        int idxMax = 0;
        for (int i = 1; i < totalInscripciones; i++) {
            if (regTotal[i] > regTotal[idxMax]) {
                idxMax = i;
            }
        }
        return idxMax;
    }

    static int obtenerIndiceMenorTotal() {
        int idxMin = 0;
        for (int i = 1; i < totalInscripciones; i++) {
            if (regTotal[i] < regTotal[idxMin]) {
                idxMin = i;
            }
        }
        return idxMin;
    }

    // OPCIÓN 7: Reporte general con recursividad y exportación a archivo de texto
    static void mostrarReporte() {
        System.out.println("\n================== REPORTE GENERAL ==================");
        System.out.println("Inscripciones registradas: " + totalInscripciones + " / " + MAX_INSCRIPCIONES);
        System.out.println("\nConteo por sede:");
        for (int s = 0; s < nombreSede.length; s++) {
            System.out.println("  - " + nombreSede[s] + ": " + contarPorSede(s, 0) + " inscripcion(es)");
        }
        double totalRecaudado = sumarTotales(0);
        System.out.printf("%nTotal recaudado: $%,.2f%n", totalRecaudado);

        if (totalInscripciones > 0) {
            double promedio = totalRecaudado / totalInscripciones;
            int idxMax = obtenerIndiceMayorTotal();
            int idxMin = obtenerIndiceMenorTotal();
            System.out.printf("Promedio por inscripcion: $%,.2f%n", promedio);
            System.out.printf("Mayor inscripcion: $%,.2f (Folio %d - %s)%n",
                    regTotal[idxMax], regFolio[idxMax], regAlumno[idxMax]);
            System.out.printf("Menor inscripcion: $%,.2f (Folio %d - %s)%n",
                    regTotal[idxMin], regFolio[idxMin], regAlumno[idxMin]);
        }
        System.out.println("=====================================================");

        if (leerSiNo("Desea exportar este reporte a '" + ARCHIVO_REPORTE + "'?")) {
            try {
                exportarReporteArchivo(ARCHIVO_REPORTE);
                System.out.println(">> Reporte exportado exitosamente en '" + ARCHIVO_REPORTE + "'.");
            } catch (IOException e) {
                System.out.println("Error al exportar el reporte: " + e.getMessage());
            }
        }
    }

    // =========================================================================
    // 10. PROGRAMA PRINCIPAL
    // =========================================================================
    public static void main(String[] args) {
        // Los archivos .txt se guardan en la carpeta desde donde se ejecuta el programa
        System.out.println(">> Carpeta de datos: " + System.getProperty("user.dir"));

        // Al iniciar, intenta recuperar las inscripciones guardadas en disco
        try {
            totalInscripciones = cargarArchivoInscripciones(ARCHIVO_INSCRIPCIONES);
            if (totalInscripciones > 0) {
                System.out.println(">> Se recuperaron " + totalInscripciones
                        + " inscripcion(es) desde '" + ARCHIVO_INSCRIPCIONES + "'.");
            }
        } catch (FileNotFoundException e) {
            System.out.println(">> Iniciando sin archivo previo de inscripciones.");
        } catch (IOException e) {
            System.out.println("Aviso: no se pudo leer el archivo previo (" + e.getMessage() + ").");
        }

        int opcion;
        do {
            mostrarMenu();
            opcion = leerOpcion("Elija una opcion", 1, 8);
            switch (opcion) {
                case 1:
                    menuCatalogo();
                    break;
                case 2:
                    verHorariosYSedes();
                    break;
                case 3:
                    cotizarInscripcion();
                    break;
                case 4:
                    compararPresupuestos();
                    break;
                case 5:
                    menuBusqueda();
                    break;
                case 6:
                    menuListarYOrdenar();
                    break;
                case 7:
                    mostrarReporte();
                    break;
                case 8:
                    try {
                        guardarArchivoInscripciones(ARCHIVO_INSCRIPCIONES);
                    } catch (IOException e) {
                        System.out.println("Aviso: no se pudieron guardar los cambios al salir.");
                    }
                    System.out.println("\nGracias por visitar la Academia de Musica Casa del Acorde. Hasta pronto!");
                    break;
                default:
                    System.out.println("Opcion no valida.");
                    break;
            }
        } while (opcion != 8);
    }
}
