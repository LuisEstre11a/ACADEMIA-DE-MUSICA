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
}                                                           