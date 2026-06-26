package org.example.dao.data;

import org.example.dao.DepartmentDAO;
import org.example.dao.EmployeeDAO;
import org.example.dao.NoteDAO;
import org.example.dao.NoteTagDAO;
import org.example.dao.SalaryReportDAO;
import org.example.dao.TagDAO;

/**
 * One-shot loader: wires every DAO and fills it with sample data.
 * Derived DAOs (NoteTagDAO, SalaryReportDAO) read through the seeded DAOs.
 */
public class SampleData {

    public final EmployeeDAO employeeDAO = new EmployeeDAO();
    public final NoteDAO noteDAO = new NoteDAO();
    public final TagDAO tagDAO = new TagDAO();
    public final DepartmentDAO departmentDAO;
    public final NoteTagDAO noteTagDAO;
    public final SalaryReportDAO salaryReportDAO;

    public SampleData() {
        EmployeeData.load(employeeDAO);
        NoteData.load(noteDAO);
        TagData.load(tagDAO);

        departmentDAO = new DepartmentDAO(employeeDAO);
        DepartmentData.load(departmentDAO);

        noteTagDAO = new NoteTagDAO(noteDAO, tagDAO);
        salaryReportDAO = new SalaryReportDAO(employeeDAO);
    }

    public static void main(String[] args) {
        SampleData data = new SampleData();
        System.out.println("Employees:   " + data.employeeDAO.count());
        System.out.println("Notes:       " + data.noteDAO.findAll().size());
        System.out.println("Tags:        " + data.tagDAO.findAll().size());
        System.out.println("Departments: " + data.departmentDAO.findAll().size());
        System.out.println("Avg salary:  " + data.salaryReportDAO.getAverageSalary());
        System.out.println("Headcount:   " + data.departmentDAO.getHeadcountByDepartment());
        System.out.println("Notes by tag:" + data.noteTagDAO.groupNotesByTagName());
    }
}
