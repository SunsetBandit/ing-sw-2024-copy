module PSP43 {
    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires java.rmi;
    requires javafx.controls;
    requires javafx.graphics;
    requires jcommander;
    requires org.junit.jupiter.api;
    requires javafx.fxml;
    requires org.testng;
    requires com.google.gson;
    requires jdk.xml.dom;
    requires org.slf4j;


    exports main.java.view;
    exports main.java.server.model.card;
    exports main.java.server.remoteInterfaces to java.rmi;
    exports main.java.server.model.game;
    exports main.java.server.controller;
    exports main.java.Exceptions;
    exports main.java.server.model.player.playarea;
    //opens main.java;
    opens main.java.server.model.card;
    opens main.java.server.model.player.playarea;
}