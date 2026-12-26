package org.firstinspires.ftc.teamcode.game;

import com.pedropathing.math.Pose;

public class BioBuzzConstants {

    // TARGET POSITIONS:
    public static Pose redHive1 = new Pose(58, 52, Math.toRadians(0));
    public static Pose redHive2 = new Pose(58, 90, Math.toRadians(180));
    public static Pose blueHive1 = new Pose(84, 52, Math.toRadians(0));
    public static Pose blueHive2 = new Pose(84, 90, Math.toRadians(180));

    public static enum Element {
        POLLEN,
        BLUE_NECTAR,
        RED_NECTAR;

        public boolean isNectar() {
            return this != POLLEN;
        }
    }
}
