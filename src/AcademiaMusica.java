import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class AcademiaMusica {

// --- DEFINICIÓN DE MÉTODOS (FUNCIONES) ---

    public static double calcularCuotaBase(String tipoTramite) {
        double cuota;
        if (tipoTramite.equalsIgnoreCase("Inscripcion")) {
            cuota = 1500.0;
        } else {
            cuota = 1400.0;
        }
        return cuota;
    }

    public static double calcularMensualidad(String tipoClase) {
        double mens;
        if (tipoClase.equalsIgnoreCase("Clases privadas")) {
            mens = 1400.0;
        } else {
            mens = 950.0;
        }
        return mens;
    }

    public static double calcularCostoRenta(boolean traeInstrumento) {
        double renta;
        if (traeInstrumento) {
            renta = 0.0;
        } else {
            renta = 150.0;
        }
        return renta;
    }

    public static double calcularMontoDescuento(double cuotaBase, boolean traeInstrumento, double porcentajeDescuento) {
        double descuento;
        if (traeInstrumento) {
            descuento = cuotaBase * (porcentajeDescuento / 100.0);
        } else {
            descuento = 0.0;
        }
        return descuento;
    }

    // --- ALGORITMO PRINCIPAL ---
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        double porcentajeDescuento = 10.0;
        int opcion;

        String nomEstudiante = "";
        String numEstudiante = "";
        String tipoTramite = "", cursoSeleccionado = "", tipoClase = "";
        boolean traeInstrumento;

        double cuotaBase, mensualidad, costoRenta, subtotal, montoDescuento, totalPagar;

        do {
            System.out.println("===========================================");
            System.out.println("   ACADEMIA DE MUSICA TAINY EPSTEIN KIRK   ");
            System.out.println("       SISTEMA DE LA ESCUELA DE MUSICA     ");
            System.out.println("===========================================");
            System.out.println("1. Registrar alumno");
            System.out.println("2. Inscripcion o Reinscripcion");
            System.out.println("3. Salir");
            System.out.println("Seleccione una opcion:");

            while (!scanner.hasNextInt()) {
                System.out.println("Por favor, ingrese un número válido.");
                scanner.next();
            }
            opcion = scanner.nextInt();
            scanner.nextLine();

            opcion = scanner.nextInt();
            scanner.nextLine(); // Limpiar el buffer de entrada

            switch (opcion) {
                case 1:
                    // --- MODULO: REGISTRO DE ALUMNO ---
                    System.out.println("=== REGISTRO DE ALUMNO ===");
                    System.out.println("Ingrese el nombre completo del estudiante:");
                    nomEstudiante = scanner.nextLine();

                    // Generación de matrícula aleatoria de 3 dígitos (del 1 al 999) con ceros a la izquierda
                    int numeroAleatorio = (int) (Math.random() * 999) + 1;
                    numEstudiante = String.format("MTX-2026-%03d", numeroAleatorio);

                    System.out.println(">> Alumno registrado exitosamente con matricula: " + numEstudiante);
                    System.out.println();
                    break;

                case 2:
                    // --- MODULO: INSCRIPCION O REINSCRIPCION ---
                    System.out.println("===========================================");
                    System.out.println("       INSCRIPCION O REINSCRIPCION         ");
                    System.out.println("===========================================");

                    // Si ya se registró un alumno en el paso 1, se usan sus datos automáticamente.
                    // Si no, los solicita de forma manual.
                    if (nomEstudiante.equals("") || numEstudiante.equals("")) {
                        System.out.println("Ingrese el nombre del alumno:");
                        nomEstudiante = scanner.nextLine();

                        System.out.println("Ingrese la matricula del estudiante:");
                        numEstudiante = scanner.nextLine();
                    } else {
                        System.out.println("Alumno recuperado: " + nomEstudiante);
                        System.out.println("Matricula recuperada: " + numEstudiante);
                    }

                    System.out.println("Ingrese el tipo de tramite (Inscripcion / Reinscripcion):");
                    tipoTramite = scanner.nextLine();

                    System.out.println("Ingrese el curso seleccionado (Guitarra, Bateria, Piano, Canto):");
                    cursoSeleccionado = scanner.nextLine();

                    System.out.println("Ingrese la modalidad de clase (Presencial / Clases privadas):");
                    tipoClase = scanner.nextLine();

                    System.out.println("¿Cuenta con instrumento propio? (Si / No):");
                    String respuestaInstrumento = scanner.nextLine();
                    if (respuestaInstrumento.equalsIgnoreCase("Si")) {
                        traeInstrumento = true;
                    } else {
                        traeInstrumento = false;
                    }

// --- LLAMADO A FUNCIONES (ASIGNACION DE COSTOS Y CALCULOS) ---
                    cuotaBase = calcularCuotaBase(tipoTramite);
                    mensualidad = calcularMensualidad(tipoClase);
                    costoRenta = calcularCostoRenta(traeInstrumento);

                    subtotal = cuotaBase + mensualidad + costoRenta;
                    montoDescuento = calcularMontoDescuento(cuotaBase, traeInstrumento, porcentajeDescuento);
                    totalPagar = subtotal - montoDescuento;

                    // --- MODULO: COMPROBANTE DE PAGO ---
                    System.out.println();
                    System.out.println("===========================================");
                    System.out.println("                 COMPROBANTE               ");
                    System.out.println("             ESCUELA DE MUSICA             ");
                    System.out.println("===========================================");
                    System.out.println("Alumno: " + nomEstudiante);
                    System.out.println("Matricula: " + numEstudiante);
                    System.out.println("Tramite: " + tipoTramite + " ($" + cuotaBase + ")");
                    System.out.println("Curso: " + cursoSeleccionado);
                    System.out.println("Modalidad: " + tipoClase + " ($" + mensualidad + ")");
                    System.out.println("Costo Renta Material: $" + costoRenta);
                    System.out.println("-------------------------------------------");
                    System.out.println("Subtotal: $" + subtotal);
                    System.out.println("Descuento (" + porcentajeDescuento + "%): -$" + montoDescuento);
                    System.out.println("TOTAL A PAGAR: $" + totalPagar);
                    System.out.println("===========================================");
                    System.out.println("¡Gracias por inscribirse!");
                    System.out.println();
                    break;

                case 3:
                    System.out.println("Gracias por utilizar el sistema de la academia.");
                    break;

                default:
                    System.out.println("Opcion no valida. Intente nuevamente.");
                    break;
            }

        } while (opcion != 3);

        scanner.close();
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

        tmpInt = regFolio[a];
        regFolio[a] = regFolio[b];
        regFolio[b] = tmpInt;
        tmpStr = regAlumno[a];
        regAlumno[a] = regAlumno[b];
        regAlumno[b] = tmpStr;
        tmpInt = regEdad[a];
        regEdad[a] = regEdad[b];
        regEdad[b] = tmpInt;
        tmpInt = regCurso[a];
        regCurso[a] = regCurso[b];
        regCurso[b] = tmpInt;
        tmpInt = regHorario[a];
        regHorario[a] = regHorario[b];
        regHorario[b] = tmpInt;
        tmpInt = regSede[a];
        regSede[a] = regSede[b];
        regSede[b] = tmpInt;
        tmpBool = regNuevo[a];
        regNuevo[a] = regNuevo[b];
        regNuevo[b] = tmpBool;
        tmpBool = regRenta[a];
        regRenta[a] = regRenta[b];
        regRenta[b] = tmpBool;
        tmpBool = regHermano[a];
        regHermano[a] = regHermano[b];
        regHermano[b] = tmpBool;
        tmpBool = regTrimestre[a];
        regTrimestre[a] = regTrimestre[b];
        regTrimestre[b] = tmpBool;
        tmpDbl = regTotal[a];
        regTotal[a] = regTotal[b];
        regTotal[b] = tmpDbl;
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
        regFolio[pos] = siguienteFolio;
        regAlumno[pos] = nombre;
        regEdad[pos] = edad;
        regCurso[pos] = curso;
        regHorario[pos] = h;
        regSede[pos] = s;
        regNuevo[pos] = nuevo;
        regRenta[pos] = renta;
        regHermano[pos] = hermano;
        regTrimestre[pos] = trim;
        regTotal[pos] = total;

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
}