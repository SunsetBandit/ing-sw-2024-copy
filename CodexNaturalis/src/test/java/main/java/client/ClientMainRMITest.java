package main.java.client;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.InputMismatchException;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ClientMainRMITest {


    @Test
    void testSetId() {
        while (true) {

            try {
                Scanner s = new Scanner(System.in);
                System.out.println("Insert coordinates x,y:");

                 int X = Integer.parseInt(s.nextLine().trim());

                break;
            } catch (Exception e) {
                System.out.println(e.getMessage());
                e.printStackTrace();
            }
        }
    }
}

