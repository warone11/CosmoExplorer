package com.daw.cosmoexplorer.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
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
public class Favorite {
    @Id 
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    public Long id;
    @ManyToOne()
    @JoinColumn(name="user_id")
    public User user;
    @Column(nullable=false)
    public LocalDate nasaDate;
    @Column(nullable=false)
    public String title;
    // las explicaciones de la NASA superan los 255 caracteres de un varchar normal
    @Column(nullable=false, columnDefinition="TEXT")
    public String explanation;
    @Column(nullable=false, length=1024)
    public String url;
    @Column(nullable=false)
    public LocalDateTime createdAt;
    // al borrar un favorito se quitan también de las colecciones donde estaba
    @OneToMany(mappedBy="favorite", cascade = CascadeType.REMOVE)
    public List<CollectionItem> collections = new ArrayList<>();
    public void AddCollection(CollectionItem c) {
        collections.add(c);
        c.favorite=this;
    }
    
    

}
