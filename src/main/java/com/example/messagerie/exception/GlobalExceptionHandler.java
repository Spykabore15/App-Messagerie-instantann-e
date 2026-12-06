package com.example.messagerie.exception; 

import jakarta.servlet.http.HttpServletRequest; 

import org.springframework.http.HttpStatus; 

import org.springframework.http.ResponseEntity; 

import org.springframework.validation.FieldError; 

import org.springframework.web.bind.MethodArgumentNotValidException; 

import org.springframework.web.bind.annotation.ExceptionHandler; 

import org.springframework.web.bind.annotation.RestControllerAdvice; 

import java.time.LocalDateTime; 

import java.util.LinkedHashMap; 

import java.util.Map; 

@RestControllerAdvice 

public class GlobalExceptionHandler { 

    @ExceptionHandler(UsernameDejaUtiliseException.class) 

    public ResponseEntity<ApiError> gererUsernameDejaUtilise( 

            UsernameDejaUtiliseException exception, 

            HttpServletRequest request 

    ) { 

        return construireErreur( 

                HttpStatus.CONFLICT, 

                exception.getMessage(), 

                request.getRequestURI(), 

                null 

        ); 

    } 

    @ExceptionHandler(RessourceIntrouvableException.class) 

    public ResponseEntity<ApiError> gererRessourceIntrouvable( 

            RessourceIntrouvableException exception, 

            HttpServletRequest request 

    ) { 

        return construireErreur( 

                HttpStatus.NOT_FOUND, 

                exception.getMessage(), 

                request.getRequestURI(), 

                null 

        ); 

    } 

    @ExceptionHandler(IdentifiantsInvalidesException.class) 

    public ResponseEntity<ApiError> gererIdentifiantsInvalides( 

            IdentifiantsInvalidesException exception, 

            HttpServletRequest request 

    ) { 

        return construireErreur( 

                HttpStatus.UNAUTHORIZED, 

                exception.getMessage(), 

                request.getRequestURI(), 

                null 

        ); 

    } 

    @ExceptionHandler(MethodArgumentNotValidException.class) 

    public ResponseEntity<ApiError> gererValidation( 

            MethodArgumentNotValidException exception, 

            HttpServletRequest request 

    ) { 

        Map<String, String> erreurs = new LinkedHashMap<>(); 

        for (FieldError erreur : exception.getBindingResult().getFieldErrors()) { 

            erreurs.put(erreur.getField(), erreur.getDefaultMessage()); 

        } 

        return construireErreur( 

                HttpStatus.BAD_REQUEST, 

                "Les données envoyées sont invalides", 

                request.getRequestURI(), 

                erreurs 

        ); 

    } 

    @ExceptionHandler(Exception.class) 

    public ResponseEntity<ApiError> gererErreurGenerique( 

            Exception exception, 

            HttpServletRequest request 

    ) { 

        return construireErreur( 

                HttpStatus.INTERNAL_SERVER_ERROR, 

                "Une erreur interne est survenue", 

                request.getRequestURI(), 

                null 

        ); 

    } 

    private ResponseEntity<ApiError> construireErreur( 

            HttpStatus statut, 

            String message, 

            String chemin, 

            Map<String, String> erreursValidation 

    ) { 

        ApiError erreur = new ApiError( 

                LocalDateTime.now(), 

                statut.value(), 

                statut.getReasonPhrase(), 

                message, 

                chemin, 

                erreursValidation 

        ); 

        return ResponseEntity.status(statut).body(erreur); 

    } 

} 

 