package com.example.messagerie.repository; 

import com.example.messagerie.entity.Utilisateur; 

import org.springframework.data.jpa.repository.JpaRepository; 

import java.util.Optional; 
import java.util.List;

public interface UtilisateurRepository 

        extends JpaRepository<Utilisateur, Long> { 

    Optional<Utilisateur> findByUsernameIgnoreCase(String username); 

    boolean existsByUsernameIgnoreCase(String username); 
    List<Utilisateur> findAllByOrderByUsernameAsc();

} 

 