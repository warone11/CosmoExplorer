package com.daw.cosmoexplorer.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
public class Collection {
    @Id 
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    public Long id;
    public String name;
    public String description;
    @ManyToOne
    @JoinColumn(name="user_id")
    public password user;
    public LocalDateTime createdAt;
    @OneToMany(mappedBy="collection")
    public List<CollectionItem> favorites = new ArrayList<>();
    public void AddFavorite(CollectionItem f) {
        favorites.add(f);
        f.collection=this;
    }
}
