package com.joaquintevez.gestormaterias;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        MateriaDAO materiaDAO = new MateriaDAO();
        ActividadDAO actividadDAO = new ActividadDAO();

        try (Scanner scanner = new Scanner(System.in)) {
            boolean ejecutando = true;

            while (ejecutando) {
                mostrarMenu();
                if (!scanner.hasNextLine()) {
                    System.out.println("\nEntrada cerrada. Saliendo del Gestor de Materias.");
                    break;
                }
                String opcion = scanner.nextLine().trim();

                try {
                    switch (opcion) {
                        case "1" -> crearMateria(scanner, materiaDAO);
                        case "2" -> listarMaterias(materiaDAO);
                        case "3" -> crearActividad(scanner, materiaDAO, actividadDAO);
                        case "4" -> listarActividades(actividadDAO);
                        case "5" -> actualizarEstadoActividad(scanner, actividadDAO);
                        case "6" -> eliminarActividad(scanner, actividadDAO);
                        case "7" -> eliminarMateria(scanner, materiaDAO);
                        case "0" -> {
                            ejecutando = false;
                            System.out.println("Saliendo del Gestor de Materias. ¡Hasta luego!");
                        }
                        default -> System.out.println("Opción inválida. Elegí un número del 0 al 7.");
                    }
                } catch (SQLException e) {
                    System.out.println("Error en base de datos: " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    System.out.println("Dato inválido: " + e.getMessage());
                } catch (IllegalStateException e) {
                    System.out.println("\n" + e.getMessage() + " Saliendo del programa.");
                    break;
                }
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n=== GESTOR DE MATERIAS ===");
        System.out.println("1. Crear materia");
        System.out.println("2. Listar materias");
        System.out.println("3. Crear actividad");
        System.out.println("4. Listar actividades");
        System.out.println("5. Actualizar estado de una actividad");
        System.out.println("6. Eliminar actividad");
        System.out.println("7. Eliminar materia");
        System.out.println("0. Salir");
        System.out.print("Elegí una opción: ");
    }

    private static void crearMateria(Scanner scanner, MateriaDAO materiaDAO) throws SQLException {
        String nombre = leerTextoObligatorio(scanner, "Nombre de la materia: ");
        String cuatrimestre = leerTextoObligatorio(scanner, "Cuatrimestre: ");

        Materia materia = materiaDAO.crear(new Materia(nombre, cuatrimestre));
        System.out.println("Materia creada con ID " + materia.getId() + ": " + materia);
    }

    private static void listarMaterias(MateriaDAO materiaDAO) throws SQLException {
        List<Materia> materias = materiaDAO.listarTodas();
        System.out.println("\n--- Materias ---");
        if (materias.isEmpty()) {
            System.out.println("No hay materias cargadas.");
            return;
        }
        for (Materia m : materias) {
            System.out.println("ID " + m.getId() + " - " + m);
        }
    }

    private static void crearActividad(Scanner scanner, MateriaDAO materiaDAO, ActividadDAO actividadDAO)
            throws SQLException {
        List<Materia> materias = materiaDAO.listarTodas();
        if (materias.isEmpty()) {
            System.out.println("Primero tenés que crear al menos una materia (opción 1).");
            return;
        }

        mostrarListaMaterias(materias);
        int materiaId = leerEnteroPositivo(scanner, "ID de la materia: ");

        Materia materia = materiaDAO.buscarPorId(materiaId);
        if (materia == null) {
            System.out.println("No existe una materia con el ID " + materiaId + ".");
            return;
        }

        String titulo = leerTextoObligatorio(scanner, "Título de la actividad: ");
        TipoActividad tipo = elegirTipoActividad(scanner);

        System.out.print("Descripción (opcional, Enter para omitir): ");
        String descripcion = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        if (descripcion.isEmpty()) {
            descripcion = null;
        }

        LocalDate fechaEntrega = leerFechaOpcional(scanner);

        Actividad actividad = new Actividad(materia, titulo, tipo, fechaEntrega, descripcion);
        actividadDAO.crear(actividad);
        System.out.println("Actividad creada con ID " + actividad.getId() + ": " + actividad);
    }

    private static void listarActividades(ActividadDAO actividadDAO) throws SQLException {
        List<Actividad> actividades = actividadDAO.listarTodas();
        System.out.println("\n--- Actividades ---");
        if (actividades.isEmpty()) {
            System.out.println("No hay actividades registradas.");
            return;
        }
        for (Actividad a : actividades) {
            System.out.println("ID " + a.getId() + " - " + a);
        }
    }

    private static void actualizarEstadoActividad(Scanner scanner, ActividadDAO actividadDAO) throws SQLException {
        List<Actividad> actividades = actividadDAO.listarTodas();
        if (actividades.isEmpty()) {
            System.out.println("No hay actividades para actualizar.");
            return;
        }

        mostrarListaActividades(actividades);
        int id = leerEnteroPositivo(scanner, "ID de la actividad a actualizar: ");
        EstadoActividad nuevoEstado = elegirEstadoActividad(scanner);

        boolean actualizada = actividadDAO.actualizarEstado(id, nuevoEstado);
        if (actualizada) {
            System.out.println("Estado actualizado a " + nuevoEstado + ".");
        } else {
            System.out.println("No se encontró ninguna actividad con el ID " + id + ".");
        }
    }

    private static void eliminarActividad(Scanner scanner, ActividadDAO actividadDAO) throws SQLException {
        List<Actividad> actividades = actividadDAO.listarTodas();
        if (actividades.isEmpty()) {
            System.out.println("No hay actividades para eliminar.");
            return;
        }

        mostrarListaActividades(actividades);
        int id = leerEnteroPositivo(scanner, "ID de la actividad a eliminar: ");

        if (!confirmarAccion(scanner, "¿Seguro que querés eliminar la actividad ID " + id + "? (s/n): ")) {
            System.out.println("Eliminación cancelada.");
            return;
        }

        boolean eliminada = actividadDAO.eliminar(id);
        if (eliminada) {
            System.out.println("Actividad eliminada.");
        } else {
            System.out.println("No se encontró ninguna actividad con el ID " + id + ".");
        }
    }

    private static void eliminarMateria(Scanner scanner, MateriaDAO materiaDAO) throws SQLException {
        List<Materia> materias = materiaDAO.listarTodas();
        if (materias.isEmpty()) {
            System.out.println("No hay materias para eliminar.");
            return;
        }

        mostrarListaMaterias(materias);
        int id = leerEnteroPositivo(scanner, "ID de la materia a eliminar: ");

        if (!confirmarAccion(scanner, "¿Seguro que querés eliminar la materia ID " + id + "? (s/n): ")) {
            System.out.println("Eliminación cancelada.");
            return;
        }

        boolean eliminada = materiaDAO.eliminar(id);
        if (eliminada) {
            System.out.println("Materia eliminada.");
        } else {
            System.out.println("No se encontró ninguna materia con el ID " + id + ".");
        }
    }

    private static void mostrarListaMaterias(List<Materia> materias) {
        System.out.println("\n--- Materias disponibles ---");
        for (Materia m : materias) {
            System.out.println("ID " + m.getId() + " - " + m);
        }
    }

    private static void mostrarListaActividades(List<Actividad> actividades) {
        System.out.println("\n--- Actividades disponibles ---");
        for (Actividad a : actividades) {
            System.out.println("ID " + a.getId() + " - " + a);
        }
    }

    private static TipoActividad elegirTipoActividad(Scanner scanner) {
        while (true) {
            System.out.println("Tipo de actividad: 1) TP  2) Examen  3) Parcial");
            System.out.print("Elegí una opción: ");
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Entrada interrumpida al elegir el tipo de actividad.");
            }
            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    return TipoActividad.TP;
                }
                case "2" -> {
                    return TipoActividad.EXAMEN;
                }
                case "3" -> {
                    return TipoActividad.PARCIAL;
                }
                default -> System.out.println("Opción inválida. Elegí 1, 2 o 3.");
            }
        }
    }

    private static EstadoActividad elegirEstadoActividad(Scanner scanner) {
        while (true) {
            System.out.println("Estado: 1) Pendiente  2) En progreso  3) Hecho");
            System.out.print("Elegí una opción: ");
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Entrada interrumpida al elegir el estado.");
            }
            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    return EstadoActividad.PENDIENTE;
                }
                case "2" -> {
                    return EstadoActividad.EN_PROGRESO;
                }
                case "3" -> {
                    return EstadoActividad.HECHO;
                }
                default -> System.out.println("Opción inválida. Elegí 1, 2 o 3.");
            }
        }
    }

    private static LocalDate leerFechaOpcional(Scanner scanner) {
        while (true) {
            System.out.print("Fecha de entrega (AAAA-MM-DD, o Enter para dejar sin fecha): ");
            if (!scanner.hasNextLine()) {
                System.out.println("\nEntrada cerrada. Se deja sin fecha.");
                return null;
            }
            String texto = scanner.nextLine().trim();
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(texto);
            } catch (DateTimeParseException e) {
                System.out.println("Formato inválido. Usá AAAA-MM-DD (ej. 2026-12-10) o dejá vacío.");
            }
        }
    }

    private static String leerTextoObligatorio(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Entrada interrumpida antes de completar el campo.");
            }
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Este campo no puede quedar vacío.");
        }
    }

    private static int leerEnteroPositivo(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Entrada interrumpida antes de ingresar el número.");
            }
            String entrada = scanner.nextLine().trim();
            try {
                int valor = Integer.parseInt(entrada);
                if (valor > 0) {
                    return valor;
                }
                System.out.println("Ingresá un número mayor que 0.");
            } catch (NumberFormatException e) {
                System.out.println("Tenés que ingresar un número entero válido.");
            }
        }
    }

    private static boolean confirmarAccion(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Entrada interrumpida antes de confirmar.");
            }
            String respuesta = scanner.nextLine().trim().toLowerCase();
            if (respuesta.equals("s") || respuesta.equals("si") || respuesta.equals("sí")) {
                return true;
            }
            if (respuesta.equals("n") || respuesta.equals("no")) {
                return false;
            }
            System.out.println("Respondé con 's' para confirmar o 'n' para cancelar.");
        }
    }
}