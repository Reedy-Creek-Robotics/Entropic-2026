package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Transfer;
import org.firstinspires.ftc.teamcode.components.Robot;
import org.firstinspires.ftc.teamcode.game.Controller;

@TeleOp(name="Intake/Transfer Test", group="testing")
public class IntakeTransferTest extends OpMode {

    Robot robot;

    Transfer transfer;

    Controller controllerA;
    Controller controllerB;

    @Override
    public void init() {
        robot = new Robot(this);
        robot.init();
        transfer = robot.getTransfer();
        controllerA = new Controller(gamepad1);
        controllerB = new Controller(gamepad2);
    }

    @Override
    public void loop() {
        robot.getDriveTrain().drive(
                controllerB.leftStickY(),
                controllerB.leftStickX(),
                controllerB.rightStickX()
        );

        transfer.setPower(controllerA.leftStickY());
        telemetry.addLine("Transfer Power: " + controllerA.leftStickY());
        robot.update();
    }
}
