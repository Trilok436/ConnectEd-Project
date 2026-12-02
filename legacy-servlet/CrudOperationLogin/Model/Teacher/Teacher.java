package CrudOperationLogin.Model.Teacher;

import java.util.Date;

public class Teacher {
	private int id;
	private String name;
	private int age;
	private String experience;
	private String degree;
	private Date joining;
	private String password;
	private String objective;
	private String subject;
	private String email;
	private String contact;
	private String photoUrl;
	private String address;
	private int salary;


	public Teacher(int id, String name) {
		super();
		this.id = id;
		this.name = name;
	}
	public Teacher(int id, String name, String experience, String degree, Date joining, String objective,
			String subject, String email, String contact, String photoUrl, String address, int salary, int age) {
		super();
		this.id = id;
		this.name = name;
		this.age = age;
		this.experience = experience;
		this.degree = degree;
		this.joining = joining;
		this.objective = objective;
		this.subject = subject;
		this.email = email;
		this.contact = contact;
		this.photoUrl = photoUrl;
		this.address = address;
		this.salary = salary;
	}
	public Teacher(int id, String name, String experience, String degree,Date joining, String objective, String subject,
			String email, String contact, String photoUrl) {
		super();
		this.id = id;
		this.name = name;
		this.experience = experience;
		this.degree = degree;
		this.joining = joining;
		this.objective = objective;
		this.subject = subject;
		this.email = email;
		this.contact = contact;
		this.photoUrl = photoUrl;
	}
	public Teacher(int id, String name, int age, String experience, String degree, Date joining, String objective,
			String subject, String email, String contact, String photoUrl, String address, int salary) {
		super();
		this.id = id;
		this.name = name;
		this.age = age;
		this.experience = experience;
		this.degree = degree;
		this.joining = joining;
		this.objective = objective;
		this.subject = subject;
		this.email = email;
		this.contact = contact;
		this.photoUrl = photoUrl;
		this.address = address;
		this.salary = salary;
	}
	public Teacher(String password, String email) {
		super();
		this.password = password;
		this.email = email;
	}
	public Teacher(String name, int age, String experience, String degree, Date joining, String password,
			String objective, String subject, String email, String contact, String photoUrl, String address,
			int salary) {
		super();
		this.name = name;
		this.age = age;
		this.experience = experience;
		this.degree = degree;
		this.joining = joining;
		this.password = password;
		this.objective = objective;
		this.subject = subject;
		this.email = email;
		this.contact = contact;
		this.photoUrl = photoUrl;
		this.address = address;
		this.salary = salary;
	}
	public Teacher(int id, String name, int age, String experience, String degree, Date joining, String password,
			String objective, String subject, String email, String contact, String photoUrl, String address,
			int salary) {
		super();
		this.id = id;
		this.name = name;
		this.age = age;
		this.experience = experience;
		this.degree = degree;
		this.joining = joining;
		this.password = password;
		this.objective = objective;
		this.subject = subject;
		this.email = email;
		this.contact = contact;
		this.photoUrl = photoUrl;
		this.address = address;
		this.salary = salary;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getAge() {
		return age;
	}
	public void setAge(int age) {
		this.age = age;
	}
	public String getExperience() {
		return experience;
	}
	public void setExperience(String experience) {
		this.experience = experience;
	}
	public String getDegree() {
		return degree;
	}
	public void setDegree(String degree) {
		this.degree = degree;
	}
	public Date getJoining() {
		return joining;
	}
	public void setJoining(Date joining) {
		this.joining = joining;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getObjective() {
		return objective;
	}
	public void setObjective(String objective) {
		this.objective = objective;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getContact() {
		return contact;
	}
	public void setContact(String contact) {
		this.contact = contact;
	}
	public String getPhotoUrl() {
		return photoUrl;
	}
	public void setPhotoUrl(String photoUrl) {
		this.photoUrl = photoUrl;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public int getSalary() {
		return salary;
	}
	public void setSalary(int salary) {
		this.salary = salary;
	}

}
