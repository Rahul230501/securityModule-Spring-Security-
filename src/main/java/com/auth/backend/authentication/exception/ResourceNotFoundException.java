package com.auth.backend.authentication.exception;

public class ResourceNotFoundException extends  RuntimeException{

    public ResourceNotFoundException(String massage){
           super(massage);
    }
    public ResourceNotFoundException(){
        super("Resource not found!!");
    }
}
