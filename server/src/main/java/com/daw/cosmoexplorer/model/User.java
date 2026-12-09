package com.daw.cosmoexplorer.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@ToString 
@Getter 
@Setter 
@NoArgsConstructor
public class User {
    @Id 
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false, unique = true)
    public String username;
    @Column(nullable = false, unique = true)
    public String email;

    public String password;
    public boolean enabled;
    public LocalDateTime createdAt;
    @ManyToOne 
    @JoinColumn (name="role_id")
    public Role role;
    @OneToMany(mappedBy="user")
    public List<Favorite> favorites=new ArrayList<>();
    public void addFavorite(Favorite f){
        favorites.add(f);
        f.user=this;
    }
    
}
