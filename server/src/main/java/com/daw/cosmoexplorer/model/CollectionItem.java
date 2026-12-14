package com.daw.cosmoexplorer.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
@Entity
@ToString 
@Getter 
@Setter 
@NoArgsConstructor
public class CollectionItem {
    @Id 
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    public Long id;
    @ManyToOne
    @JoinColumn(name="collection_id")
    public Collection collection;
    @ManyToOne
    @JoinColumn(name="favorite_id")
    public Favorite favorite;
    public CollectionItem(Collection collection, Favorite favorite) {
        this.collection = collection;
        this.favorite = favorite;
    }
    
}