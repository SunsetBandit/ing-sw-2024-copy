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
The game consists of a single jar file named ```AM07-jar-with-dependencies.jar```.
This file holds both the Server, the CLI and the GUI applications, one of which can be selected when booting.
To run the jar file, use the command
```
java -jar AM07-jar-with-dependencies.jar
```
from the command line in the jar's folder.

Based on the running configuration needed, some parameters should be passed during the launch of the application, if no one is given,
the jar will start as a Server with default configuration, written in the file _HostAndPort.json_

Both server and client app can run on Unix systems (Linux, macOS) or Windows system (on Powershell, cmd and WSL).
### Run as a Server
In order to correctly run the game as a server, you need to specify:
- the ```--SERVER``` parameter
- the host ip address ```10.53.2.4```
- both the port for TCP and RMI ```4567 1999```

an example of a complete launch configuration is:
```
java -jar AM07-jar-with-dependencies.jar --SERVER 10.53.2.4 4567 1999
```
### Run as a Client
The above described procedure is very similar for the client, you have to specify:
- either ```--GUI``` or ```--CLI```, based on which graphical interface you want to use
- the type of connection, which can be ```--TCP``` ```--RMI``` 
- the server ip address ```10.53.2.4```
- the port of the server where you want to connect, such as ```4567```

below an example of a complete launch configuration:
```
java -jar AM07-jar-with-dependencies.jar --GUI --TCP 10.53.2.4 4567
```

### Useful tips
- if you are playing using the CLI view, based on the dimension of the text in the terminal it could be necessary to resize
the dimension of the terminal itself, just type on the keyboard ```CTRL + "-"``` in order to fix it. If you use MACOS, follow
terminal > settings > profiles and set the font to a smaller dimension.

## Rules
The rules of the game can be found on the [deliverables directory](https://github.com/ilboglions/IS23-AM07/blob/main/deliverables/MyShelfie_Ruleboo_ENG.pdf).

## Requirements
The game runs on ***jre version 19*** or newer, if you need to update your jre just [follow this link](https://www.oracle.com/java/technologies/downloads/).

## License
All rights to My **Shelfie** are owned by [Cranio Creations](https://www.craniocreations.it/),  which provided the graphical 
resources to be used for educational purposes only.
