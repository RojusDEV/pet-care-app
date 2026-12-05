package com.example.workprif243rojusb.consoleimpl;

import com.example.workprif243rojusb.model.Service;
import com.example.workprif243rojusb.model.User;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
public class PetCare implements Serializable {
    private List<User> systemUsers;
    private List<Service> services;
    //Susirasau visus,kuriu reik


    public PetCare() {
        this.systemUsers = new ArrayList<>();
        this.services = new ArrayList<>();
    }
}

