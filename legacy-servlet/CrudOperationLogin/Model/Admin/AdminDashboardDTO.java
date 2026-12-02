package CrudOperationLogin.Model.Admin;

import java.util.List;

import CrudOperationLogin.Model.StudentDao.Student;
import CrudOperationLogin.Model.Teacher.Teacher;

public class AdminDashboardDTO {
	private int total_Student;
	private int total_Teacher;
	private int total_Appointments;
	private List<Student> students;
	private List<Student> pendingStudents;
	private List<Teacher> teachers;
	
	
	
	public AdminDashboardDTO() {
		super();
	}


	public AdminDashboardDTO(int total_Student, int total_Teacher, int total_Appointments, List<Student> students,
			List<Student> pendingStudents, List<Teacher> teachers) {
		super();
		this.total_Student = total_Student;
		this.total_Teacher = total_Teacher;
		this.total_Appointments = total_Appointments;
		this.students = students;
		this.pendingStudents = pendingStudents;
		this.teachers = teachers;
	}
	
	
	public int getTotal_Student() {
		return total_Student;
	}
	public void setTotal_Student(int total_Student) {
		this.total_Student = total_Student;
	}
	public int getTotal_Teacher() {
		return total_Teacher;
	}
	public void setTotal_Teacher(int total_Teacher) {
		this.total_Teacher = total_Teacher;
	}
	public int getTotal_Appointments() {
		return total_Appointments;
	}
	public void setTotal_Appointments(int total_Appointments) {
		this.total_Appointments = total_Appointments;
	}
	public List<Student> getStudents() {
		return students;
	}
	public void setStudents(List<Student> students) {
		this.students = students;
	}
	public List<Student> getPendingStudents() {
		return pendingStudents;
	}
	public void setPendingStudents(List<Student> pendingStudents) {
		this.pendingStudents = pendingStudents;
	}
	public List<Teacher> getTeachers() {
		return teachers;
	}
	public void setTeachers(List<Teacher> teachers) {
		this.teachers = teachers;
	}
	
	
	
}
