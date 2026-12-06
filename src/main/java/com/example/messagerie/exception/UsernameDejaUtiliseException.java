package com.example.messagerie.exception; 

public class UsernameDejaUtiliseException extends RuntimeException { 

	private static final long serialVersionUID = 1L;

	public UsernameDejaUtiliseException(String message) { 

        super(message); 

    } 

} 

 