module PSP43 {
    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires java.rmi;
    requires javafx.controls;
    requires javafx.graphics;
    requires jcommander;
    requires org.junit.jupiter.api;

    exports main.java.view;
    exports main.java.server.model.card;
    exports main.java.server.remoteInterfaces to java.rmi;
    exports main.java.server.model.game;
    exports main.java.server.controller;
    exports main.java.Exceptions;
    opens main.java;
}