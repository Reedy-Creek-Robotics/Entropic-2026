package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.components.Transfer;
import org.firstinspires.ftc.teamcode.components.Robot;
import org.firstinspires.ftc.teamcode.game.Controller;

@Disabled
public class TeleOpFiveWeeks extends OpMode {

    Robot robot;

    Transfer transfer;

    Controller controller;

    @Override
    public void init() {
        robot = new Robot(this);
        transfer = robot.getTransfer();
        controller = new Controller(gamepad1);
    }

    @Override
    public void loop() {
        robot.getDriveTrain().drive(
                controller.leftStickY(),
                controller.leftStickX(),
                controller.rightStickX()
        );

//        intake.setIntakePower(controller.rightTrigger()-controller.leftTrigger());

//        intake.setTransferPower();
    }
}
