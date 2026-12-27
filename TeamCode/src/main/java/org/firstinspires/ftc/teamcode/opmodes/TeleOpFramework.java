package org.firstinspires.ftc.teamcode.opmodes;

import static org.firstinspires.ftc.teamcode.game.Controller.AnalogControl.LEFT_STICK_X;
import static org.firstinspires.ftc.teamcode.game.Controller.AnalogControl.LEFT_STICK_Y;
import static org.firstinspires.ftc.teamcode.game.Controller.AnalogControl.RIGHT_STICK_X;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.components.Robot;
import org.firstinspires.ftc.teamcode.components.core.BaseComponent;
import org.firstinspires.ftc.teamcode.components.core.RobotContext;
import org.firstinspires.ftc.teamcode.game.Controller;

import java.util.List;
import java.util.Map;

@Disabled
public class TeleOpFramework extends OpMode{
    protected RobotContext robotContext;
    protected Robot robot;

    /*
    Control maps are generalizable ways to pair each control to its functionality
     */
    protected Controller driver;
    protected Controller meta;
    protected List<ButtonMapping> controlMapDriver;
    protected List<AnalogMapping> controlMapAnalogDriver;
    protected List<ButtonMapping> controlMapMeta;
    protected List<AnalogMapping> controlMapAnalogMeta;


    protected boolean isDriverRelative = false;

    @Override
    public void init() {
        robotContext = BaseComponent.createRobotContext(this);

        robot = new Robot(this, false);
        driver = new Controller(gamepad1);
        meta = new Controller(gamepad2);

        robot.init();
    }

    @Override
    public void loop() {
        // drivetrain movement
        double drive, strafe, turn;
        drive = driver.analogValue(LEFT_STICK_Y);
        strafe = driver.analogValue(LEFT_STICK_X);
        turn = driver.analogValue(RIGHT_STICK_X);
        if (! isDriverRelative)
            robot.getDriveTrain().drive(drive, strafe, turn);
        else
            robot.getDriveTrain().driverRelative(drive, strafe, turn);

        // BUTTONS
        // run through all driver controller buttons
        for (ButtonMapping buttonMap: controlMapDriver) {
            if (isButtonInteracted(driver, buttonMap.button, buttonMap.interaction)) {
                buttonMap.effect.run();
            }
        }
        // run through all meta controller buttons
        for (ButtonMapping buttonMap: controlMapMeta) {
            if (isButtonInteracted(meta, buttonMap.button, buttonMap.interaction)) {
                buttonMap.effect.run();
            }
        }
        // ANALOG INPUTS
        // run through all analog inputs on the driver controller
        for (AnalogMapping analogMap: controlMapAnalogDriver) {
            analogMap.effect.run(driver.analogValue(analogMap.button));
        }
        // run through all analog inputs on the meta controller
        for (AnalogMapping analogMap: controlMapAnalogMeta) {
            analogMap.effect.run(meta.analogValue(analogMap.button));
        }

        /* UPDATE ROBOT*/
        robot.update();
    }

    public enum ButtonInteraction {
        REST,
        PRESSED,
        DOWN
    }
    private boolean isButtonInteracted(Controller controller, Controller.Button button, ButtonInteraction interaction) {
        switch (interaction) {
            case REST:
                return ! controller.isButtonDown(button);
            case PRESSED:
                return controller.isPressed(button);
            case DOWN:
                return controller.isButtonDown(button);
        }
        return false;
    }
    @FunctionalInterface
    public interface ButtonEffect {void run();}
    @FunctionalInterface
    public interface AnalogEffect {void run(double value);}
    public static class ButtonMapping {

        Controller.Button button;
        ButtonInteraction interaction;
        ButtonEffect effect;

        public ButtonMapping(Controller.Button button, ButtonInteraction interaction, ButtonEffect effect) {
            this.button = button;
            this.interaction = interaction;
            this.effect = effect;
        }
    }
    public static class AnalogMapping {
        Controller.AnalogControl button;
        AnalogEffect effect;

        AnalogMapping(Controller.AnalogControl button, AnalogEffect effect) {
            this.button = button;
            this.effect = effect;
        }
    }
}
