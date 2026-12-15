package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.game.Controller;

import java.util.Map;

import org.firstinspires.ftc.teamcode.opmodes.TeleOpFramework;

@TeleOp(name = "V1 Component Test")
public class V1_Component_Test extends TeleOpFramework {
    int shooterSpeed = 0;
    boolean shooterOn = false;
    boolean gateOpen = false;


    @Override
    public void init() {
        super.init();

        // set control maps
        controlMapDriver = Map.of(
                Controller.Button.DPAD_UP, this::velocityUp,
                Controller.Button.DPAD_DOWN, this::velocityDown,
                Controller.Button.RIGHT_BUMPER, this::setGateOpen,
                Controller.Button.LEFT_BUMPER, this::setGateOpen,
                Controller.Button.SOUTH, this::shooterEnabled
        );
        controlMapMeta = Map.of(
                // add meta controls here3
        );
    }

    @Override
    public void loop() {  // update gate
        if (gateOpen) {robot.getShooter().openGate();}
        else {robot.getShooter().closeGate();}
        gateOpen = false; // reset gate for next iteration

        // set shooter speed
        robot.getShooter().setVelocity(shooterSpeed);

        double transferPower = driver.analogValue(Controller.AnalogControl.RIGHT_TRIGGER) - driver.analogValue(Controller.AnalogControl.LEFT_TRIGGER);
        robot.getTransfer().setPower(transferPower * 0.6);

        /* TELEMETRY */
        telemetry.addData("Alliance", robotContext.getAlliance());
        telemetry.addLine("Shooter On: " +  shooterOn);
        telemetry.addLine("Target TPS: " + shooterSpeed);

        super.loop();
    }

    // BUTTON EFFECTS
    private void shooterEnabled() {shooterOn = !shooterOn;}
    private void setGateOpen() {this.gateOpen = true;}
    private void velocityUp() {shooterSpeed += 100;}
    private void velocityDown() {shooterSpeed -= 100;}


}
