package com.example.chezmopi.utils;

import java.io.*;

/**
 * UTIL — Saves order receipts to commandes.txt
 */
public class FileLogger {
    private static final String FILE = "commandes.txt";

    public static void save(String content) {
        try (FileWriter fw = new FileWriter(FILE, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(content);
        } catch (IOException e) {
            System.err.println("[ChezMopi] File error: " + e.getMessage());
        }
    }
}
