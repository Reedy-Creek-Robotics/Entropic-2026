package org.firstinspires.ftc.teamcode.components;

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
import org.firstinspires.ftc.teamcode.util.HardwareUtil;
import org.firstinspires.ftc.teamcode.util.LogCatUtil;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

@SuppressLint("DefaultLocale")
public class Shooter extends BaseComponent {

    DcMotorEx shooter;
    Servo gate;

    double degPerTick = 12.8571428571;

    double gateOpenPos = 0.55;
    double gateClosePos = 0.1;

    boolean gateOpen;

    int velocityTolerance = 50;
    int holdVelocity = 600;

    private int setVelocity;

    private final Robot robot;

    ElapsedTime shootTimer;

    VoltageSensor batteryVoltageSensor;
    
    LogCatUtil log;
    HardwareUtil hardwareUtil;


    // NOTE: MUST BE SORTED!!
    // Data in the format distance, velocities
    Map<Double, Integer> tunedVelocitiesPollen = Map.of(
            // insert tested data here
            0.0, 0
    );
    Map<Double, Integer> tunedVelocitiesNectar = Map.of(
            // insert tested data here
            0.0, 0
    );

    public Shooter(RobotContext context, Robot robot) {
        super(context);
        log = new LogCatUtil("Shooter");
        hardwareUtil = new HardwareUtil(log, hardwareMap);
        this.robot = robot;

        shooter = hardwareUtil.getMotorEx("shooter");
        gate = hardwareUtil.getServo("shooterGate");
        batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();
    }

    @Override
    public void init() {
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        setPIDFCoefficients(new PIDFCoefficients(600, 3, 0, 0, MotorControlAlgorithm.PIDF));
        shootTimer = new ElapsedTime();
    }


    @Override
    public void update() {
        telemetry.addLine(String.format("Shooter Velocity: %4d / %4d  (tick) | Ready: %b",
                (int) shooter.getVelocity(),
                setVelocity,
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
     * @return Returns the shooter DcMotorEx to use outside of the component, for example, for getting the current in the Transfer component.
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
     * @param isNectar true for shooting nectar and false for pollen
     * @return requisite TPS to make the shot
     */
    public int empiricalShooterVelocities(double distance, boolean isNectar) {
        Map<Double, Integer> velocities = isNectar ? tunedVelocitiesNectar : tunedVelocitiesPollen;

        Double[] distanceKeys = (Double[]) velocities.keySet().toArray();
        int index = Arrays.binarySearch(distanceKeys, distance);

        // if distance is outside of domain of testing, return the max or min value in the list
        if (distance < distanceKeys[0]) {
            return velocities.get(distanceKeys[0]);
        }
        if (distance > distanceKeys[distanceKeys.length - 1]) {
            return velocities.get(distanceKeys[distanceKeys.length - 1]);
        }

        // if the data point already exists, return the data point
        if (index >= 0) {
            return velocities.get(distanceKeys[index]);
        }


        // create a secant line to pick a value if it's in between
        index = -(index + 1);
        double slope =  (velocities.get(distanceKeys[index + 1]) - velocities.get(distanceKeys[index]))
                / (distanceKeys[index + 1] - distanceKeys[index]);
        double deltaX = distance - distanceKeys[index];

        return (int) (velocities.get(distanceKeys[index + 1]) + slope * deltaX);
    }

    /**
     * Set velocity for the shooter motor to spin at
     * @param velocity Target velocity for the shooter motor
     */
    public void setVelocity(int velocity){
        setVelocity = velocity;
        shooter.setVelocity(setVelocity);
    }

    /**
     *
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
        setVelocity = holdVelocity;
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
        log.debug("Set Velocity: " + setVelocity);
        log.debug("Velocity Tolerance: " + velocityTolerance);

        return (shooter.getVelocity() < (setVelocity - velocityTolerance)) && (shooter.getVelocity() > (setVelocity + velocityTolerance));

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
}