package org.firstinspires.ftc.teamcode.components;

import static org.firstinspires.ftc.teamcode.components.core.RobotDescriptor.DriveTuner;
import static org.firstinspires.ftc.teamcode.components.core.RobotDescriptor.OdometryTuner;

import android.annotation.SuppressLint;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.teamcode.components.core.BaseComponent;
import org.firstinspires.ftc.teamcode.components.core.RobotContext;
import org.firstinspires.ftc.teamcode.components.core.RobotDescriptor;
import org.firstinspires.ftc.teamcode.geometry.Heading;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.util.DriveUtil;
import org.firstinspires.ftc.teamcode.util.HardwareUtil;
import org.firstinspires.ftc.teamcode.util.LogCatUtil;

import java.util.Arrays;
import java.util.List;

@SuppressLint("DefaultLocale")
public class DriveTrain extends BaseComponent {

    private DcMotorEx leftFront, leftRear, rightRear, rightFront;
    private List<DcMotorEx> motors;

    private VoltageSensor batteryVoltageSensor;

    private LogCatUtil log;
    private HardwareUtil hardwareUtil;

    private Robot robot;

    public static DriveTuner driveTuner;
    public static OdometryTuner odometryTuner;
    public Follower follower;

    public DriveTrain(RobotContext context, Robot robot) {
        super(context);

        this.robot = robot;

        log = new LogCatUtil("DriveTrain");
        hardwareUtil = new HardwareUtil(log, hardwareMap);

        driveTuner = RobotDescriptor.DRIVE_TUNER;
        odometryTuner = RobotDescriptor.ODOMETRY_TUNER;

        batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();
    }

    @Override
    public void init() {
        super.init();

        leftFront = hardwareUtil.getMotorEx("lf");
        leftRear = hardwareUtil.getMotorEx("lr");
        rightRear = hardwareUtil.getMotorEx("rr");
        rightFront = hardwareUtil.getMotorEx("rf");

        leftFront.setDirection(DcMotorEx.Direction.FORWARD);
        leftRear.setDirection(DcMotorEx.Direction.FORWARD);
        rightRear.setDirection(DcMotorEx.Direction.REVERSE);
        rightFront.setDirection(DcMotorEx.Direction.REVERSE);

        motors = Arrays.asList(leftFront, leftRear, rightRear, rightFront);

        if (driveTuner.runUsingEncoder) {
            setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }

        setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        if (driveTuner.runUsingEncoder && driveTuner.driveMotorVeloPid != null) {
            setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, driveTuner.driveMotorVeloPid);
        }

        follower = Constants.createFollower(hardwareMap);
    }

    @Override
    public void update() {
    }
    public DriveTrain(RobotContext context){
        this(context, null);
    }

    public Follower getFollower(){
        return follower;
    }
    public void setPos(Pose newPose){
        follower.setPose(newPose);
    }

    public void setMode(DcMotor.RunMode runMode) {
        for (DcMotorEx motor : motors) {
            motor.setMode(runMode);
        }
    }

    public void setZeroPowerBehavior(DcMotor.ZeroPowerBehavior zeroPowerBehavior) {
        for (DcMotorEx motor : motors) {
            motor.setZeroPowerBehavior(zeroPowerBehavior);
        }
    }

    public void setPIDFCoefficients(DcMotor.RunMode runMode, PIDFCoefficients coefficients) {
        PIDFCoefficients compensatedCoefficients = new PIDFCoefficients(
                coefficients.p, coefficients.i, coefficients.d,
                coefficients.f * 12 / batteryVoltageSensor.getVoltage()
        );

        for (DcMotorEx motor : motors) {
            motor.setPIDFCoefficients(runMode, compensatedCoefficients);
        }
    }

    public void drive(double drive, double strafe, double turn, double speedFactor) {
        DriveUtil.MotorPowers motorPowers = context.driveUtil.calculateWheelPowerForDrive(drive, strafe, turn, speedFactor);

        leftFront.setPower(motorPowers.frontLeft);
        leftRear.setPower(motorPowers.backLeft);
        rightFront.setPower(motorPowers.frontRight);
        rightRear.setPower(motorPowers.backRight);
    }
    public void drive(double drive, double strafe, double turn) {
        drive(drive, strafe, turn, 1.0);
    }
    public void driverRelative(double drive, double strafe, double turn, double speedFactor) {
        Heading heading = new Heading(Math.toDegrees(this.follower.pose().heading()));
        DriveUtil.MotorPowers motorPowers = context.driveUtil.calculateWheelPowerForDriverRelative(drive, strafe, turn, heading, speedFactor);

        leftFront.setPower(motorPowers.frontLeft);
        leftRear.setPower(motorPowers.backLeft);
        rightFront.setPower(motorPowers.frontRight);
        rightRear.setPower(motorPowers.backRight);
    }
    public void driverRelative(double drive, double strafe, double turn) {
        driverRelative(drive, strafe, turn, 1.0);
    }

}
