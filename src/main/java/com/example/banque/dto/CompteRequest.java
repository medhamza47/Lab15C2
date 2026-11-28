package com.example.banque.dto;

import com.example.banque.entities.TypeCompte;

public record CompteRequest(double solde, String dateCreation, TypeCompte type) {
}
