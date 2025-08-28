package com.vignan.hibernate.CRUD;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import java.util.List;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        // Build SessionFactory
        SessionFactory sessionFactory = new Configuration()
                .configure("hibernate.cfg.xml")
                .buildSessionFactory();

        System.out.println("Hibernate SessionFactory created successfully.");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("\nChoose an option:");
                System.out.println("1. Create");
                System.out.println("2. Read (list all)");
                System.out.println("3. Update");
                System.out.println("4. Delete");
                System.out.println("5. Exit");

                int choice;
                try {
                    choice = Integer.parseInt(scanner.nextLine().trim());
                } catch (Exception e) {
                    System.out.println("Enter a valid number.");
                    continue;
                }

                switch (choice) {
                    case 1 -> createStudent(sessionFactory, scanner);
                    case 2 -> readStudents(sessionFactory);
                    case 3 -> updateStudent(sessionFactory, scanner);
                    case 4 -> deleteStudent(sessionFactory, scanner);
                    case 5 -> {
                        sessionFactory.close();
                        System.out.println("SessionFactory closed. Exiting...");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            }
        }
    }

    private static void createStudent(SessionFactory sessionFactory, Scanner scanner) {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Branch: ");
        String branch = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        Student s = new Student();
        s.setName(name);
        s.setBranch(branch);
        s.setPhone(phone);

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.persist(s); // persist for new entity
                tx.commit();
                System.out.println("Student saved with id: " + s.getId());
            } catch (Exception e) {
                tx.rollback();
                System.err.println("Error saving student: " + e.getMessage());
            }
        }
    }

    private static void readStudents(SessionFactory sessionFactory) {
        try (Session session = sessionFactory.openSession()) {
            List<Student> list = session.createQuery("from Student", Student.class).list();
            if (list.isEmpty()) {
                System.out.println("No students found.");
            } else {
                list.forEach(System.out::println);
            }
        }
    }

    private static void updateStudent(SessionFactory sessionFactory, Scanner scanner) {
        System.out.print("Enter id to update: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Student s = session.get(Student.class, id);
                if (s == null) {
                    System.out.println("Student not found.");
                } else {
                    System.out.print("New Name (leave blank to keep): ");
                    String name = scanner.nextLine();
                    if (!name.isBlank()) s.setName(name);

                    System.out.print("New Branch (leave blank to keep): ");
                    String branch = scanner.nextLine();
                    if (!branch.isBlank()) s.setBranch(branch);

                    System.out.print("New Phone (leave blank to keep): ");
                    String phone = scanner.nextLine();
                    if (!phone.isBlank()) s.setPhone(phone);

                    session.merge(s); // updated for Hibernate 6
                    tx.commit();
                    System.out.println("Student updated.");
                }
            } catch (Exception e) {
                tx.rollback();
                System.err.println("Error updating: " + e.getMessage());
            }
        }
    }

    private static void deleteStudent(SessionFactory sessionFactory, Scanner scanner) {
        System.out.print("Enter id to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                Student s = session.get(Student.class, id);
                if (s == null) {
                    System.out.println("Student not found.");
                } else {
                    session.remove(s); // modern replacement for delete()
                    tx.commit();
                    System.out.println("Deleted student with id: " + id);
                }
            } catch (Exception e) {
                tx.rollback();
                System.err.println("Error deleting: " + e.getMessage());
            }
        }
    }
}