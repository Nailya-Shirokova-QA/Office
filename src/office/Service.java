package office;

import java.sql.*;

public class Service {

    public static void createDB() {
        try (Connection con = DriverManager.getConnection("jdbc:h2:.\\Office")) {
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

        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public static void addDepartment(Department d) {
        try (Connection con = DriverManager.getConnection("jdbc:h2:.\\Office")) {
            PreparedStatement stm = con.prepareStatement("INSERT INTO Department VALUES(?,?)");
            stm.setInt(1, d.departmentID);
            stm.setString(2, d.getName());
            stm.executeUpdate();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void removeDepartment(Department d) {
        try (Connection con = DriverManager.getConnection("jdbc:h2:.\\Office")) {
            PreparedStatement stm = con.prepareStatement("DELETE FROM Department WHERE ID=?");
            stm.setInt(1, d.departmentID);
            stm.executeUpdate();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void addEmployee(Employee empl) {
        try (Connection con = DriverManager.getConnection("jdbc:h2:.\\Office")) {
            PreparedStatement stm = con.prepareStatement("INSERT INTO Employee VALUES(?,?,?)");
            stm.setInt(1, empl.getEmployeeId());
            stm.setString(2, empl.getName());
            stm.setInt(3, empl.getDepartmentId());
            stm.executeUpdate();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void removeEmployee(Employee empl) {
        try (Connection con = DriverManager.getConnection("jdbc:h2:.\\Office")) {
            PreparedStatement stm = con.prepareStatement("DELETE FROM Employee WHERE ID=?");
            stm.setInt(1, empl.getEmployeeId());
            stm.executeUpdate();
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public static void printITCount() {
        try (Connection con = DriverManager.getConnection("jdbc:h2:.\\Office")) {
            String sql = "SELECT COUNT(*) AS cnt FROM Employee e " +
                    "JOIN Department d ON e.DepartmentID = d.id " +
                    "WHERE d.name = 'IT'";

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            if (rs.next()) {
                int itCount = rs.getInt("cnt");
                System.out.println("Количество сотрудников в IT отделе: " + itCount);
            }

        } catch (SQLException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
    public static void checkResults() {
        try (Connection con = DriverManager.getConnection("jdbc:h2:.\\Office")) {
            Statement stmt = con.createStatement();

            System.out.println("=== ПРОВЕРКА РЕЗУЛЬТАТОВ ===");

            // 1. Проверяем, какие отделы остались
            System.out.println("\n--- Отделы в базе ---");
            ResultSet rs = stmt.executeQuery("SELECT * FROM Department");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("ID") + ", Название: " + rs.getString("NAME"));
            }

            // 2. Проверяем, есть ли сотрудники с ID удалённого отдела (IT - ID=2)
            System.out.println("\n--- Сотрудники с DepartmentID = 2 (IT) ---");
            rs = stmt.executeQuery("SELECT * FROM Employee WHERE DepartmentID = 2");
            if (!rs.next()) {
                System.out.println("Сотрудников с DepartmentID=2 нет → требование выполнено");
            } else {
                do {
                    System.out.println("ID: " + rs.getInt("ID") + ", Имя: " + rs.getString("NAME") +
                            ", DepartmentID: " + rs.getInt("DepartmentID"));
                } while (rs.next());
                System.out.println("Найдены сотрудники с DepartmentID=2 → требование НЕ выполнено");
            }

            // 3. Проверяем всех сотрудников и их отделы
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

            // 4. Итоговый вердикт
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
