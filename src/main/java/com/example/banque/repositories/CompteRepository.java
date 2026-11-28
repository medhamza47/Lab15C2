package com.example.banque.repositories;

import com.example.banque.entities.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CompteRepository extends JpaRepository<Compte, Long> {

    @Query("select coalesce(sum(c.solde), 0) from Compte c")
    double sumSoldes();
}
