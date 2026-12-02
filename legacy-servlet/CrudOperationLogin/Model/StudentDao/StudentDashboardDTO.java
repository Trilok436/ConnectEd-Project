package CrudOperationLogin.Model.StudentDao;

import java.util.List;

import CrudOperationLogin.Model.Appointment.Appointment;
import CrudOperationLogin.Model.Teacher.Teacher;

public class StudentDashboardDTO {
	private List<Teacher> teacher;
	private List<Appointment> appointment;
	
	public StudentDashboardDTO() {
		super();
	}
	public StudentDashboardDTO(List<Teacher> teacher, List<Appointment> appointment) {
		super();
		this.teacher = teacher;
		this.appointment = appointment;
	}
	public List<Teacher> getTeacher() {
		return teacher;
	}
	public void setTeacher(List<Teacher> teacher) {
		this.teacher = teacher;
	}
	public List<Appointment> getAppointment() {
		return appointment;
	}
	public void setAppointment(List<Appointment> appointment) {
		this.appointment = appointment;
	}
	
}
