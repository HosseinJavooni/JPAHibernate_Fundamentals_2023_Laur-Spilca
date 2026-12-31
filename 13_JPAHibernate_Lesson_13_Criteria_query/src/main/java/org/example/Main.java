package org.example;

import jakarta.persistence.*;
import jakarta.persistence.criteria.*;
import org.example.entity.Student;
import org.example.persistence.CustomPersistenceUnitInfo;
import org.hibernate.jpa.HibernatePersistenceProvider;
import org.hibernate.sql.Restriction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        Map<String,Object> properties = new HashMap<>();

        /**
         * These properties can be introduced in getProperties() method in PersistenceUnitInfo interface
         * implementation (here in org.org.example.org.persistence.CustomPersistenceUnitInfo class)
         */
        properties.put("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.show_sql", "true");
//        properties.put("hibernate.format_sql", "true");

        // With Class config file in the project:
        EntityManagerFactory entityManagerFactory = new HibernatePersistenceProvider().createContainerEntityManagerFactory(new CustomPersistenceUnitInfo(), properties);
        // Represent the context of Hibernate (Like the context of Spring Framework)
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {

            CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();

            System.out.println("============================Simple Select===========================");

            CriteriaQuery<Student> criteriaQuery = criteriaBuilder.createQuery(Student.class);
            criteriaQuery.from(Student.class);
            TypedQuery<Student> query = entityManager.createQuery(criteriaQuery);
            List<Student> resultList = query.getResultList();
            resultList.forEach(System.out::println);

            System.out.println("============================Select Just one field===========================");

            CriteriaQuery<String> criteriaQuery2 = criteriaBuilder.createQuery(String.class);
            Root<Student> studentRoot2 = criteriaQuery2.from(Student.class);
            criteriaQuery2.select(studentRoot2.get("name"));
            TypedQuery<String> query2 = entityManager.createQuery(criteriaQuery2);
            List<String> resultList2 = query2.getResultList();
            resultList2.forEach(System.out::println);

            System.out.println("============================Select Multiple field with Tuple===========================");

            CriteriaQuery<Tuple> criteriaQuery3 = criteriaBuilder.createQuery(Tuple.class);
            Root<Student> studentRoot3 = criteriaQuery3.from(Student.class);
            criteriaQuery3
                    .multiselect(studentRoot3.get("name"), studentRoot3.get("age"))
//                    .orderBy(criteriaBuilder.desc(studentRoot3.get("age")))
                    .where(criteriaBuilder.lt(studentRoot3.get("age"), 30))
            ;
            TypedQuery<Tuple> query3 = entityManager.createQuery(criteriaQuery3);
            List<Tuple> resultList3 = query3.getResultList();
            resultList3.forEach(tuple -> {
                System.out.println(tuple.get(0) + " | " + tuple.get(1));
            });

            System.out.println("============================Select Multiple field with Object[]===========================");

            CriteriaQuery<Object[]> criteriaQuery4 = criteriaBuilder.createQuery(Object[].class);
            Root<Student> studentRoot4 = criteriaQuery4.from(Student.class);
            Predicate condition = criteriaBuilder.gt(studentRoot4.get("age"), 20);
            Predicate condition2 = criteriaBuilder.lessThanOrEqualTo(studentRoot4.get("age"), 50);
            Predicate condition3 = criteriaBuilder.or(condition, condition2);
            Predicate condition4 = criteriaBuilder.and(condition, condition2);
            criteriaQuery4

                    // Group by structure in criteria query:
//                    .multiselect(studentRoot4.get("name"), criteriaBuilder.sum(studentRoot4.get("age")))
//                    .groupBy(studentRoot4.get("name"))
//                    .having(criteriaBuilder.gt(criteriaBuilder.sum(studentRoot4.get("age")), 80))
                    // Group by structure in criteria query.

                    .multiselect(studentRoot4.get("name"), studentRoot4.get("age"))
//                    .where(criteriaBuilder.like(studentRoot4.get("name"), "Hossein"))
//                    .where(criteriaBuilder.gt(studentRoot4.get("age"), 30))
                    .where(condition, condition2) // One way to write the AND in the criteria query
//                    .where(condition4) // Another way to write the AND in criteria query
//                    .where(condition3) // How write the OR in criteria query
//                    .orderBy(criteriaBuilder.asc(studentRoot4.get("age")))
            ;
            TypedQuery<Object[]> query4 = entityManager.createQuery(criteriaQuery4);
            List<Object[]> resultList4 = query4.getResultList();
            resultList4.forEach(objectArray -> {
                System.out.println(objectArray[0] + " | " + objectArray[1]);
            });

            entityManager.getTransaction().begin();
            


            entityManager.getTransaction().commit();
        } finally {
            entityManager.close();
        }
    }
}