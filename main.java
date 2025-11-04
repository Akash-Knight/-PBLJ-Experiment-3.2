// ====== Employee.java ======
import jakarta.persistence.*;

@Entity
@Table(name="employee")
public class Employee {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private int id;
    private String name, department;
    private double salary;

    public Employee() {}
    public Employee(String name, String dept, double salary) {
        this.name=name; this.department=dept; this.salary=salary;
    }
    public int getId(){return id;} public String getName(){return name;}
    public void setName(String name){this.name=name;}
    public String getDepartment(){return department;} public void setDepartment(String d){department=d;}
    public double getSalary(){return salary;} public void setSalary(double s){salary=s;}
}

// ====== EmployeeDAO.java ======
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public class EmployeeDAO {
    @Autowired private SessionFactory sessionFactory;

    @Transactional
    public void save(Employee e){ sessionFactory.getCurrentSession().saveOrUpdate(e); }

    @Transactional
    public Employee getById(int id){ return sessionFactory.getCurrentSession().get(Employee.class,id); }

    @Transactional
    public List<Employee> getAll(){ return sessionFactory.getCurrentSession().createQuery("from Employee",Employee.class).list(); }

    @Transactional
    public void delete(int id){
        Employee e=getById(id);
        if(e!=null) sessionFactory.getCurrentSession().delete(e);
    }
}

// ====== EmployeeService.java ======
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeeService {
    @Autowired private EmployeeDAO dao;
    public void addEmployee(Employee e){ dao.save(e); }
    public Employee getEmployee(int id){ return dao.getById(id); }
    public List<Employee> getAllEmployees(){ return dao.getAll(); }
    public void removeEmployee(int id){ dao.delete(id); }
}

// ====== AppConfig.java ======
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.hibernate5.*;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@ComponentScan("com.example")
@EnableTransactionManagement
public class AppConfig {
    @Bean public DataSource dataSource(){
        DriverManagerDataSource ds=new DriverManagerDataSource();
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");
        ds.setUrl("jdbc:mysql://localhost:3306/spring_hibernate_demo");
        ds.setUsername("root"); ds.setPassword("password"); return ds;
    }
    @Bean public LocalSessionFactoryBean sessionFactory(){
        LocalSessionFactoryBean sf=new LocalSessionFactoryBean();
        sf.setDataSource(dataSource());
        sf.setPackagesToScan("com.example");
        Properties p=new Properties();
        p.put("hibernate.dialect","org.hibernate.dialect.MySQL8Dialect");
        p.put("hibernate.hbm2ddl.auto","update");
        p.put("hibernate.show_sql","true");
        sf.setHibernateProperties(p);
        return sf;
    }
    @Bean public HibernateTransactionManager transactionManager(SessionFactory sf){
        HibernateTransactionManager tx=new HibernateTransactionManager();
        tx.setSessionFactory(sf); return tx;
    }
}

// ====== App.java ======
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import java.util.List;

public class App {
    public static void main(String[] args){
        AnnotationConfigApplicationContext context=new AnnotationConfigApplicationContext(AppConfig.class);
        EmployeeService service=context.getBean(EmployeeService.class);

        // Create
        Employee e1=new Employee("Alice","IT",5000);
        service.addEmployee(e1);

        // Read
        Employee e=service.getEmployee(e1.getId());
        System.out.println("Retrieved: "+e.getName());

        // Update
        e.setSalary(5500); service.addEmployee(e);

        // Delete
        service.removeEmployee(e.getId());

        // List all
        List<Employee> all=service.getAllEmployees();
        all.forEach(emp->System.out.println(emp.getName()));

        context.close();
    }
}
