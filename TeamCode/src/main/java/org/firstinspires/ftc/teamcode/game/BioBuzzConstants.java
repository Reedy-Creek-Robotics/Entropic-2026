package org.firstinspires.ftc.teamcode.game;

import com.pedropathing.math.Pose;

import kotlin.coroutines.CoroutineContext;

public class BioBuzzConstants {

    // TARGET POSITIONS:
    public static Pose redHive1 = new Pose(58, 52, Math.toRadians(0));
    public static Pose redHive2 = new Pose(58, 90, Math.toRadians(180));
    public static Pose blueHive1 = new Pose(84, 52, Math.toRadians(0));
    public static Pose blueHive2 = new Pose(84, 90, Math.toRadians(180));

    public static enum GameElement {
        POLLEN,
        BLUE_NECTAR,
        RED_NECTAR;

        public boolean isNectar() {
            return this != POLLEN;
        }
    }
    /**
     * returns the appropriate nectar type based on game alliance
     * @param alliance true for blue; false for red
     * @return nectar of same color as game alliance
     */
    public static GameElement getAllianceNectar(boolean alliance) {
        if (alliance) {
            return GameElement.BLUE_NECTAR;
        } else {
            return GameElement.RED_NECTAR;
        }
    }
}
