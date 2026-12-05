package com.example.workprif243rojusb.consoleimpl;

import com.example.workprif243rojusb.model.Company;
import com.example.workprif243rojusb.model.Employee;
import com.example.workprif243rojusb.model.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class UserMenuControl {
    public static void generateUserMenu(Scanner scanner, List<User> users) {
        var cmd = 0;
        while (cmd != 6) {
            System.out.println("""
                    1 - create user
                    2 - update user
                    3 - delete user
                    4 - read all users
                    6 - quit program
                    """);
            cmd = scanner.nextInt();
            scanner.nextLine();
            switch (cmd) {
                case 1:
                    System.out.println("Choose user: A/Cl/C/E");
                    var userInput = scanner.nextLine();
                    switch (userInput) {
                        case "A" -> {
                            System.out.println("Please provide info: username;psw;name;surname");
                            var info = scanner.nextLine().split(";");
                            User user = new User(info[0], info[1], info[2], info[3], true);
                            users.add(user);
                        }
                        case "Cl" -> {
                            System.out.println("Please provide info: username;password;name;surname;birthDate;phone");
                            System.out.println("Date format: yyyy-MM-dd");
                            var info = scanner.nextLine().split(";");
//                            Client client = new Client(info[0], info[1], info[2], info[3], true, LocalDate.parse(info[4]), info[5]);
//                            users.add(client);
                        }
                        case "C" -> {
                            System.out.println("Please provide info: website;companyCode");
                            var info = scanner.nextLine().split(";");

                            Company company = new Company(
                                    info[0],
                                    info[1]
                            );

                            users.add(company);

                        }
                        case "E" -> {
                            System.out.println("Please provide info: username;password;name;surname;employmentDate;tabNo");
                            System.out.println("Date format: yyyy-MM-dd");
                            var info = scanner.nextLine().split(";");

                            Employee employee = new Employee(
                                    info[0],
                                    info[1],
                                    info[2],
                                    info[3],
                                    false,
                                    LocalDate.parse(info[4]),
                                    info[5]
                            );

                            users.add(employee);

                        }
                        default -> System.out.println("Unknown user type");
                    }
                    break;
                case 6:
                    break;
                case 4:
                    for (User u : users) {
                        System.out.println(u);
                    }
                    break;
            }
        }
    }
}