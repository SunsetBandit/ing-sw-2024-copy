package main.java.Test;

import org.junit.jupiter.api.Test;

import java.util.Scanner;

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

