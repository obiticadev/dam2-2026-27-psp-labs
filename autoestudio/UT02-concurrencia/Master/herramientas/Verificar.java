import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * Verificador del máster de concurrencia. Sin dependencias. Ejecutar desde Master/:
 *
 *   java herramientas/Verificar.java talleres S11     (tu intento de la sesión 11)
 *   java herramientas/Verificar.java talleres          (todas tus sesiones)
 *   java herramientas/Verificar.java soluciones        (referencias)
 *   java herramientas/Verificar.java mutantes          (valida que las pruebas detectan fallos)
 *
 * Cada escenario corre en una JVM propia con tiempo límite: un intento bloqueado no
 * bloquea al verificador. Solo se destruyen procesos creados aquí. Evidencias en
 * target/verificacion/.
 */
public class Verificar {
    private static final Path RAIZ = Path.of("").toAbsolutePath();
    private static final String BIN_JAVA = Path.of(System.getProperty("java.home"), "bin").toString();
    private static final long LIMITE_DURO_S = 20;
    private static final StringBuilder informe = new StringBuilder();
    private static Path carpetaEjecucion;
    private static int numeroProceso;

    private record Salida(int codigo, String texto) {}

    private record Veredicto(String estado, String texto) {}

    public static void main(String[] args) throws Exception {
        String modo = args.length > 0 ? args[0] : "talleres";
        String filtro = args.length > 1 ? args[1].toUpperCase() : "";
        if (!List.of("talleres", "soluciones", "mutantes").contains(modo)) {
            System.out.println("Uso: java herramientas/Verificar.java talleres|soluciones|mutantes [S01]");
            System.exit(1);
        }
        if (!Files.isDirectory(RAIZ.resolve("talleres"))) {
            System.out.println("Ejecuta el verificador desde la carpeta Master (donde están talleres/ y soluciones/).");
            System.exit(1);
        }
        String marca = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        carpetaEjecucion = RAIZ.resolve("target/verificacion/" + modo + "-" + marca);
        Files.createDirectories(carpetaEjecucion);
        linea("PSP · concurrencia · " + modo + " · " + System.getProperty("os.name") + " · Java "
                + System.getProperty("java.version"));

        List<String> sesiones = sesiones(filtro);
        if (sesiones.isEmpty()) {
            linea("No hay ninguna sesión que coincida con «" + filtro + "».");
            System.exit(1);
        }
        Map<String, Integer> cuenta = new LinkedHashMap<>();
        for (String sesion : sesiones) {
            if (modo.equals("mutantes")) {
                for (Path mutante : mutantes(sesion)) {
                    String estado = verificarMutante(sesion, mutante);
                    cuenta.merge(estado, 1, Integer::sum);
                }
            } else {
                Veredicto v = verificarSesion(sesion, fuentes(modo, sesion, null), sesion);
                cuenta.merge(v.estado(), 1, Integer::sum);
            }
        }
        linea("");
        linea("Resumen: " + cuenta);
        if (modo.equals("talleres")) {
            linea("PASS significa «Resuelto». «Comprendido» y «Dominado» los decides tú en PROGRESO.md.");
        }
        Files.writeString(carpetaEjecucion.resolve("resultado.txt"), informe, StandardCharsets.UTF_8);
        System.out.println("Evidencias en " + RAIZ.relativize(carpetaEjecucion));
        boolean malo = modo.equals("mutantes") ? cuenta.containsKey("NO DETECTADO") : cuenta.containsKey("FAIL");
        System.exit(malo ? 1 : 0);
    }

    private static List<String> sesiones(String filtro) throws IOException {
        List<String> lista = new ArrayList<>();
        try (Stream<Path> s = Files.list(RAIZ.resolve("soluciones"))) {
            s.map(p -> p.getFileName().toString()).filter(n -> n.matches("S\\d\\d-.*")).sorted()
                    .filter(n -> filtro.isEmpty() || n.toUpperCase().startsWith(filtro)).forEach(lista::add);
        }
        return lista;
    }

    private static List<Path> mutantes(String sesion) throws IOException {
        Path dir = RAIZ.resolve("herramientas/mutantes/" + sesion.substring(0, 3));
        List<Path> lista = new ArrayList<>();
        if (Files.isDirectory(dir)) {
            try (Stream<Path> s = Files.list(dir)) {
                s.filter(Files::isDirectory).sorted().forEach(lista::add);
            }
        }
        return lista;
    }

    private static List<Path> javaEn(Path dir) throws IOException {
        List<Path> lista = new ArrayList<>();
        if (Files.isDirectory(dir)) {
            try (Stream<Path> s = Files.walk(dir)) {
                s.filter(p -> p.toString().endsWith(".java")).sorted().forEach(lista::add);
            }
        }
        return lista;
    }

    /** Fuentes del ejercicio + comunes + pruebas. Un mutante sustituye archivos homónimos de la solución. */
    private static List<Path> fuentes(String modo, String sesion, Path mutante) throws IOException {
        String carpeta = modo.equals("mutantes") ? "soluciones" : modo;
        List<Path> propias = javaEn(RAIZ.resolve(carpeta).resolve(sesion).resolve("src"));
        List<Path> lista = new ArrayList<>();
        if (mutante != null) {
            List<Path> cambiados = javaEn(mutante);
            for (Path p : propias) {
                Path sustituto = null;
                for (Path c : cambiados) {
                    if (c.getFileName().equals(p.getFileName())) {
                        sustituto = c;
                    }
                }
                lista.add(sustituto == null ? p : sustituto);
            }
        } else {
            lista.addAll(propias);
        }
        lista.addAll(javaEn(RAIZ.resolve("comun/src")));
        lista.addAll(javaEn(RAIZ.resolve("herramientas/pruebas/comun")));
        lista.addAll(javaEn(RAIZ.resolve("herramientas/pruebas/" + sesion.substring(0, 3))));
        return lista;
    }

    private static String verificarMutante(String sesion, Path mutante) throws Exception {
        String nombre = sesion.substring(0, 3) + "/" + mutante.getFileName();
        Veredicto v = verificarSesion(sesion, fuentes("mutantes", sesion, mutante), nombre);
        List<String> esperados = new ArrayList<>();
        Path archivoEsperado = mutante.resolve("ESPERADO.txt");
        if (Files.exists(archivoEsperado)) {
            for (String l : Files.readAllLines(archivoEsperado, StandardCharsets.UTF_8)) {
                if (!l.isBlank()) {
                    esperados.add(l.trim());
                }
            }
        }
        List<String> ausentes = new ArrayList<>();
        for (String e : esperados) {
            if (!v.texto().contains(e)) {
                ausentes.add(e);
            }
        }
        boolean detectado = (v.estado().equals("FAIL")) && ausentes.isEmpty();
        String estado = detectado ? "DETECTADO" : "NO DETECTADO";
        linea("  → mutante " + estado + (ausentes.isEmpty() ? "" : "; falta el diagnóstico esperado: " + ausentes));
        return estado;
    }

    private static Veredicto verificarSesion(String sesion, List<Path> fuentes, String titulo) throws Exception {
        linea("");
        linea("== " + titulo);
        Path trabajo = carpetaEjecucion.resolve(titulo.replace('/', '_'));
        Path bin = trabajo.resolve("bin");
        Files.createDirectories(bin);
        List<String> compilar = new ArrayList<>(List.of(Path.of(BIN_JAVA, "javac").toString(), "-encoding", "UTF-8",
                "--release", "17", "-nowarn", "-d", bin.toString()));
        fuentes.forEach(p -> compilar.add(p.toString()));
        Salida c = ejecutar(compilar, trabajo, 120);
        if (c.codigo() != 0) {
            linea("  FAIL: no compila.");
            for (String l : c.texto().split("\\R")) {
                if (l.contains("error")) {
                    linea("    " + l.replace(RAIZ.toString(), "."));
                }
            }
            return new Veredicto("FAIL", c.texto());
        }
        String clase = "estudio." + sesion.substring(0, 3).toLowerCase() + ".Prueba" + sesion.substring(0, 3);
        String java = Path.of(BIN_JAVA, "java").toString();
        Salida lista = ejecutar(List.of(java, "-cp", bin.toString(), clase, "--lista"), trabajo, 30);
        StringBuilder todo = new StringBuilder();
        int ok = 0, fallos = 0, pendientes = 0;
        for (String escenario : lista.texto().strip().split("\\R")) {
            if (escenario.isBlank()) {
                continue;
            }
            Salida r = ejecutar(List.of(java, "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-cp", bin.toString(), clase, escenario),
                    trabajo, LIMITE_DURO_S);
            String etiqueta = switch (r.codigo()) {
                case 0 -> "ok       ";
                case 2 -> "pendiente";
                case 3 -> "BLOQUEO  ";
                default -> "FALLO    ";
            };
            if (r.codigo() == 0) {
                ok++;
            } else if (r.codigo() == 2) {
                pendientes++;
            } else {
                fallos++;
            }
            linea("  " + etiqueta + " " + escenario);
            if (r.codigo() == 1 || r.codigo() == 3 || r.codigo() < 0) {
                for (String l : r.texto().strip().split("\\R")) {
                    linea("      " + l);
                }
            }
            todo.append(r.texto()).append('\n');
        }
        String estado = fallos > 0 ? "FAIL" : pendientes > 0 ? "PENDIENTE" : "PASS";
        linea("  " + estado + " · " + ok + " correctos, " + fallos + " fallidos, " + pendientes + " pendientes");
        return new Veredicto(estado, todo.toString());
    }

    private static Salida ejecutar(List<String> orden, Path dir, long segundos) throws Exception {
        Path salida = dir.resolve("proceso-" + (++numeroProceso) + ".txt");
        Process p = new ProcessBuilder(orden).directory(dir.toFile()).redirectErrorStream(true)
                .redirectOutput(salida.toFile()).start();
        int codigo;
        if (p.waitFor(segundos, TimeUnit.SECONDS)) {
            codigo = p.exitValue();
        } else {
            p.descendants().forEach(ProcessHandle::destroyForcibly);
            p.destroyForcibly();
            p.waitFor(5, TimeUnit.SECONDS);
            Files.writeString(salida, "\nBLOQUEO: superado el límite duro de " + segundos
                    + " s; se cerró el proceso de esta prueba.\n", StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.APPEND);
            codigo = 3;
        }
        return new Salida(codigo, Files.readString(salida, StandardCharsets.UTF_8));
    }

    private static void linea(String texto) {
        informe.append(texto).append('\n');
        System.out.println(texto);
    }
}
