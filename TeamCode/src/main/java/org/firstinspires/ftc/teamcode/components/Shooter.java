package org.firstinspires.ftc.teamcode.components;

import static org.firstinspires.ftc.teamcode.game.BioBuzzConstants.GameElement.*;

import android.annotation.SuppressLint;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.MotorControlAlgorithm;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.components.core.BaseComponent;
import org.firstinspires.ftc.teamcode.components.core.Command;
import org.firstinspires.ftc.teamcode.components.core.RobotContext;
import org.firstinspires.ftc.teamcode.game.BioBuzzConstants;
import org.firstinspires.ftc.teamcode.util.HardwareUtil;
import org.firstinspires.ftc.teamcode.util.LogCatUtil;
import org.firstinspires.ftc.teamcode.util.ScalingUtil;

import java.util.Arrays;

@SuppressLint("DefaultLocale")
public class Shooter extends BaseComponent {

    DcMotorEx shooter;
    Servo gate;


    // Gate values
    double gateOpenPos = 0.45;
    double gateClosePos = 0.15;
    boolean gateOpen;

    // Velocity values
    double degPerTick = 12.8571428571;
    int velocityTolerance = 50;
    private int targetVelocity;
    int holdVelocity = 600;


    ElapsedTime shootTimer;
    VoltageSensor batteryVoltageSensor;
    LogCatUtil log;
    HardwareUtil hardwareUtil;

    final static double DISTANCE_FROM_CENTER_TO_FRONT = 7.5;
    // Data in the format distance (inches from front of bot), velocities (TPS)
    // also found on this spreadsheet: https://docs.google.com/spreadsheets/d/1-Y8eKEcR4YFD1imOm_1GJ0plRXVAlGFd0CeqCQO2Xx4/edit?gid=0#gid=0
    public static final DataPoint[] tunedVelocitiesPollen = new DataPoint[] {
        new DataPoint(14.0 + DISTANCE_FROM_CENTER_TO_FRONT, 610),
        new DataPoint(15.0 + DISTANCE_FROM_CENTER_TO_FRONT, 580),
        new DataPoint(16.0 + DISTANCE_FROM_CENTER_TO_FRONT, 575), // first consistent
        new DataPoint(17.0 + DISTANCE_FROM_CENTER_TO_FRONT, 565),
        new DataPoint(18.0 + DISTANCE_FROM_CENTER_TO_FRONT, 565),
        new DataPoint(19.0 + DISTANCE_FROM_CENTER_TO_FRONT, 560),
        new DataPoint(22.0 + DISTANCE_FROM_CENTER_TO_FRONT, 560),
        new DataPoint(28.0 + DISTANCE_FROM_CENTER_TO_FRONT, 560),
        new DataPoint(34.0 + DISTANCE_FROM_CENTER_TO_FRONT, 565),
        new DataPoint(42.0 + DISTANCE_FROM_CENTER_TO_FRONT, 570),
        new DataPoint(48.0 + DISTANCE_FROM_CENTER_TO_FRONT, 585),
        new DataPoint(54.0 + DISTANCE_FROM_CENTER_TO_FRONT, 605),
        new DataPoint(60.0 + DISTANCE_FROM_CENTER_TO_FRONT, 630)
    };
    public static final DataPoint[] tunedVelocitiesNectar = new DataPoint[] {
        new DataPoint(18.0 + DISTANCE_FROM_CENTER_TO_FRONT, 720),
        new DataPoint(19.0 + DISTANCE_FROM_CENTER_TO_FRONT, 670),
        new DataPoint(20.0 + DISTANCE_FROM_CENTER_TO_FRONT, 660),
        new DataPoint(21.0 + DISTANCE_FROM_CENTER_TO_FRONT, 625), // first consistent
        new DataPoint(22.0 + DISTANCE_FROM_CENTER_TO_FRONT, 590),
        new DataPoint(28.0 + DISTANCE_FROM_CENTER_TO_FRONT, 590),
        new DataPoint(34.0 + DISTANCE_FROM_CENTER_TO_FRONT, 580),
        new DataPoint(42.0 + DISTANCE_FROM_CENTER_TO_FRONT, 610),
        new DataPoint(48.0 + DISTANCE_FROM_CENTER_TO_FRONT, 615),
        new DataPoint(54.0 + DISTANCE_FROM_CENTER_TO_FRONT, 630),
        new DataPoint(60.0 + DISTANCE_FROM_CENTER_TO_FRONT, 635)
    };

    public Shooter(RobotContext context) {
        super(context);
        log = new LogCatUtil("Shooter");
        hardwareUtil = new HardwareUtil(log, hardwareMap);

        shooter = hardwareUtil.getMotorEx("shooter");
        gate = hardwareUtil.getServo("shooterGate");
        batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();
    }

    @Override
    public void init() {
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        setPIDFCoefficients(new PIDFCoefficients(400, 3, 0, 0, MotorControlAlgorithm.PIDF));
        shootTimer = new ElapsedTime();

        // ensure the velocity data is sorted for future binary searches
        Arrays.sort(tunedVelocitiesPollen);
        Arrays.sort(tunedVelocitiesNectar);
    }


    @Override
    public void update() {
        telemetry.addLine(String.format("Shooter Velocity: %4d / %4d  (tick) | Ready: %b",
                (int) shooter.getVelocity(),
                targetVelocity,
                isBusy()));

        telemetry.addData("Shooter Current", getShooterCurrent());
        telemetry.addData("Gate Open", gateOpen);
    }
    public double velocityTicksToDegrees(int ticks) {
        return ticks * degPerTick;
    }

    /**
     * Sets the hold velocity of the shooter motor
     * <p>Hold velocity is the velocity the shooter motor spins at when not shooting</p>
     * @param holdVelocity Hold velocity to set
     */
    public void setHoldVelocity(int holdVelocity){
        this.holdVelocity = holdVelocity;
    }

    /**
     * @return Returns the shooter DcMotorEx to use outside the component, for example, for getting the current in the Transfer component.
     */
    protected DcMotorEx getShooter(){
        return shooter;
    }

    /**
     * Sets the run mode of the shooter motor
     * @param runMode Run mode to set the shooter motor to
     */
    public void setMode(DcMotor.RunMode runMode) {
        shooter.setMode(runMode);
    }

    public void setDirection(DcMotorSimple.Direction direction) {
        shooter.setDirection(direction);
    }
    /**
     * Sets the zero power behavior of the shooter motor
     * @param zeroPowerBehavior Zero power behavior to set the shooter motor to
     */
    public void setZeroPowerBehavior(DcMotor.ZeroPowerBehavior zeroPowerBehavior) {
        shooter.setZeroPowerBehavior(zeroPowerBehavior);
    }

    /**
     * Sets PIDF Coefficients of the shooter motor
     * <p>Feedforward value is compensated based on battery voltage</p>
     * @param runMode Run Mode to set the shooter motor to
     * @param coefficients PIDF Coefficients to set on the shooter motor
     */
    public void setPIDFCoefficients(DcMotor.RunMode runMode, PIDFCoefficients coefficients) {
        PIDFCoefficients compensatedCoefficients = new PIDFCoefficients(
                coefficients.p, coefficients.i, coefficients.d,
                coefficients.f * 12 / batteryVoltageSensor.getVoltage()
        );

        shooter.setPIDFCoefficients(runMode, compensatedCoefficients);
    }
    /**
     * Sets PIDF Coefficients of the shooter motor
     * <p>Feedforward value is compensated based on battery voltage</p>
     * @param coefficients PIDF Coefficients to set on the shooter motor
     */
    public void setPIDFCoefficients(PIDFCoefficients coefficients) {
        setPIDFCoefficients(shooter.getMode(), coefficients);
    }

    /**
     * references the pretested lookup table to decide on velocity
     * @param distance distance, in inches, from shooter pose to hive
     * @param ball type of ball entering the shooter
     * @return requisite TPS to make the shot
     */
    public static int empiricalShooterVelocities(double distance, BioBuzzConstants.GameElement ball) {
        if (ball == null)
            ball = POLLEN;
        DataPoint[] velocities = ball.isNectar() ? tunedVelocitiesNectar : tunedVelocitiesPollen;

        // find the index of the element just larger than the current distance
        int index = Arrays.binarySearch(velocities, new DataPoint(distance, 0));

        // if the velocity is in the list, use it
        if (index >= 0) {
            return velocities[index].velocity;
        }
        // convert binary search negative indices to actual indices
        index = ~index;
        // if the velocity is outside tested values, return the most extreme value
        if (index == 0) {
            return velocities[0].velocity;
        }
        if (index == velocities.length) {
            return velocities[index - 1].velocity;
        }

        DataPoint lowerBound = velocities[index - 1];
        DataPoint upperBound = velocities[index];

        return (int) ScalingUtil.scaleLinear(
                distance,
                lowerBound.distance, upperBound.distance,
                lowerBound.velocity, upperBound.velocity
        );
    }

    /**
     * Set velocity for the shooter motor to spin at
     * @param velocity Target velocity for the shooter motor
     */
    public void setVelocity(int velocity){
        targetVelocity = velocity;
        shooter.setVelocity(targetVelocity);
    }

    /**
     * @return current velocity of the shooter motor
     */
    public double getVelocity(){
        return shooter.getVelocity();
    }

    /**
     * @return current state of the gate (true for open; false for closed)
     */
    public boolean getGateState() {return gateOpen;}

    /**
     * Sets the shooter motor to run at its hold velocity
     * <p>Hold velocity is the velocity the shooter motor spins at when not shooting</p>
     * <p>See setHoldVelocity( int )</p>
     */
    public void holdVelocity(){
        shooter.setVelocity(holdVelocity);
        targetVelocity = holdVelocity;
    }

    /**
     * Sets the gate to the open state
     */
    public void openGate(){
        gate.setPosition(gateOpenPos);
        gateOpen = true;
    }

    /**
     * Sets the gate to the closed state
     */
    public void closeGate(){
        gate.setPosition(gateClosePos);
        gateOpen = false;
    }

    @Override
    public boolean isBusy() {
        // If the velocity is within the tolerance for stabilizationTime milliseconds, return false (not busy)
        log.debug("Current Velocity: " + shooter.getVelocity());
        log.debug("Set Velocity: " + targetVelocity);
        log.debug("Velocity Tolerance: " + velocityTolerance);

        return (shooter.getVelocity() < (targetVelocity - velocityTolerance)) && (shooter.getVelocity() > (targetVelocity + velocityTolerance));

    }

    /**
     * Spins shooter motor up to given velocity
     * @param velocity Velocity to set
     */
    public void spinToVelocity(int velocity){
        executeCommand(new SpinToVelocity(velocity));
    }

    public double getShooterCurrent(){
        return shooter.getCurrent(CurrentUnit.AMPS);
    }

    /**
     * Spins shooter motor up to given velocity and shoots after it reaches that velocity
     * @param velocity Velocity to set
     */
    public void shootAtVelocity(int velocity){
        executeCommand(new ShootAtVelocity(velocity));
    }

    public class SpinToVelocity implements Command {

        int velocity;

        public SpinToVelocity(int velocity){
            this.velocity = velocity;
        }

        @Override
        public void start() {
            setVelocity(velocity);
        }

        @Override
        public void stop() {}

        @Override
        public boolean update() {
            return isBusy();
        }
    }

    public class ShootAtVelocity implements Command{

        int velocity;

        public ShootAtVelocity(int velocity){
            this.velocity = velocity;
        }

        @Override
        public void start() {
            setVelocity(velocity);
        }

        @Override
        public void stop() {

        }

        @Override
        public boolean update() {
            return isBusy();
        }
    }

    public static class DataPoint implements Comparable<DataPoint> {
        double distance;
        int velocity;
        DataPoint(double distance, int velocity) {
            this.distance = distance;
            this.velocity = velocity;
        }

        @Override
        public int compareTo(DataPoint other) {
            return (int) Math.signum(this.distance - other.distance);
        }
    }
}
