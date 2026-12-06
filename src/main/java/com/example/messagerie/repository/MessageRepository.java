package com.example.messagerie.repository; 
import com.example.messagerie.entity.Message;  
import com.example.messagerie.entity.Utilisateur; 
import org.springframework.data.jpa.repository.JpaRepository; 
import java.util.List;
import com.example.messagerie.entity.StatutMessage;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface MessageRepository extends JpaRepository<Message, Long> { 

    List<Message> findByExpediteurAndDestinataireOrExpediteurAndDestinataireOrderByDateEnvoiAsc( 
            Utilisateur expediteur1, 
            Utilisateur destinataire1, 
            Utilisateur expediteur2, 
            Utilisateur destinataire2 

    ); 
    @Query("""
    	    SELECT m
    	    FROM Message m
    	    WHERE m.expediteur.id = :expediteurId
    	      AND m.destinataire.id = :destinataireId
    	      AND m.statut <> :statutLu
    	    ORDER BY m.dateEnvoi ASC
    	    """)
    	List<Message> findMessagesNonLus(
    	        @Param("expediteurId") Long expediteurId,
    	        @Param("destinataireId") Long destinataireId,
    	        @Param("statutLu") StatutMessage statutLu
    	);
    

}


 