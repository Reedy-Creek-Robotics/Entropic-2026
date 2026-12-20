package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static MecanumConfig driveConfig = new MecanumConfig(
            config -> {
                config.frontLeftName.set("lf");
                config.backLeftName.set("lr");
                config.frontRightName.set("rf");
                config.backRightName.set("rr");
                config.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
                config.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
                config.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
                config.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
            }
    );

    public static PinpointConfig pinpointLocalizerConstants = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(5.501379178264948);
        c.yPodOffset.set(-3.423423767089844);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.4781201812397861);
                Controller secondaryTranslationalForward = Controller.proportional(0.17665263136156653);
                Controller primaryTranslationalLateral = Controller.proportional(1.0954180843947128);
                Controller secondaryTranslationalLateral = Controller.proportional(0.404727712073556);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.011306962336485319));
                c.brake.set(Controller.proportionalFeedforward(0.009610917986012522));

                c.headingFeedback.set(Controller.proportional(11.97793146577573));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.10096818712314343, 0.005490099693580798));

                c.linearBrakeCoefficients.set(Matrix.diag(0.015047827265319053, 0.11382611224257234));
                c.quadraticBrakeCoefficients.set(Matrix.diag(-5.888401894346269E-5, 0.0013286992413002088));

                c.maxAchievableForwardVelocity.set(77.35703953787508);
                c.maxAchievableStrafeVelocity.set(59.51126252895433);
                c.naturalForwardDeceleration.set(30.062859523338215);
                c.naturalStrafeDeceleration.set(71.09528556974477);
            }
    );
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, pinpointLocalizerConstants),
                new Mecanum(h, driveConfig),
                new Foresight(foresightConfig)
        );
    }
}

/*
lr, lf, rf, rr
pinpoint
 */