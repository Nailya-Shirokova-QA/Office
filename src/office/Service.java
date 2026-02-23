package office;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Service {

    private static final String DB_URL = "jdbc:h2:.\\Office";

    // ========== МЕТОДЫ ДЛЯ ОСНОВНОЙ БАЗЫ ==========

    public static void createDB() {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            createDB(con);
        } catch (SQLException e) {
            System.out.println("Ошибка SQL: " + e.getMessage());
        }
    }

    public static void addDepartment(Department d) {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            addDepartment(d, con);
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    public static void removeDepartment(Department d) {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            removeDepartment(d, con);
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    public static void addEmployee(Employee empl) {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            addEmployee(empl, con);
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    public static void removeEmployee(Employee empl) {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            removeEmployee(empl, con);
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // ========== МЕТОДЫ ДЛЯ ТЕСТОВ (С ПЕРЕДАННЫМ CONNECTION) ==========

    public static void createDB(Connection con) throws SQLException {
        Statement stm = con.createStatement();
        stm.executeUpdate("DROP TABLE Department IF EXISTS");
        stm.executeUpdate("CREATE TABLE Department(ID INT PRIMARY KEY, NAME VARCHAR(255))");
        stm.executeUpdate("INSERT INTO Department VALUES(1,'Accounting')");
        stm.executeUpdate("INSERT INTO Department VALUES(2,'IT')");
        stm.executeUpdate("INSERT INTO Department VALUES(3,'HR')");

        stm.executeUpdate("DROP TABLE Employee IF EXISTS");
        stm.executeUpdate("CREATE TABLE Employee(ID INT PRIMARY KEY, NAME VARCHAR(255), DepartmentID INT)");
        stm.executeUpdate("INSERT INTO Employee VALUES(1,'Pete',1)");
        stm.executeUpdate("INSERT INTO Employee VALUES(2,'Ann',1)");
        stm.executeUpdate("INSERT INTO Employee VALUES(3,'Liz',2)");
        stm.executeUpdate("INSERT INTO Employee VALUES(4,'Tom',2)");
        stm.executeUpdate("INSERT INTO Employee VALUES(5,'Todd',3)");
    }

    public static void addDepartment(Department d, Connection con) throws SQLException {
        PreparedStatement stm = con.prepareStatement("INSERT INTO Department VALUES(?,?)");
        stm.setInt(1, d.departmentID);
        stm.setString(2, d.getName());
        stm.executeUpdate();
    }

    public static void removeDepartment(Department d, Connection con) throws SQLException {
        PreparedStatement deleteEmployees = con.prepareStatement(
                "DELETE FROM Employee WHERE DepartmentID = ?"
        );
        deleteEmployees.setInt(1, d.departmentID);
        deleteEmployees.executeUpdate();

        PreparedStatement deleteDept = con.prepareStatement(
                "DELETE FROM Department WHERE ID = ?"
        );
        deleteDept.setInt(1, d.departmentID);
        deleteDept.executeUpdate();
    }

    public static void addEmployee(Employee empl, Connection con) throws SQLException {
        PreparedStatement stm = con.prepareStatement("INSERT INTO Employee VALUES(?,?,?)");
        stm.setInt(1, empl.getEmployeeId());
        stm.
                setString(2, empl.getName());
        stm.setInt(3, empl.getDepartmentId());
        stm.executeUpdate();
    }

    public static void removeEmployee(Employee empl, Connection con) throws SQLException {
        PreparedStatement stm = con.prepareStatement("DELETE FROM Employee WHERE ID=?");
        stm.setInt(1, empl.getEmployeeId());
        stm.executeUpdate();
    }

    // ========== ОСТАЛЬНЫЕ МЕТОДЫ ==========

    public static void executeTasks() {
        try (Connection con = DriverManager.getConnection(DB_URL)) {

            int employeeId = -1;
            String findAnnSql = "SELECT id FROM Employee WHERE name = 'Ann'";
            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(findAnnSql)) {
                if (rs.next()) {
                    employeeId = rs.getInt("id");
                }
            }

            if (employeeId != -1) {
                int hrDepartmentId = -1;
                String findHrSql = "SELECT id FROM Department WHERE name = 'HR'";
                try (Statement stmt = con.createStatement();
                     ResultSet rs = stmt.executeQuery(findHrSql)) {
                    if (rs.next()) {
                        hrDepartmentId = rs.getInt("id");
                    }
                }

                if (hrDepartmentId != -1) {
                    String updateDeptSql = "UPDATE Employee SET DepartmentID = ? WHERE id = ?";
                    try (PreparedStatement pstmt = con.prepareStatement(updateDeptSql)) {
                        pstmt.setInt(1, hrDepartmentId);
                        pstmt.setInt(2, employeeId);
                        pstmt.executeUpdate();
                    }
                }
            }

            String selectNamesSql = "SELECT id, name FROM Employee";
            String updateNameSql = "UPDATE Employee SET name = ? WHERE id = ?";
            int fixedCount = 0;

            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(selectNamesSql);
                 PreparedStatement pstmt = con.prepareStatement(updateNameSql)) {

                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");

                    if (name != null && !name.isEmpty()) {
                        char firstChar = name.charAt(0);
                        if (Character.isLowerCase(firstChar)) {
                            String correctedName = Character.toUpperCase(firstChar) + name.substring(1);
                            pstmt.setString(1, correctedName);
                            pstmt.setInt(2, id);
                            pstmt.executeUpdate();
                            fixedCount++;
                        }
                    }
                }
            }

            System.out.println("Kolichestvo ispravlennyh imyon: " + fixedCount);

            String countItSql = "SELECT COUNT(*) AS cnt FROM Employee e " +
                    "JOIN Department d ON e.DepartmentID = d.id " +
                    "WHERE d.name = 'IT'";

            try (Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery(countItSql)) {
                if (rs.next()) {
                    int itCount = rs.getInt("cnt");
                    System.out.println("Kolichestvo sotrudnikov v IT otdele: " + itCount);
                }
            }

        } catch (SQLException e) {
            System.out.println("Ошибка SQL: " + e.getMessage());
        }
    }

    public static void printITCount() {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            String sql = "SELECT COUNT(*) AS cnt FROM Employee e " +
                    "JOIN Department d ON e.DepartmentID = d.id " +
                    "WHERE d.name = 'IT'";

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            if (rs.next()) {
                int itCount = rs.
                        getInt("cnt");
                System.out.println("Количество сотрудников в IT отделе: " + itCount);
            }
        } catch (SQLException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    public static void checkResults() {
        try (Connection con = DriverManager.getConnection(DB_URL)) {
            Statement stmt = con.createStatement();

            System.out.println("=== ПРОВЕРКА РЕЗУЛЬТАТОВ ===");

            System.out.println("\n--- Отделы в базе ---");
            ResultSet rs = stmt.executeQuery("SELECT * FROM Department");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("ID") + ", Название: " + rs.getString("NAME"));
            }

            System.out.println("\n--- Сотрудники с DepartmentID удалённого отдела ---");
            rs = stmt.executeQuery("SELECT * FROM Employee WHERE DepartmentID = 2");
            if (!rs.next()) {
                System.out.println("Сотрудников нет → требование выполнено");
            } else {
                do {
                    System.out.println("ID: " + rs.getInt("ID") + ", Имя: " + rs.getString("NAME") +
                            ", DepartmentID: " + rs.getInt("DepartmentID"));
                } while (rs.next());
                System.out.println("Найдены сотрудники → требование НЕ выполнено");
            }

            System.out.println("\n--- Все сотрудники и их отделы ---");
            rs = stmt.executeQuery(
                    "SELECT e.ID, e.NAME, e.DepartmentID, d.NAME as DepName " +
                            "FROM Employee e LEFT JOIN Department d ON e.DepartmentID = d.ID"
            );
            while (rs.next()) {
                String depName = rs.getString("DepName");
                if (depName == null) {
                    System.out.println("ID: " + rs.getInt("ID") + ", Имя: " + rs.getString("NAME") +
                            ", DepartmentID: " + rs.getInt("DepartmentID") +
                            " → СОТРУДНИК БЕЗ ОТДЕЛА!");
                } else {
                    System.out.println("ID: " + rs.getInt("ID") + ", Имя: " + rs.getString("NAME") +
                            ", Отдел: " + depName);
                }
            }

            System.out.println("\n=== ИТОГ ===");
            rs = stmt.executeQuery(
                    "SELECT COUNT(*) as cnt FROM Employee WHERE DepartmentID = 2"
            );
            rs.next();
            int itEmployees = rs.getInt("cnt");

            if (itEmployees == 0) {
                System.out.println("✓ Требование ВЫПОЛНЕНО: сотрудников IT отдела нет");
            } else {
                System.out.println("✗ Требование НЕ ВЫПОЛНЕНО: осталось " + itEmployees +
                        " сотрудников IT отдела");
            }

        } catch (SQLException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
