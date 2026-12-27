package org.firstinspires.ftc.teamcode.testing;

import static org.firstinspires.ftc.teamcode.game.Controller.AnalogControl.*;
import static org.firstinspires.ftc.teamcode.game.Controller.Button.*;
import static org.firstinspires.ftc.teamcode.opmodes.TeleOpFramework.ButtonInteraction.*;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.game.Controller;

import java.util.Arrays;
import java.util.Map;



import org.firstinspires.ftc.teamcode.opmodes.TeleOpFramework;

@TeleOp(name = "V1 Component Test", group = "testing")
public class V1_Component_Test extends TeleOpFramework {
    int shooterSpeed = 0;
    int velocityIncrement = 100;
    int incrementIncrement = 5;
    boolean shooterOn = false;
    boolean manualIntake = true;

    @Override
    public void init() {
        super.init();

        // set control maps
        controlMapDriver = Arrays.asList(
                new ButtonMapping(DPAD_UP, PRESSED, this::velocityUp),
                new ButtonMapping(DPAD_DOWN, PRESSED, this::velocityDown),
                new ButtonMapping(DPAD_RIGHT, PRESSED, this::velocityIncrementUp),
                new ButtonMapping(DPAD_LEFT, PRESSED, this::velocityIncrementDown),
                new ButtonMapping(SOUTH, PRESSED, this::shooterEnabled),
                new ButtonMapping(NORTH, PRESSED, this::setSpeed600),
                new ButtonMapping(EAST, PRESSED, this::intakeEnabled),
                new ButtonMapping(OPTIONS, PRESSED, this::resetPose)
        );
        controlMapAnalogDriver = Arrays.asList(
                // insert controls here
        );
        controlMapMeta = Arrays.asList(
                // insert mappings here
        );
        controlMapAnalogMeta = Arrays.asList(
                // insert controls here
        );
    }

    @Override
    public void loop() {  // update gate
        // set shooter speed
        if (shooterOn) {
            robot.getShooter().setVelocity(shooterSpeed);
        } else {
            robot.getShooter().setVelocity(0);
        }

        if (manualIntake) {
            double transferPower = driver.analogValue(RIGHT_TRIGGER) - driver.analogValue(LEFT_TRIGGER);
            robot.getTransfer().setPower(transferPower);
        } else {
            robot.getTransfer().setPower(1.0);
        }

        if (driver.isButtonDown(RIGHT_BUMPER) || driver.isButtonDown(LEFT_BUMPER)) {
            robot.getShooter().openGate();
        } else {
            robot.getShooter().closeGate();
        }

        /* TELEMETRY */
        telemetry.addData("Alliance", robotContext.getAlliance());
        telemetry.addLine("Shooter On: " + shooterOn);
        telemetry.addLine("Target TPS: " + shooterSpeed);
        telemetry.addLine("Actual TPS: " + robot.getShooter().getVelocity());
        telemetry.addLine("TPS Increment: " + velocityIncrement);
        telemetry.addLine("Gate Open: " + robot.getShooter().getGateState());
        telemetry.addLine("Believed position: " + robot.getPose());

        super.loop();
    }

    // BUTTON EFFECTS
    private void shooterEnabled() {shooterOn = !shooterOn;}
    private void intakeEnabled() {manualIntake = !manualIntake;}
    private void velocityUp() {shooterSpeed += velocityIncrement;}
    private void velocityDown() {shooterSpeed -= velocityIncrement;}
    private void velocityIncrementUp() {velocityIncrement += incrementIncrement;}
    private void velocityIncrementDown() {velocityIncrement -= incrementIncrement;}
    private void setSpeed600() {shooterSpeed = 600;}
    private void resetPose() {robot.setPose(new Pose(36,12, Math.toRadians(270)));}



}
