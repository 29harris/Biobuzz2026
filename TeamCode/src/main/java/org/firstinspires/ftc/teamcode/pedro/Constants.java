package pedro;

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
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("FLD");
        c.frontRightName.set("FRD");
        c.backLeftName.set("BLD");
        c.backRightName.set("BRD");
        c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.2652149252611854);
                Controller secondaryTranslationalForward = Controller.proportional(0.0979898282106879);
                Controller primaryTranslationalLateral = Controller.proportional(0.369224004333708);
                Controller secondaryTranslationalLateral = Controller.proportional(0.13641840375420738);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.015056000930014458));
                c.brake.set(Controller.proportionalFeedforward(0.012797600790512289));

                c.headingFeedback.set(Controller.proportional(3.8609774840891355));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05110111748981284, 0.005245450573315987));

                c.linearBrakeCoefficients.set(Matrix.diag(0.008086386205337782, 0.06104984859632007));
                c.quadraticBrakeCoefficients.set(Matrix.diag(1.0102287473656198E-4, 0.0017632433422207889));

                c.maxAchievableForwardVelocity.set(72.13971117779688);
                c.maxAchievableStrafeVelocity.set(58.610656638952605);
                c.naturalForwardDeceleration.set(50.04930604795351);
                c.naturalStrafeDeceleration.set(80.38504305777596);
            }
    );
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("IMU");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-3.3548403161717215);
        c.yPodOffset.set(-4.468217384158158);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}

