package org.firstinspires.ftc.teamcode.testing;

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
                new ButtonMapping(Controller.Button.DPAD_UP, ButtonInteraction.PRESSED, this::velocityUp),
                new ButtonMapping(Controller.Button.DPAD_DOWN, ButtonInteraction.PRESSED, this::velocityDown),
                new ButtonMapping(Controller.Button.DPAD_RIGHT, ButtonInteraction.PRESSED, this::velocityIncrementUp),
                new ButtonMapping(Controller.Button.DPAD_LEFT, ButtonInteraction.PRESSED, this::velocityIncrementDown),
                new ButtonMapping(Controller.Button.SOUTH, ButtonInteraction.PRESSED, this::shooterEnabled),
                new ButtonMapping(Controller.Button.NORTH, ButtonInteraction.PRESSED, this::setSpeed600),
                new ButtonMapping(Controller.Button.EAST, ButtonInteraction.PRESSED, this::intakeEnabled)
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
            double transferPower = driver.analogValue(Controller.AnalogControl.RIGHT_TRIGGER) - driver.analogValue(Controller.AnalogControl.LEFT_TRIGGER);
            robot.getTransfer().setPower(transferPower);
        } else {
            robot.getTransfer().setPower(1.0);
        }

        if (driver.isButtonDown(Controller.Button.RIGHT_BUMPER) || driver.isButtonDown(Controller.Button.LEFT_BUMPER)) {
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



}
