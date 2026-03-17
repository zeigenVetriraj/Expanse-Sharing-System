package com.splitpay.utile;

import java.util.Scanner;

public class InputUtil {
    private final static Scanner scanner = new Scanner(System.in);
    private InputUtil(){

    }

    public static Scanner getScanner(){
        return scanner;
    }
}
