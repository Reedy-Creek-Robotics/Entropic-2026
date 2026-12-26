/*
 * TODO:
 * Shooter full speed
 *
 */
package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.game.Controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.firstinspires.ftc.teamcode.opmodes.TeleOpFramework;

@TeleOp(name = "Main TeleOp")
public class TeleOpMain extends TeleOpFramework {
    int shooterSpeed = 0;
    int velocityIncrement = 100;
    boolean shooterOn = false;
    boolean manualIntake = true;

    @Override
    public void init() {
        super.init();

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
            robot.getTransfer().setPower(transferPower * 0.6);
        } else {
            robot.getTransfer().setPower(0.6);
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

    private void saveRobotState() {
        HashMap<String, Object> board = blackboard;
    }

    // BUTTON EFFECTS
    private void shooterEnabled() {shooterOn = !shooterOn;}
    private void intakeEnabled() {manualIntake = !manualIntake;}
    private void velocityUp() {shooterSpeed += velocityIncrement;}
    private void velocityDown() {shooterSpeed -= velocityIncrement;}
    private void velocityIncrementUp() {velocityIncrement += 10;}
    private void velocityIncrementDown() {velocityIncrement -= 10;}
    private void setSpeed600() {shooterSpeed = 600;}

}