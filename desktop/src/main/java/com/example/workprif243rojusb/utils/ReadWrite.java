package com.example.workprif243rojusb.utils;

import com.example.workprif243rojusb.consoleimpl.PetCare;
import com.example.workprif243rojusb.model.Client;
import com.example.workprif243rojusb.model.Company;
import com.example.workprif243rojusb.model.Employee;
import com.example.workprif243rojusb.model.User;

import java.io.*;
import java.util.List;

public class ReadWrite {
    public static PetCare readPetCareFromFile() {
        PetCare petCare = null;
        try(ObjectInputStream inputStream = new ObjectInputStream(new FileInputStream("data.txt"))) {
           petCare = (PetCare) inputStream.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace(); // Turi siaip eit i logus btw
        }
        return petCare;
    }

    public static void writePetCareToFile(PetCare petCare) {
        try (ObjectOutputStream objectOutputStream = new ObjectOutputStream(new FileOutputStream("data.txt"))) {
            objectOutputStream.writeObject(petCare);
        } catch (IOException e) {
            e.printStackTrace(); // Turi siaip eit i logus btw
        }
    }
    //PABAIGT 'todo'
    public static void writeUsersToFile(List<User> userList) {
        try( FileWriter fileWriter = new FileWriter("users.txt")) {
            for (User u : userList) {
                if(u instanceof Client client) {
                    fileWriter.write("CLIENT;" + client.getName() + ";" + client.getBirthDate());
                } else if(u instanceof Employee employee) {
                    fileWriter.write("EMPL;" + employee.getUsername());
                } else if(u instanceof  Company company) {

                } else {

                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //NUSKAITYTI IR ATSATYTI LINE BY LINE OBJEKTUS

}
