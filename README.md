# Final project of Software Engineering 2024


![Codex Naturalis Image](https://github.com/tomgalimberti/ing-sw-2024-oulbaz-galimberti-gazzola-odoardi/blob/main/Others/Codex_Naturalis.jpg)


## Authors
Politecnico di Miliano - Prof. SanPietro Section - **Group 43** 

-  **Andrea Gazzola** - [SunsetBandit](https://github.com/SunsetBandit)
- **Tommaso Galimberti** - [tomgalimberti](https://github.com/tomgalimberti)
-  **Ludovico Odoardi** - [LudovicoOdo](https://github.com/LudovicoOdo)

## Development State

| Functionality   | State          |
|-----------------|----------------|
| Model           | :green_circle: |
| Controller      | :green_circle: |
| Chat            | :green_circle: |
| Multi Game      | :green_circle: |
| Game Resiliance | :green_circle: |
| RMI             | :green_circle: |
| TCP             | :green_circle: |
| CLI             | :green_circle: |
| GUI             | :green_circle: |

## Running the game

### Run as a Server

In order to correctly run the server, you need to write the following line:
``` java -jar <file.jar> -s <ipAddress> <RMI port> <TCP port>```

An example of a complete launch configuration is:
```
java -jar myFile.jar -s 127.0.0.1 1099 5090
```
we recommend to use the ports provided in the examples.

### Run as a Client
In order to correctly run the client, you need to write the following line:

``` 
java -jar <file.jar> <-cli or -gui> <-rmi or -tcp> <serverIp> <RMI port or TCP port>
```

below two examples with a TCP and RMI client:
```
java -jar myFile.jar -cli -tcp 127.0.0.1 1099
```
```
java -jar myFile.jar -gui -rmi 127.0.0.1 5090
```

we recommend to use the ports provided in the examples.

## Tips and tricks
 - Make sure to build the project with unicode compatibility, or else emojis won't be shown correctly in the command line interface. You also need to use an emoji compatible terminal.
 - Chat messages are broadcasted by default to every player. If you want to send a message to a specific player add their nickname at the beginning of the message.
 - In the gui, you need to place the starter card in the middle of the initial grid.
 - To flip a card in the GUI, click on it.
 - Click on a tab with another player's nickname to see their card grid.
 - Did you know that the longest cat ever recorded is about 1.20 meters long?


## Rules
The rules of the game can be found at this [link](https://cdn.1j1ju.com/medias/a7/d7/66-codex-naturalis-rulebook.pdf).
