package main.java.client;

import main.java.view.CommandLineInterface;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;

public class ClientMainSocket {

    public static void main(String[] args) {

        CommandLineInterface cli=new CommandLineInterface();
        String nickname;

        int id=0;

        try(Socket socket = new Socket("127.0.0.1", 5090);)
        {

            cli.drawStartScreen(0);
            TimeUnit.SECONDS.sleep(2);
            cli.clear();

            InputStream input = socket.getInputStream();
            OutputStream output= socket.getOutputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(input));

            Scanner s=new Scanner(System.in);

            TimeUnit.SECONDS.sleep(2);
            cli.drawStartScreen(1);




        }
        catch(Exception e){

        }

    }
}