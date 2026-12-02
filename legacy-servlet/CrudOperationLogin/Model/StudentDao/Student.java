package CrudOperationLogin.Model.StudentDao;

public class Student {
	private int id;
	private String name;
	private String email;
	private String contact;
	private String password;
	private String department;
	private String course;
	private int year;
	private int age;
	private String address;
	private String status;


	public Student(int id, String name, String email, String contact, String password, String department, String course,
			int year, int age, String address, String status) {
		super();
		this.id = id;
		this.name = name;
		this.email = email;
		this.contact = contact;
		this.password = password;
		this.department = department;
		this.course = course;
		this.year = year;
		this.age = age;
		this.address = address;
		this.status = status;
	}
	public Student(int id, String name, String email, String contact, String department, String course, int year,
			int age, String address, String status) {
		super();
		this.id = id;
		this.name = name;
		this.email = email;
		this.contact = contact;
		this.department = department;
		this.course = course;
		this.year = year;
		this.age = age;
		this.address = address;
		this.status = status;
	}
	public Student(int id, String name, String email, String contact, String password, String department, String course,
			int year, int age, String address) {
		super();
		this.id = id;
		this.name = name;
		this.email = email;
		this.contact = contact;
		this.password = password;
		this.department = department;
		this.course = course;
		this.year = year;
		this.age = age;
		this.address = address;
	}



	public Student(String name, String email, String contact, String password, String department, String course,
			int year, int age, String address, String status) {
		super();
		this.name = name;
		this.email = email;
		this.contact = contact;
		this.password = password;
		this.department = department;
		this.course = course;
		this.year = year;
		this.age = age;
		this.address = address;
		this.status = status;
	}



	public Student(String email, String password, String status) {
		super();
		this.email = email;
		this.password = password;
		this.status = status;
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
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getDepartment() {
		return department;
	}
	public void setDepartment(String department) {
		this.department = department;
	}
	public String getCourse() {
		return course;
	}
	public void setCourse(String course) {
		this.course = course;
	}
	public int getYear() {
		return year;
	}
	public void setYear(int year) {
		this.year = year;
	}
	public int getAge() {
		return age;
	}
	public void setAge(int age) {
		this.age = age;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}

}
