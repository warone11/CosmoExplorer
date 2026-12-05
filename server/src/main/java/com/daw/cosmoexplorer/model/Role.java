package com.daw.cosmoexplorer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity 
@ToString 
@Getter 
@Setter 
@NoArgsConstructor
public class Role {
    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    @Id 
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public String name;

}
