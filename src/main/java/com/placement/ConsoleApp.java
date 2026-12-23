package com.placement;

import com.placement.exception.AppException;
import com.placement.model.*;
import com.placement.service.*;
import java.util.Scanner;


public class ConsoleApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AuthService auth = new AuthService();
        JobService jobs = new JobService();
        ApplicationService apps = new ApplicationService();
        try {
            System.out.print("Email: ");    String email = sc.nextLine();
            System.out.print("Password: "); String pass = sc.nextLine();
            User user = auth.login(email, pass);
            System.out.println("Welcome " + user.getName() + " [" + user.getRole() + "] -> " + user.getDashboardPath());
            if (!(user instanceof Student)) { System.out.println("Console demo is for students."); return; }
            Student s = (Student) user;
            while (true) {
                System.out.println("\n1) List jobs  2) Apply  3) My applications  0) Exit");
                String c = sc.nextLine();
                try {
                    if (c.equals("1")) {
                        for (Job j : jobs.search(null, "salary"))
                            System.out.printf("#%d %s @ %s | %.1f LPA | minCGPA %.1f | %s%n",
                                    j.getId(), j.getTitle(), j.getCompanyName(), j.getPackageLpa(), j.getMinCgpa(), j.getBranchSet());
                    } else if (c.equals("2")) {
                        System.out.print("Job id: ");
                        apps.apply(s, Integer.parseInt(sc.nextLine()));
                        System.out.println("Applied!");
                    } else if (c.equals("3")) {
                        for (Application a : apps.getByStudent(s.getId()))
                            System.out.println(a.getJobTitle() + " @ " + a.getCompanyName() + " -> " + a.getStatus());
                    } else if (c.equals("0")) return;
                } catch (AppException | NumberFormatException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (AppException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
