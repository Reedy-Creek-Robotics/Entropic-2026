package org.firstinspires.ftc.teamcode.components.core;

//TODO: consider adding starting location to robot context

import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.util.DriveUtil;
import org.firstinspires.ftc.teamcode.util.MecanumUtil;

import java.util.ArrayList;
import java.util.List;

public class RobotContext {

    public OpMode opMode;

    public RobotDescriptor descriptor;

    public DriveUtil driveUtil;

    /**
     * false - red<br>
     * true - blue
     */
    public boolean alliance;
    public RobotContext(OpMode opMode, RobotDescriptor descriptor) {
        this(opMode, descriptor, true);
    }

    /**
     * false - red<br>
     * true - blue
     */
    public RobotContext(OpMode opMode, RobotDescriptor descriptor, boolean alliance) {
        this.opMode = opMode;
        this.descriptor = descriptor;
        this.driveUtil = new MecanumUtil();

        //new TwoWheelTrackingLocalizer(opMode.hardwareMap,this.descriptor);
        //blue is true, red is false
        this.alliance = alliance;
    }

    public OpMode getOpMode() {
        return opMode;
    }

    public RobotDescriptor getDescriptor() {
        return descriptor;
    }

    public DriveUtil getDriveUtil() {
        return driveUtil;
    }


    /**
     * false - red<br>
     * true - blue
     * @return alliance as a boolean
     */
    public boolean getAlliance() {
        return alliance;
    }
    public void setAlliance(boolean alliance) {this.alliance = alliance;}
}
