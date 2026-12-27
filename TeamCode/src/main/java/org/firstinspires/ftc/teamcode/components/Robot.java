package org.firstinspires.ftc.teamcode.components;

import static org.firstinspires.ftc.teamcode.game.BioBuzzConstants.*;
import static org.firstinspires.ftc.teamcode.game.BioBuzzConstants.GameElement.*;

import android.annotation.SuppressLint;


import com.pedropathing.math.Pose;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.components.core.BaseComponent;
import org.firstinspires.ftc.teamcode.components.core.RobotContext;
import org.firstinspires.ftc.teamcode.components.core.RobotDescriptor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Robot extends BaseComponent {
    private static final double VOLTAGE_WARNING_THRESHOLD = 12.0;

    private List<LynxModule> lynxModules;

    // START COMPONENTS
    private DriveTrain driveTrain;
    private Shooter shooter;
    private Transfer transfer;
//    private Turret turret;
    // END COMPONENTS
    private int updateCount;
    private ElapsedTime initTime;
    private ElapsedTime firstUpdateTime;
    private static final String ROBOT_STATE_BLACKBOARD_KEY = "robot state";

    public Robot(OpMode opMode){
        this(opMode, false);
    }

    public Robot(OpMode opMode, boolean alliance) {
        super(createRobotContext(opMode, alliance));

        this.lynxModules = hardwareMap.getAll(LynxModule.class);

        // START COMPONENTS
        driveTrain = new DriveTrain(context);
        transfer = new Transfer(context);
//        turret = new Turret(context);
        shooter = new Shooter(context);
        // END COMPONENTS

        addSubComponents(driveTrain, transfer, shooter);
    }

    public RobotContext getRobotContext() {
        return context;
    }

    @Override
    public void init() {
        super.init();

        double voltage = computeBatteryVoltage();
        if (voltage < VOLTAGE_WARNING_THRESHOLD) {
            telemetry.addLine("LOW BATTERY WARNING");
            telemetry.addLine("My battery is low and it's getting dark -Opportunity");
        }

        // Set the caching mode for reading values from Lynx components to manual. This means that when reading values
        // like motor positions, the code will grab all values at once instead of one at a time. It will also keep
        // these values and not update them until a manual call is made to clear the cache. We do this once per loop
        // in the Robot's update method.

        for (LynxModule module : lynxModules) {
            //module.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
            module.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }

        telemetry.addLine("Robot is initialized");
        telemetry.update();
        initTime = new ElapsedTime();
    }

    @SuppressLint("DefaultLocale")
    @Override
    public void update() {
        if (updateCount == 0) {
            firstUpdateTime = new ElapsedTime();
            onStart();
        }

        // Compute and print the updates per second
        computeUpdatesPerSecond();

        // Clear the bulk cache so that new values will be read for each component
        for (LynxModule lynxModule : lynxModules) {
            lynxModule.clearBulkCache();
        }

        // Allow all the subcomponents to do their work.
        super.update();

        // Update telemetry once per iteration after all components have been called.
//        telemetry.update(ftcTelemetry);
        telemetry.update();
    }

    public void onStart() {
        telemetry.clear();
    }

    public Pose getPose() {
        return this.driveTrain.getFollower().pose();
    }
    public void setPose(Pose pose) {this.driveTrain.setPos(pose);}
    public Pose getTargetGoal() {
        Pose location = this.getPose();
        if (context.alliance) { // if blue
            if (location.y() < 72)
                return blueHive1;
            else
                return blueHive2;
        } else {
            if (location.y() < 72)
                return redHive1;
            else
                return redHive2;
        }
    }
    public List<GameElement> getHeldElements() {
        //TODO: implement with color sensor and transfer
        List<GameElement> gameElements = new ArrayList<>();
        gameElements.add(POLLEN);
        return gameElements;
    }

    @SuppressLint("DefaultLocale")
    private void computeUpdatesPerSecond() {
        updateCount++;

        double updatesPerSecond = updateCount / firstUpdateTime.seconds();
        telemetry.addData("Updates / sec", String.format("%.1f", updatesPerSecond));
    }

    /**
     * creates a robot context for component creation
     * @param opMode current opMode running
     * @param alliance false for red; true for blue
     */
    public static RobotContext createRobotContext(OpMode opMode, boolean alliance){
        return new RobotContext(
                opMode,
                new RobotDescriptor(),
                alliance
        );
    }

    public static RobotContext createRobotContext(OpMode opMode){
        return createRobotContext(opMode, true);
    }

    public void waitForCommandsToFinish() {
        waitForCommandsToFinish(Double.MAX_VALUE);
    }

    public void waitForCommandsToFinish(double maxTime) {
        // While the components are busy trying to execute a command, keep looping and giving
        // each of them a chance to update.
        ElapsedTime time = new ElapsedTime();
        while (!isStopRequested() && isBusy() && time.seconds() < maxTime) {
            update();
        }
    }

    public DriveTrain getDriveTrain() {
        return driveTrain;
    }
    public Shooter getShooter() {
        return shooter;
    }
    public Transfer getTransfer(){
        return transfer;
    }
//    public Turret getTurret() {return turret;}
    public Telemetry getTelemetry(){return telemetry;}


    private double computeBatteryVoltage() {
        double result = Double.POSITIVE_INFINITY;
        for (VoltageSensor sensor : hardwareMap.voltageSensor) {
            double voltage = sensor.getVoltage();
            if (voltage > 0) {
                result = Math.min(result, voltage);
            }
        }
        return result;
    }

    public static class RobotState {
        private RobotContext robotContext;
        private Pose robotPose;
        private List<GameElement> heldBalls;
        // eventually add turret pose here
        public RobotState(RobotContext robotContext, Pose robotPose, List<GameElement> heldBalls){
            this.robotContext = robotContext;
            this.robotPose = robotPose;
            this.heldBalls = heldBalls;
        }

        public RobotContext robotContext(){
            return robotContext;
        }

        public Pose robotPose(){
            return robotPose;
        }

        public List<GameElement> heldBalls() {
            return heldBalls;
        }
    }

    public void saveStateToBlackboard(HashMap<String, Object> blackboard) {
        blackboard.put(ROBOT_STATE_BLACKBOARD_KEY, new RobotState(
                this.getRobotContext(),
                this.getPose(),
                this.getHeldElements()
        ));
    }

    public void readStateFromBlackboard(HashMap<String, Object> blackboard) {
        Object data = blackboard.get(Robot.ROBOT_STATE_BLACKBOARD_KEY);
        if (data instanceof RobotState) {
            RobotState state = (RobotState) data;
            loadFromState(state);
        } else {
            throw new IllegalArgumentException("Blackboard robot state not found");
        }
    }
    public void loadFromState(RobotState state) {
        this.context = state.robotContext();
        this.driveTrain.getFollower().setPose(state.robotPose());
        //TODO: actually implement the held elements and any other saved variables
    }


}
