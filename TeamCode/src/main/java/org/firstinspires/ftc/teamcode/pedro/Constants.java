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
                Controller primaryTranslationalForward = Controller.proportional(0.2265815014336524);
                Controller secondaryTranslationalForward = Controller.proportional(0.08371581041051133);
                Controller primaryTranslationalLateral = Controller.proportional(0.27030856450225865);
                Controller secondaryTranslationalLateral = Controller.proportional(0.09987179180571729);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.022744083920313306));
                c.brake.set(Controller.proportionalFeedforward(0.01933247133226631));

                c.headingFeedback.set(Controller.proportional(3.019356221702912));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04958089688406001, 0.005158511932817255));

                c.linearBrakeCoefficients.set(Matrix.diag(0.03981734574809439, 0.046097987624100216));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.002369485282247934, 0.0019538886153033525));

                c.maxAchievableForwardVelocity.set(51.33634338789151);
                c.maxAchievableStrafeVelocity.set(40.8786165241307);
                c.naturalForwardDeceleration.set(69.14601822499479);
                c.naturalStrafeDeceleration.set(91.30025087193529);
            }
    );
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("IMU");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-2.0551833205335726);
        c.yPodOffset.set(-7.530796321358268);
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

