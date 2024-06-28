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


    exports src.main.java.view;
    exports src.main.java.server.model.card;
    exports src.main.java.server.remoteInterfaces to java.rmi;
    exports src.main.java.server.model.game;
    exports src.main.java.server.controller;
    exports src.main.java.Exceptions;
    exports src.main.java.server.model.player.playarea;
    //opens main.java;
    opens src.main.java.server.model.card;
    opens src.main.java.server.model.player.playarea;
}