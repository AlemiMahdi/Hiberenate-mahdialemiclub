package com.mahdi;

import java.sql.DriverManager;

import com.mahdi.repository.*;
import com.mahdi.service.*;
import com.mahdi.ui.MainMenu;
import com.mahdi.ui.SceneNavigator;
import com.mahdi.util.HibernateUtil;
import javafx.application.Application;

import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        System.out.println("Drivers: " + DriverManager.drivers().toList());
        HibernateUtil.getSessionFactory();
        try {
            MemberRepository memberRepository = new MemberRepositoryImpl();
            RentalRepository rentalRepository = new RentalRepositoryImpl();
            CameraRepository cameraRepository = new CameraRepositoryImpl();
            DroneRepository droneRepository = new DroneRepositoryImpl();
            GoProRepository goProRepository = new GoProRepositoryImpl();

            AppContext.memberService = new MemberService(memberRepository);
            AppContext.itemService = new ItemService(cameraRepository, droneRepository, goProRepository);
            AppContext.rentalService = new RentalService(rentalRepository, memberRepository, cameraRepository,
                    droneRepository, goProRepository);

            SceneNavigator.setStage(primaryStage);
            primaryStage.setTitle("Mahdi's Rentals");
            SceneNavigator.switchTo(new MainMenu().createScene());
            primaryStage.show();
        } catch (Exception e) {
            System.err.print("Fel vid start av applikationen" + e.getMessage());
            e.printStackTrace();
        }

    }

    public void stop() {
        System.out.println("Stänger applikationen ..");
        HibernateUtil.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
