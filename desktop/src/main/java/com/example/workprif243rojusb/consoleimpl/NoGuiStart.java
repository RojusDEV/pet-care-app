package com.example.workprif243rojusb.consoleimpl;

import com.example.workprif243rojusb.model.User;
import com.example.workprif243rojusb.utils.ReadWrite;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class NoGuiStart {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        var cmd = "";

        //kai tik pasileidzia noriu is failo paleisti visus duomenis
        PetCare petCare = ReadWrite.readPetCareFromFile();
        if(petCare == null) {
            petCare = new PetCare();
        }

        //        System.out.print("please choose an option:\n"+
//                           "u - work with users\n" +
//                           "r - work with reservations\n");
        while(!cmd.equals("q")) {
            System.out.println("""
                Please choose an option:
                u - work with users
                r - work with reservations
                s - work with services
                q - quit
            """);

            cmd = scanner.nextLine();
            List<User> users = new ArrayList<>();
            switch (cmd) {
                case "u":
                    UserMenuControl.generateUserMenu(scanner, petCare.getSystemUsers());
                    break;
                case "r":
                    break;
                case "s":
                    break;
                case "q":
                    System.out.println("Byeee");
                    ReadWrite.writePetCareToFile(petCare);
                    break;
                default:
                    System.out.println("Invalid command");
            }
        }

    }
}
