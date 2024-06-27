package main.java;

import main.java.client.RMI.ClientMainRMI;
import main.java.client.TCP.ClientMainTCP;
import main.java.server.ServerMain;
import main.java.view.GUI;

public class GameLaunch {
    public static void main(String[] args) {
        if (args.length < 4) {
            System.err.println("Start server: java CodexNaturalis -s <server ip> <portRMI> <portTCP>\nStart client: java CodexNaturalis <-cli or -gui> <-rmi or -tcp> <server ip> <port>\n");
            System.exit(1);
        }

        switch (args[0]){
            case "-s":
                if(args.length>4) { System.err.println("Too many arguments."); System.exit(1); }
                ServerMain.main(args);
                break;
            case "-cli":
                if(args.length>4){
                    System.err.println("Too many arguments.");
                    System.exit(1);
                }else{

                        if(args[1].equals("-rmi")){
                            ClientMainRMI.main(args);
                        }else{
                            ClientMainTCP.main(args);
                        }

                }
                break;
            case "-gui":
                if(args.length>4){
                    System.err.println("Too many arguments.");
                    System.exit(1);
                }else{
                    GUI.launch(args);
                }
                break;
            default:
                System.err.println("Invalid arguments.");
                System.exit(1);
        }
    }
}
