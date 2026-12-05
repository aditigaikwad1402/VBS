package com.vbs.demo.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity   // only entity's tables are made
@AllArgsConstructor  //for automatic constructors generation with or without arguments
@NoArgsConstructor
@Data                //getter or setter generation
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   //to generate unique ids automatically
    int id;
    @Column(nullable = false,unique = true)             //username shouldn't be null , username must be unique
    String username;
    @Column(nullable = false)
    String password;
    @Column(nullable = false,unique = true)
    String email;
    @Column(nullable = false)
    String name;
    @Column(nullable = false)
    String role;
    @Column(nullable = false)
    double balance;

}
