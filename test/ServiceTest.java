import office.Department;
import office.Employee;
import office.Service;
import org.junit.jupiter.api.*;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

public class ServiceTest {

    private Connection connection;

    @BeforeEach
    public void setUp() throws SQLException {
        // Уникальная тестовая база для каждого теста
        String testDbName = "jdbc:h2:./testdb_" + System.nanoTime();
        connection = DriverManager.getConnection(testDbName);
        Service.createDB(connection);
    }

    @AfterEach
    public void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate("DROP ALL OBJECTS DELETE FILES");
            }
            connection.close();
        }
    }

    @Test
    public void testRemoveDepartmentDeletesEmployees() throws SQLException {
        int employeeCountBefore = getEmployeeCountByDepartment(2);
        assertEquals(2, employeeCountBefore);

        Service.removeDepartment(new Department(2, "IT"), connection);

        int employeeCountAfter = getEmployeeCountByDepartment(2);
        assertEquals(0, employeeCountAfter);
    }

    @Test
    public void testAddAndRemoveDepartment() throws SQLException {
        Department newDept = new Department(99, "TestDept");
        Service.addDepartment(newDept, connection);

        Employee emp = new Employee(999, "TestEmp", 99);
        Service.addEmployee(emp, connection);

        assertEquals(1, getEmployeeCountByDepartment(99));

        Service.removeDepartment(newDept, connection);

        assertEquals(0, getEmployeeCountByDepartment(99));
    }

    @Test
    public void testRemoveDepartmentWithMultipleEmployees() throws SQLException {
        Department testDept = new Department(98, "TestMulti");
        Service.addDepartment(testDept, connection);

        for (int i = 1; i <= 3; i++) {
            Employee emp = new Employee(900 + i, "TestUser" + i, 98);
            Service.addEmployee(emp, connection);
        }

        assertEquals(3, getEmployeeCountByDepartment(98));

        Service.removeDepartment(testDept, connection);

        assertEquals(0, getEmployeeCountByDepartment(98));
    }

    @Test
    public void testAddEmployee() throws SQLException {
        Employee emp = new Employee(401, "NewUser", 1);
        Service.addEmployee(emp, connection);

        int count = getEmployeeCountById(401);
        assertEquals(1, count);
    }

    @Test
    public void testRemoveEmployee() throws SQLException {
        Employee emp = new Employee(501, "ToRemove", 1);
        Service.addEmployee(emp, connection);

        int countBefore = getEmployeeCountById(501);
        assertEquals(1, countBefore);

        Service.removeEmployee(emp, connection);

        int countAfter = getEmployeeCountById(501);
        assertEquals(0, countAfter);
    }

    private int getEmployeeCountByDepartment(int deptId) {
        try (PreparedStatement stmt = connection.prepareStatement(
                "SELECT COUNT(*) FROM Employee WHERE DepartmentID = ?")) {
            stmt.setInt(1, deptId);
            ResultSet rs = stmt.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            fail("SQL Error: " + e.getMessage());
            return -1;
        }
    }

    private int getEmployeeCountById(int empId) {
        try (PreparedStatement stmt = connection.prepareStatement(
                "SELECT COUNT(*) FROM Employee WHERE ID = ?")) {
            stmt.setInt(1, empId);
            ResultSet rs = stmt.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            fail("SQL Error: " + e.getMessage());
            return -1;
        }
    }
}
