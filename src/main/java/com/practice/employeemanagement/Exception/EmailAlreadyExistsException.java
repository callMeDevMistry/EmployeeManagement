package com.practice.employeemanagement.Exception;

public class EmailAlreadyExistsException extends Exception{
    public EmailAlreadyExistsException(String msg){
        super(msg);
    }
}
