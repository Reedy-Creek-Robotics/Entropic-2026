/*
 * TODO:
 * Shooter full speed
 *
 */
package org.firstinspires.ftc.teamcode.opmodes;

import static org.firstinspires.ftc.teamcode.game.BioBuzzConstants.GameElement.*;
import static org.firstinspires.ftc.teamcode.game.Controller.AnalogControl.*;
import static org.firstinspires.ftc.teamcode.game.Controller.Button.*;
import static org.firstinspires.ftc.teamcode.opmodes.TeleOpFramework.ButtonInteraction.*;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Shooter;
import org.firstinspires.ftc.teamcode.game.BioBuzzConstants;

import java.util.Arrays;
import java.util.HashMap;

import org.firstinspires.ftc.teamcode.game.BioBuzzConstants.GameElement;
import org.firstinspires.ftc.teamcode.util.DistanceUtil;
import org.firstinspires.ftc.teamcode.util.RobotFieldConversionUtil;

@TeleOp(name = "Main TeleOp")
public class TeleOpMain extends TeleOpFramework {
    boolean shooterOn = false;
    int targetVelocity;
    boolean manualIntake = true;
    GameElement ballType = POLLEN;

    @Override
    public void init() {
        super.init();

        controlMapDriver = Arrays.asList(
                new ButtonMapping(SOUTH, PRESSED, this::shooterEnabled),
                new ButtonMapping(EAST, PRESSED, this::intakeEnabled),
                new ButtonMapping(WEST, PRESSED, this::switchBall),
                new ButtonMapping(LEFT_BUMPER, DOWN, this::openGate),
                new ButtonMapping(RIGHT_BUMPER, DOWN, this::openGate),
                new ButtonMapping(START, PRESSED, this::switchAlliance),
                new ButtonMapping(OPTIONS, PRESSED, this::resetPose)
        );
        controlMapAnalogDriver = Arrays.asList(
                // insert controls here
        );
        controlMapMeta = Arrays.asList(
                // insert controls here
        );
        controlMapAnalogMeta = Arrays.asList(
                // insert controls here
        );

         this.isDriverRelative = false;

         // initialize values from blackboard
         try {
             robot.readStateFromBlackboard(blackboard);
         } catch (IllegalArgumentException e) {
             resetPose();
             robotContext.setAlliance(false);
         }
    }

    @Override
    public void loop() {
        // set intake power
        if (manualIntake) {
            double transferPower = driver.analogValue(RIGHT_TRIGGER) - driver.analogValue(LEFT_TRIGGER);
            robot.getTransfer().setPower(transferPower);
        } else {
            robot.getTransfer().setPower(1);
        }

        // set shooter velocity
        if (shooterOn) {
            double distanceToGoal = DistanceUtil.distanceBetween(robot.getPose(), robot.getTargetGoal());
            targetVelocity = Shooter.empiricalShooterVelocities(distanceToGoal, ballType);
        } else {
            targetVelocity = 0;
        }
        robot.getShooter().setVelocity(targetVelocity);

        // close the gate by default (it's reopened by button mappings later in the frame)
        robot.getShooter().closeGate();

        /* TELEMETRY */
        telemetry.addData("Alliance", robotContext.getAlliance());
        telemetry.addLine("Shooter On: " + shooterOn);
        telemetry.addLine("Target TPS: " + targetVelocity);
        telemetry.addLine("Actual TPS: " + robot.getShooter().getVelocity());
        telemetry.addLine("Gate Open: " + robot.getShooter().getGateState());
        telemetry.addLine("Believed Position" + robot.getPose());

        // run buttons and update the robot
        super.loop();
    }

    // BUTTON EFFECTS
    private void shooterEnabled() {shooterOn = ! shooterOn;}
    private void openGate() {robot.getShooter().openGate();}
    private void intakeEnabled() {manualIntake = !manualIntake;}
    private void resetPose() {robot.setPose(new Pose(36,12, Math.toRadians(270)));}
    private void switchAlliance() {robotContext.setAlliance(! robotContext.getAlliance());}
    private void switchBall() {
        if (ballType.isNectar()) {
            ballType = POLLEN;
        } else {
            ballType = BioBuzzConstants.getAllianceNectar(robotContext.getAlliance());
        }
    }
}