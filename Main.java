import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


class Alumno {
    private String matricula;
    private String nombre;
    private int    edad;
    private String carrera;

    public Alumno(String matricula, String nombre, int edad, String carrera) {
        this.matricula = matricula;
        this.nombre    = nombre;
        this.edad      = edad;
        this.carrera   = carrera;
    }

    public String getMatricula() { return matricula; }
    public String getNombre()    { return nombre; }
    public int    getEdad()      { return edad; }
    public String getCarrera()   { return carrera; }

    public void mostrarInfo() {
        System.out.println("Matricula: " + matricula);
        System.out.println("Nombre: "    + nombre);
        System.out.println("Edad: "      + edad);
        System.out.println("Carrera: "   + carrera);
        System.out.println("_".repeat(35));
    }
}

class Maestro {
    private int    numeroEmpleado;
    private String nombre;
    private String especialidad;

    public Maestro(int numeroEmpleado, String nombre, String especialidad) {
        this.numeroEmpleado = numeroEmpleado;
        this.nombre         = nombre;
        this.especialidad   = especialidad;
    }

    public int    getNumeroEmpleado() { return numeroEmpleado; }
    public String getNombre()         { return nombre; }
    public String getEspecialidad()   { return especialidad; }

    public void mostrarInfo() {
        System.out.println("No. Empleado: " + numeroEmpleado);
        System.out.println("Nombre: "       + nombre);
        System.out.println("Especialidad: " + especialidad);
        System.out.println("_".repeat(35));
    }
}

class Materia {
    private int    idMateria;
    private String nombreMateria;
    private int    semestre;
    private int    numeroEmpleado;

    public Materia(int idMateria, String nombreMateria, int semestre, int numeroEmpleado) {
        this.idMateria      = idMateria;
        this.nombreMateria  = nombreMateria;
        this.semestre       = semestre;
        this.numeroEmpleado = numeroEmpleado;
    }

    public int    getIdMateria()      { return idMateria; }
    public String getNombreMateria()  { return nombreMateria; }
    public int    getSemestre()       { return semestre; }
    public int    getNumeroEmpleado() { return numeroEmpleado; }

    public void mostrarInfo() {
        System.out.println("  ID Materia   : " + idMateria);
        System.out.println("  Nombre       : " + nombreMateria);
        System.out.println("  Semestre     : " + semestre);
        System.out.println("  No. Empleado : " + numeroEmpleado);
        System.out.println("  " + "_".repeat(33));
    }
}

//BASE DE DATOS 

class AlumnoDB {
    private String nombreBD;

    public AlumnoDB(String nombreBD) {
        this.nombreBD = nombreBD;
    }

    public Connection conectar() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + nombreBD);
    }

    public void crearTabla() {
        String sqlAlumnos = """
            CREATE TABLE IF NOT EXISTS alumnos (
                id        INTEGER PRIMARY KEY AUTOINCREMENT,
                matricula INTEGER NOT NULL,
                nombre    TEXT    NOT NULL,
                edad      INTEGER NOT NULL,
                carrera   TEXT    NOT NULL
            )""";
        String sqlMaestros = """
            CREATE TABLE IF NOT EXISTS maestros (
                id               INTEGER PRIMARY KEY AUTOINCREMENT,
                numero_empleado  INTEGER NOT NULL UNIQUE,
                nombre           TEXT    NOT NULL,
                especialidad     TEXT    NOT NULL
            )""";
        String sqlMaterias = """
            CREATE TABLE IF NOT EXISTS materias (
                id_materia      INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre_materia  TEXT    NOT NULL,
                semestre        INTEGER NOT NULL,
                numero_empleado INTEGER NOT NULL,
                FOREIGN KEY (numero_empleado) REFERENCES maestros(numero_empleado)
            )""";
        String sqlAlumnoMateria = """
            CREATE TABLE IF NOT EXISTS alumno_materia (
                id         INTEGER PRIMARY KEY AUTOINCREMENT,
                matricula  INTEGER NOT NULL,
                id_materia INTEGER NOT NULL,
                FOREIGN KEY (matricula)  REFERENCES alumnos(matricula),
                FOREIGN KEY (id_materia) REFERENCES materias(id_materia)
            )""";

        try (Connection con = conectar(); Statement st = con.createStatement()) {
            con.setAutoCommit(false);
            st.execute(sqlAlumnos);
            st.execute(sqlMaestros);
            st.execute(sqlMaterias);
            st.execute(sqlAlumnoMateria);
            con.commit();
            System.out.println("Tablas creadas correctamente.");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void registrarAlumno(Alumno alumno) {
        String sql = "INSERT INTO alumnos (matricula, nombre, edad, carrera) VALUES (?, ?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, alumno.getMatricula());
            ps.setString(2, alumno.getNombre());
            ps.setInt(3,    alumno.getEdad());
            ps.setString(4, alumno.getCarrera());
            ps.executeUpdate();
            System.out.println("Alumno registrado exitosamente!\n");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Alumno> mostrarAlumnos() {
        List<Alumno> lista = new ArrayList<>();
        String sql = "SELECT matricula, nombre, edad, carrera FROM alumnos";
        try (Connection con = conectar(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                lista.add(new Alumno(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getString(4)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public void registrarMaestro(Maestro maestro) {
        String sql = "INSERT INTO maestros (numero_empleado, nombre, especialidad) VALUES (?, ?, ?)";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1,    maestro.getNumeroEmpleado());
            ps.setString(2, maestro.getNombre());
            ps.setString(3, maestro.getEspecialidad());
            ps.executeUpdate();
            System.out.println("Maestro registrado exitosamente!\n");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Maestro> mostrarMaestros() {
        List<Maestro> lista = new ArrayList<>();
        String sql = "SELECT numero_empleado, nombre, especialidad FROM maestros";
        try (Connection con = conectar(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                lista.add(new Maestro(rs.getInt(1), rs.getString(2), rs.getString(3)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public void registrarMateria(Materia mat) {
        try (Connection con = conectar()) {
            PreparedStatement check = con.prepareStatement("SELECT id FROM maestros WHERE numero_empleado = ?");
            check.setInt(1, mat.getNumeroEmpleado());
            if (!check.executeQuery().next()) {
                System.out.println("No existe un maestro con No. Empleado " + mat.getNumeroEmpleado() + ".\n");
                return;
            }
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO materias (nombre_materia, semestre, numero_empleado) VALUES (?, ?, ?)");
            ps.setString(1, mat.getNombreMateria());
            ps.setInt(2,    mat.getSemestre());
            ps.setInt(3,    mat.getNumeroEmpleado());
            ps.executeUpdate();
            System.out.println("Materia registrada exitosamente.\n");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public List<Materia> mostrarMaterias() {
        List<Materia> lista = new ArrayList<>();
        String sql = "SELECT id_materia, nombre_materia, semestre, numero_empleado FROM materias";
        try (Connection con = conectar(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                lista.add(new Materia(rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getInt(4)));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public void inscribirAlumnoMateria(String matricula, int idMateria) {
        try (Connection con = conectar()) {
            PreparedStatement ps;

            ps = con.prepareStatement("SELECT id FROM alumnos WHERE matricula = ?");
            ps.setString(1, matricula);
            if (!ps.executeQuery().next()) {
                System.out.println("No existe alumno con matricula " + matricula + ".\n"); return;
            }
            ps = con.prepareStatement("SELECT id_materia FROM materias WHERE id_materia = ?");
            ps.setInt(1, idMateria);
            if (!ps.executeQuery().next()) {
                System.out.println("No existe materia con ID " + idMateria + ".\n"); return;
            }
            ps = con.prepareStatement("SELECT id FROM alumno_materia WHERE matricula = ? AND id_materia = ?");
            ps.setString(1, matricula); ps.setInt(2, idMateria);
            if (ps.executeQuery().next()) {
                System.out.println("El alumno ya esta inscrito en esa materia.\n"); return;
            }
            ps = con.prepareStatement("INSERT INTO alumno_materia (matricula, id_materia) VALUES (?, ?)");
            ps.setString(1, matricula); ps.setInt(2, idMateria);
            ps.executeUpdate();
            System.out.println("Alumno inscrito exitosamente.\n");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public Object[] buscarMateriaAlumno(String matricula) {
        try (Connection con = conectar()) {
            PreparedStatement ps = con.prepareStatement("SELECT nombre FROM alumnos WHERE matricula = ?");
            ps.setString(1, matricula);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return new Object[]{null, new ArrayList<>()};
            String nombreAlumno = rs.getString(1);
            ps = con.prepareStatement("""
                SELECT mat.nombre_materia, mae.nombre
                FROM alumno_materia am
                JOIN materias mat ON am.id_materia = mat.id_materia
                JOIN maestros mae ON mat.numero_empleado = mae.numero_empleado
                WHERE am.matricula = ?""");
            ps.setString(1, matricula);
            rs = ps.executeQuery();
            List<String[]> resultados = new ArrayList<>();
            while (rs.next()) resultados.add(new String[]{rs.getString(1), rs.getString(2)});
            return new Object[]{nombreAlumno, resultados};
        } catch (SQLException e) { e.printStackTrace(); return new Object[]{null, new ArrayList<>()}; }
    }

    public Object[] buscarMateriaMaestro(int numeroEmpleado) {
        try (Connection con = conectar()) {
            PreparedStatement ps = con.prepareStatement("SELECT nombre FROM maestros WHERE numero_empleado = ?");
            ps.setInt(1, numeroEmpleado);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return new Object[]{null, new ArrayList<>()};
            String nombreMaestro = rs.getString(1);
            ps = con.prepareStatement("SELECT nombre_materia FROM materias WHERE numero_empleado = ?");
            ps.setInt(1, numeroEmpleado);
            rs = ps.executeQuery();
            List<String> resultados = new ArrayList<>();
            while (rs.next()) resultados.add(rs.getString(1));
            return new Object[]{nombreMaestro, resultados};
        } catch (SQLException e) { e.printStackTrace(); return new Object[]{null, new ArrayList<>()}; }
    }

    public Object[] buscarAlumnoMaterias(int idMateria) {
        try (Connection con = conectar()) {
            PreparedStatement ps = con.prepareStatement("""
                SELECT mat.nombre_materia, mae.nombre
                FROM materias mat
                JOIN maestros mae ON mat.numero_empleado = mae.numero_empleado
                WHERE mat.id_materia = ?""");
            ps.setInt(1, idMateria);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return new Object[]{null, null, new ArrayList<>()};
            String nombreMateria = rs.getString(1);
            String nombreMaestro = rs.getString(2);
            ps = con.prepareStatement("""
                SELECT a.nombre
                FROM alumno_materia am
                JOIN alumnos a ON am.matricula = a.matricula
                WHERE am.id_materia = ?""");
            ps.setInt(1, idMateria);
            rs = ps.executeQuery();
            List<String> resultados = new ArrayList<>();
            while (rs.next()) resultados.add(rs.getString(1));
            return new Object[]{nombreMateria, nombreMaestro, resultados};
        } catch (SQLException e) { e.printStackTrace(); return new Object[]{null, null, new ArrayList<>()}; }
    }
}

// MENU 

public class Main {

    static final String  NOMBRE_BD = "alumnos.db";
    static Scanner sc = new Scanner(System.in);

    static void registrarAlumno(AlumnoDB bd) {
        System.out.println("\nREGISTRAR ALUMNO");
        System.out.println("-".repeat(20));
        System.out.print("Matricula: ");        String matricula = sc.nextLine();
        System.out.print("Nombre: ");           String nombre    = sc.nextLine();
        System.out.print("Edad: ");             int    edad      = Integer.parseInt(sc.nextLine());
        System.out.print("Ingrese la carrera: "); String carrera = sc.nextLine();
        bd.registrarAlumno(new Alumno(matricula, nombre, edad, carrera));
    }

    static void mostrarAlumnos(AlumnoDB bd) {
        System.out.println("\nLISTA DE ALUMNOS");
        List<Alumno> alumnos = bd.mostrarAlumnos();
        if (alumnos.isEmpty()) System.out.println("Aun no hay alumnos en el sistema...");
        else for (Alumno a : alumnos) a.mostrarInfo();
    }

    static void registrarMaestro(AlumnoDB bd) {
        System.out.println("\nREGISTRAR MAESTRO");
        System.out.println("-".repeat(20));
        System.out.print("No. Empleado: ");  int    numEmp = Integer.parseInt(sc.nextLine());
        System.out.print("Nombre: ");        String nombre = sc.nextLine();
        System.out.print("Especialidad: ");  String esp    = sc.nextLine();
        bd.registrarMaestro(new Maestro(numEmp, nombre, esp));
    }

    static void mostrarMaestros(AlumnoDB bd) {
        System.out.println("\nLISTA DE MAESTROS");
        List<Maestro> lista = bd.mostrarMaestros();
        if (lista.isEmpty()) System.out.println("Aun no hay maestros en el sistema...");
        else for (Maestro m : lista) m.mostrarInfo();
    }

    static void registrarMateria(AlumnoDB bd) {
        System.out.println("\nREGISTRAR MATERIA");
        System.out.println("-".repeat(20));
        System.out.print("Nombre materia: ");          String nombreMat = sc.nextLine();
        System.out.print("Semestre: ");                int    semestre  = Integer.parseInt(sc.nextLine());
        System.out.print("No. Empleado del maestro: "); int   numEmp    = Integer.parseInt(sc.nextLine());
        bd.registrarMateria(new Materia(0, nombreMat, semestre, numEmp));
    }

    static void mostrarMaterias(AlumnoDB bd) {
        System.out.println("\nLISTA DE MATERIAS");
        List<Materia> lista = bd.mostrarMaterias();
        if (lista.isEmpty()) System.out.println("Aun no hay materias en el sistema...");
        else for (Materia m : lista) m.mostrarInfo();
    }

    static void inscribirAlumnoMateria(AlumnoDB bd) {
        System.out.print("Ingresa la matricula del alumno a inscribir: "); String matricula = sc.nextLine();
        System.out.print("Ingresa el ID de la materia: ");                 int idMateria    = Integer.parseInt(sc.nextLine());
        bd.inscribirAlumnoMateria(matricula, idMateria);
    }

    static void buscarMateriaAlumno(AlumnoDB bd) {
        System.out.print("Ingresa la matricula del alumno: ");
        String matricula = sc.nextLine();
        Object[] res = bd.buscarMateriaAlumno(matricula);
        String nombreAlumno = (String) res[0];
        if (nombreAlumno == null) { System.out.println("No existe alumno con matricula " + matricula + ".\n"); return; }
        @SuppressWarnings("unchecked") List<String[]> materiasList = (List<String[]>) res[1];
        System.out.println("\nMatricula : " + matricula);
        System.out.println("Alumno    : " + nombreAlumno);
        System.out.println("Materias que toma:");
        if (materiasList.isEmpty()) System.out.println("  (sin materias inscritas)");
        else for (String[] f : materiasList) System.out.println("  - " + f[0] + " | Maestro: " + f[1]);
        System.out.println();
    }

    static void buscarMateriaMaestro(AlumnoDB bd) {
        System.out.print("Ingresa el No. Empleado del maestro: ");
        int numEmp = Integer.parseInt(sc.nextLine());
        Object[] res = bd.buscarMateriaMaestro(numEmp);
        String nombreMaestro = (String) res[0];
        if (nombreMaestro == null) { System.out.println("No existe maestro con No. Empleado " + numEmp + ".\n"); return; }
        @SuppressWarnings("unchecked") List<String> materiasList = (List<String>) res[1];
        System.out.println("\nNo. Empleado : " + numEmp);
        System.out.println("Maestro      : " + nombreMaestro);
        System.out.println("Materias que imparte:");
        if (materiasList.isEmpty()) System.out.println("  (sin materias asignadas)");
        else for (String mat : materiasList) System.out.println("  - " + mat);
        System.out.println();
    }

    static void buscarAlumnoMaterias(AlumnoDB bd) {
        System.out.print("Ingresa el ID de la materia: ");
        int idMateria = Integer.parseInt(sc.nextLine());
        Object[] res = bd.buscarAlumnoMaterias(idMateria);
        String nombreMat = (String) res[0];
        String nombreMae = (String) res[1];
        if (nombreMat == null) { System.out.println("No existe materia con ID " + idMateria + ".\n"); return; }
        @SuppressWarnings("unchecked") List<String> alumnosList = (List<String>) res[2];
        System.out.println("\nMateria  : " + nombreMat);
        System.out.println("Maestro  : " + nombreMae);
        System.out.println("Alumnos inscritos:");
        if (alumnosList.isEmpty()) System.out.println("  (sin alumnos inscritos)");
        else for (String al : alumnosList) System.out.println("  - " + al);
        System.out.println();
    }

    public static void main(String[] args) {
        AlumnoDB bd = new AlumnoDB(NOMBRE_BD);
        bd.crearTabla();

        while (true) {
            System.out.println("\nMENU PRINCIPAL");
            System.out.println("-".repeat(20));
            System.out.println("[1]  Registrar alumno.");
            System.out.println("[2]  Mostrar alumnos.");
            System.out.println("[3]  Registrar maestro.");
            System.out.println("[4]  Mostrar maestros.");
            System.out.println("[5]  Registrar materia.");
            System.out.println("[6]  Mostrar materias.");
            System.out.println("[7]  Inscribir alumno a materia.");
            System.out.println("[8]  Buscar materias de un alumno.");
            System.out.println("[9]  Buscar materias de un maestro.");
            System.out.println("[10] Buscar alumno de una materia.");
            System.out.println("[11] Salir.");
            System.out.print("Selecciona una opcion: ");

            int op;
            try { op = Integer.parseInt(sc.nextLine()); }
            catch (NumberFormatException e) { System.out.println("Opcion invalida, intente de nuevo..."); continue; }

            if      (op == 1)  registrarAlumno(bd);
            else if (op == 2)  mostrarAlumnos(bd);
            else if (op == 3)  registrarMaestro(bd);
            else if (op == 4)  mostrarMaestros(bd);
            else if (op == 5)  registrarMateria(bd);
            else if (op == 6)  mostrarMaterias(bd);
            else if (op == 7)  inscribirAlumnoMateria(bd);
            else if (op == 8)  buscarMateriaAlumno(bd);
            else if (op == 9)  buscarMateriaMaestro(bd);
            else if (op == 10) buscarAlumnoMaterias(bd);
            else if (op == 11) { System.out.println("Saliendo...."); break; }
            else System.out.println("Opcion invalida, intente de nuevo...");
        }
    }
}

