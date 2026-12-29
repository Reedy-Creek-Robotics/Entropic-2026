package org.firstinspires.ftc.teamcode.components;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.components.core.BaseComponent;
import org.firstinspires.ftc.teamcode.components.core.Command;
import org.firstinspires.ftc.teamcode.components.core.RobotContext;
import org.firstinspires.ftc.teamcode.util.HardwareUtil;
import org.firstinspires.ftc.teamcode.util.LogCatUtil;

//@Configurable
public class Transfer extends BaseComponent {

    LogCatUtil log;
    HardwareUtil hardwareUtil;
    DcMotorEx transferMotor;
    DcMotorEx intakeMotor;

    Robot robot;

    /**
     * Will be appended to the prefix defined in LogCatUtil
     */
    static String logTag = "Intake";

    public Transfer(RobotContext context) {
        super(context);

        log = new LogCatUtil(logTag);

        hardwareUtil = new HardwareUtil(log, hardwareMap);

        transferMotor = hardwareUtil.getMotorEx("transfer");
        intakeMotor = hardwareUtil.getMotorEx("intake");
    }

    @Override
    public void init() {
        transferMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void setPower(double power){
        transferMotor.setPower(power);
        intakeMotor.setPower(power);
    }

    public void runTransferCommand(double power){
        robot.executeCommand(new RunTransfer(power));
    }

    public void timedTransfer(double power, double timeMs){
        robot.executeCommand(new TimedTransfer(power, timeMs));
    }

    private class RunTransfer implements Command {
        double power;

        public RunTransfer(double power){
            this.power = power;
        }

        @Override
        public void start() {
            setPower(power);
        }

        @Override
        public void stop() {

        }

        @Override
        public boolean update() {
            return true;
        }
    }

    private class TimedTransfer implements Command {
        ElapsedTime timer;
        double power;
        double timeMs;

        public TimedTransfer(double power, double timeMs){
            this.power = power;
            this.timeMs = timeMs;
            timer = new ElapsedTime();
        }

        @Override
        public void start() {
            setPower(power);
        }

        @Override
        public void stop() {
            setPower(0);
        }

        @Override
        public boolean update() {
            return timer.milliseconds() >= timeMs;
        }
    }

}
