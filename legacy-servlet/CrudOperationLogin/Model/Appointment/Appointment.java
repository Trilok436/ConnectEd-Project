package CrudOperationLogin.Model.Appointment;

import java.sql.Timestamp;

public class Appointment {
	private int aptmnt_Id;
	private String topic;
	private String st_Email;
	private String teacher_email;
	private Timestamp preffered_Date;
	private String status;
	private Timestamp created_at;
	private Timestamp updated_at;
	private Timestamp scheduledDate;
	
	
	public Appointment(int aptmnt_Id, String topic, String st_Email, String teacher_email, String status,
			Timestamp scheduledDate) {
		super();
		this.aptmnt_Id = aptmnt_Id;
		this.topic = topic;
		this.st_Email = st_Email;
		this.teacher_email = teacher_email;
		this.status = status;
		this.scheduledDate = scheduledDate;
	}


	public Appointment(String topic, String st_Email, String teacher_email) {
		super();
		this.topic = topic;
		this.st_Email = st_Email;
		this.teacher_email = teacher_email;
	}


	public Appointment(int aptmnt_Id, String topic, String teacher_email, Timestamp preffered_Date, String status,
			Timestamp scheduledDate) {
		super();
		this.aptmnt_Id = aptmnt_Id;
		this.topic = topic;
		this.teacher_email = teacher_email;
		this.preffered_Date = preffered_Date;
		this.status = status;
		this.scheduledDate = scheduledDate;
	}


	public Appointment(int aptmnt_Id, String topic, String st_Email, String teacher_email, String status,
			Timestamp created_at, Timestamp updated_at, Timestamp scheduledDate) {
		super();
		this.aptmnt_Id = aptmnt_Id;
		this.topic = topic;
		this.st_Email = st_Email;
		this.teacher_email = teacher_email;
		this.status = status;
		this.created_at = created_at;
		this.updated_at = updated_at;
		this.scheduledDate = scheduledDate;
	}



	
	
	public Appointment(int aptmnt_Id, String topic, String teacher_email, Timestamp preffered_Date,
			Timestamp scheduledDate, String status) {
		super();
		this.aptmnt_Id = aptmnt_Id;
		this.topic = topic;
		this.teacher_email = teacher_email;
		this.preffered_Date = preffered_Date;
		this.scheduledDate = scheduledDate;
		this.status = status;
	}
	
	
	public Appointment() {
		super();
	}


	public Appointment( String st_Email, int aptmnt_Id ,String topic, Timestamp preffered_Date, Timestamp scheduledDate,
			String status) {
		super();
		this.aptmnt_Id = aptmnt_Id;
		this.st_Email = st_Email;
		this.topic = topic;
		this.preffered_Date = preffered_Date;
		this.scheduledDate = scheduledDate;
		this.status = status;
	}
	

	public Appointment(int aptmnt_Id, String st_Email, String topic, Timestamp scheduledDate, String status) {
		super();
		this.aptmnt_Id = aptmnt_Id;
		this.st_Email = st_Email;
		this.topic = topic;
		this.scheduledDate = scheduledDate;
		this.status = status;
	}


	public Appointment(int aptmnt_Id, String st_Email, String topic, String teacher_email, Timestamp preffered_Date,
			Timestamp scheduledDate, String status) {
		super();
		this.aptmnt_Id = aptmnt_Id;
		this.st_Email = st_Email;
		this.topic = topic;
		this.teacher_email = teacher_email;
		this.preffered_Date = preffered_Date;
		this.scheduledDate = scheduledDate;
		this.status = status;
	}


	public int getAptmnt_Id() {
		return aptmnt_Id;
	}
	public Timestamp getCreated_at() {
		return created_at;
	}
	public void setCreated_at(Timestamp created_at) {
		this.created_at = created_at;
	}
	public Timestamp getUpdated_at() {
		return updated_at;
	}
	public void setUpdated_at(Timestamp updated_at) {
		this.updated_at = updated_at;
	}
	public void setAptmnt_Id(int aptmnt_Id) {
		this.aptmnt_Id = aptmnt_Id;
	}
	public String getSt_Email() {
		return st_Email;
	}
	public void setSt_Email(String st_Email) {
		this.st_Email = st_Email;
	}
	public String getTopic() {
		return topic;
	}
	public void setTopic(String topic) {
		this.topic = topic;
	}
	public String getTeacher_email() {
		return teacher_email;
	}
	public void setTeacher_email(String teacher_email) {
		this.teacher_email = teacher_email;
	}
	public Timestamp getPreffered_Date() {
		return preffered_Date;
	}
	public void setPreffered_Date(Timestamp preffered_Date) {
		this.preffered_Date = preffered_Date;
	}
	public Timestamp getScheduledDate() {
		return scheduledDate;
	}
	public void setScheduledDate(Timestamp scheduledDate) {
		this.scheduledDate = scheduledDate;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	

	
	@Override
	public String toString() {
		return "Appointment [aptmnt_Id=" + aptmnt_Id + ", st_Email=" + st_Email + ", topic=" + topic
				+ ", teacher_email=" + teacher_email + ", preffered_Date=" + preffered_Date + ", scheduledDate="
				+ scheduledDate + ", status=" + status + "]";
	}
	
}
