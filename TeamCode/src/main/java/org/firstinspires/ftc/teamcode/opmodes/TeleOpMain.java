/*
 * TODO:
 * Shooter full speed
 *
 */
package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.game.Controller;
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

        // set control maps
        controlMapDriver = Map.of(
                Controller.Button.DPAD_UP, this::velocityUp,
                Controller.Button.DPAD_DOWN, this::velocityDown,
                Controller.Button.DPAD_RIGHT, this::velocityIncrementUp,
                Controller.Button.DPAD_LEFT, this::velocityIncrementDown,
                Controller.Button.SOUTH, this::shooterEnabled,
                Controller.Button.NORTH, this::setSpeed600,
                Controller.Button.EAST, this::intakeEnabled
        );
        controlMapMeta = Map.of(
                // add meta controls here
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

    // BUTTON EFFECTS
    private void shooterEnabled() {shooterOn = !shooterOn;}
    private void intakeEnabled() {manualIntake = !manualIntake;}
    private void velocityUp() {shooterSpeed += velocityIncrement;}
    private void velocityDown() {shooterSpeed -= velocityIncrement;}
    private void velocityIncrementUp() {velocityIncrement += 10;}
    private void velocityIncrementDown() {velocityIncrement -= 10;}
    private void setSpeed600() {shooterSpeed = 600;}



}