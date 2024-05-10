package main.java;


import main.java.client.ClientMainRMI2;
import main.java.client.ClientMainRMI3;
import main.java.server.ServerMain;

import java.util.Scanner;

public class GameLaunch {

    public static void main(String[] args) {

        try {

            ServerMain SM = new ServerMain();
            Scanner scanner = new Scanner(System.in);
            ClientMainRMI3 CM= new ClientMainRMI3();

            if (args[0] == "Server") {

                System.out.println("Choose type of connection: TCP or RMI ");

                if (scanner.nextLine().trim().equals("TCP")) {
                    SM.startServerSocket();
                } else if (scanner.nextLine().trim().equals("RMI")) {
                    SM.startServerRMI();
                } else {
                    System.out.println("ERROR: Invalid type of connection");
                }
            }
            else if (args[0]=="CLient"){

                System.out.println("Choose type of connection: TCP or RMI ");

                if (scanner.nextLine().trim().equals("TCP")) {
                   CM.start();
                } else if (scanner.nextLine().trim().equals("RMI")) {
                    CM.start();
                } else {
                    System.out.println("ERROR: Invalid type of connection");
                }
            }
            else{
                System.exit(-1);
            }
        }
        catch (Exception e){

        }
        
        
        /* Facciamo decidere all'inizio se entrare tramie Gui o Cli poi chiediamo se far partire o il server o il client
            Tutto questo verrà scritto da terminale e facciamo si che venga passato da qui se fare cli o gui
         */



    }
}

