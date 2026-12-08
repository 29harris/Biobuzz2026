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
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("BLD");
        c.frontRightName.set("FRD");
        c.backLeftName.set("FLD");
        c.backRightName.set("BRD");
        c.frontLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.frontRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backLeftDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.258323287795345);
                Controller secondaryTranslationalForward = Controller.proportional(0.09544355231500447);
                Controller primaryTranslationalLateral = Controller.proportional(0.2968631226390545);
                Controller secondaryTranslationalLateral = Controller.proportional(0.10968299148640194);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.014865707191106255));
                c.brake.set(Controller.proportionalFeedforward(0.012635851112440316));

                c.headingFeedback.set(Controller.proportional(3.6921876417792285));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.055010703631919115, 0.0038383755837748147));

                c.linearBrakeCoefficients.set(Matrix.diag(0.0757716055676114, 0.058091184626382825));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.00136369710119233, 0.0018395449975571491));

                //max speed por robot (0-1)
                c.maxPathSpeed.set(1.0);
                c.maxAchievableForwardVelocity.set(70.6389867370655);
                c.maxAchievableStrafeVelocity.set(58.85935517918746);
                c.naturalForwardDeceleration.set(53.366620053466164);
                c.naturalStrafeDeceleration.set(81.62763161765264);
            }
    );
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("IMU");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-3.553740734190453);
        c.yPodOffset.set(-4.4354239035779095);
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

