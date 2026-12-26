package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Shooter;
import org.firstinspires.ftc.teamcode.components.Robot;
import org.firstinspires.ftc.teamcode.components.core.RobotContext;
import org.firstinspires.ftc.teamcode.components.core.RobotDescriptor;
import org.firstinspires.ftc.teamcode.game.Controller;

@TeleOp(name="Shooter Test", group="testing")
public class ShooterTest extends OpMode {

    Robot robot;

    Shooter shooter;
    int velocity;
    int velocityIncrement = 100;
    boolean isOpen = true;

    Controller controllerA;
    Controller controllerB;
    @Override
    public void init() {
        robot = new Robot(this);
        shooter = robot.getShooter();
        controllerA = new Controller(gamepad1);
        controllerB = new Controller(gamepad2);
    }

    @Override
    public void loop() {
        if (controllerA.isPressed(Controller.Button.DPAD_UP)) {
            velocity += velocityIncrement;
        }
        if (controllerA.isPressed(Controller.Button.DPAD_DOWN)) {
            velocity -= velocityIncrement;
        }
        if (controllerA.isPressed(Controller.Button.DPAD_RIGHT)) {
            velocityIncrement += 10;
        }
        if (controllerA.isPressed(Controller.Button.DPAD_LEFT)) {
            velocityIncrement -= 10;
        }

        if (controllerA.isPressed(Controller.Button.NORTH)) {
            if (isOpen) {
                shooter.closeGate();
            } else {
                shooter.openGate();
            }
        }

        telemetry.addLine("Shooter Target Velocity: " + velocity);
        telemetry.addLine("Shooter Actual Velocity: " + shooter.getVelocity());
        telemetry.addLine("Gate is Open: " + isOpen);

        shooter.setVelocity(velocity);
        shooter.openGate();

        robot.update();
    }
}
