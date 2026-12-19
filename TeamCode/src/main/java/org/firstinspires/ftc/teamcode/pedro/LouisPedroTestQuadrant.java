package org.firstinspires.ftc.teamcode.pedro;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.HWMap;

@Autonomous
public class LouisPedroTestQuadrant extends OpMode {
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56.75, 8.75, 270);
    private final Pose path1 = poseFactory.of(6.3327, 8.7605, 270);
    private final Pose path1Control1 = poseFactory.of(32.75, 37.75, 0);
    private final Pose path1Control2 = poseFactory.of(10.75, 34.75, 0);
    private final Pose path2Start = poseFactory.of(6.3327, 8.7605, 270);
    private final Pose path2 = poseFactory.of(54.906, 9.9509, 270);
    private final Pose path2Control1 = poseFactory.of(17.888, 36.7989, 0);
    private final Pose path4 = poseFactory.of(8.7873, 95.8593, 90);
    private final Pose path4Control1 = poseFactory.of(21.4587, 34.302, 0);

    public Path path1() {
        return Paths.curve(start, path1Control1, path1Control2, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(path2Start, path2Control1, path2).linear(path2Start, path2);
    }

    public Path path4() {
        return Paths.curve(path2, path4Control1, path4).constant(path4);
    }

    public HWMap robot = new HWMap();

    private static final double MOTOR_TICKS_PER_REV = 560.0;
    private static final double SHOOTER_TO_MOTOR_RATIO = 4.0;


    @Override
    public void init() {
        Scheduler.reset();
        robot.init(hardwareMap);

        follower = Constants.create(hardwareMap);
        follower.setPose(start);

        robot.flywheelServo.setPosition(0.34);

        robot.flywheelMotor1.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        robot.flywheelMotor1.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        robot.flywheelMotor1.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        robot.flywheelMotor1.setVelocityPIDFCoefficients(10.0, 0.5, 0.0, 12.0);

    }

    private Command SpinSpinZai(double shooterRPM){
        double motorRPM = shooterRPM / SHOOTER_TO_MOTOR_RATIO;
        double targetTicksPerSec = motorRPM * MOTOR_TICKS_PER_REV / 60.0;
        return Command.build()
                .setStart(() -> robot.flywheelMotor1.setVelocity(targetTicksPerSec))
                .setDone(() -> Math.abs(robot.flywheelMotor1.getVelocity() - targetTicksPerSec) < 20)
                .requiring(robot.flywheelMotor1);
    }

    private Command NomNomFlyZai(){
        return sequential(
                instant(() -> robot.intakeMotor.setPower(-1)),
                waitMs(50),
                instant(() -> robot.intakeMotor.setPower(0)),
                instant(() -> robot.flywheelServo.setPosition(0.0)),
                waitMs(1000),
                instant(() -> robot.intakeMotor.setPower(1)),
                waitMs(6000),
                instant(() -> robot.flywheelServo.setPosition(0.34)),
                instant(() -> robot.intakeMotor.setPower(0))
        );
    }

    private Command NomNomZai(double power){
        return Command.build()
                .setStart(() -> robot.intakeMotor.setPower(power))
                .setEnd((interrupted) -> robot.intakeMotor.setPower(0.0))
                .setDone(() -> false)
                .requiring(robot.intakeMotor);
    }

    private Command PewPewZai(double shooterRPM) {
        return sequential(
                SpinSpinZai(shooterRPM),
                NomNomFlyZai(),
                instant(() -> robot.flywheelMotor1.setVelocity(0))
        );
    }
    private Command autoRoutine() {
        return sequential(
//                PewPewZai(625),
//                instant(() -> robot.intakeMotor.setPower(1)),
//                instant(() -> SpinSpinZai(625)),
                follow(follower, path1()),
                parallel(
                        follow(follower, path2())
//                        sequential(
//                                waitUntil(() -> follower.completion() >= 0.5),
//                                instant(() -> robot.intakeMotor.setPower(0))
//                        )
                ),
//                PewPewZai(625),
                follow(follower, path4())
        );
    }
    @Override
    public void start() {

        schedule(autoRoutine());

    }
    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
        double currentTicksPerSec = robot.flywheelMotor1.getVelocity();
        double currentMotorRPM = (currentTicksPerSec * 60.0) / MOTOR_TICKS_PER_REV;
        double trueFlywheelRPM = currentMotorRPM * SHOOTER_TO_MOTOR_RATIO;

        telemetry.addData("True Flywheel RPM", "%.1f", trueFlywheelRPM);
        telemetry.addData("Ticks Per Sec", "%.1f", currentTicksPerSec);
        telemetry.update();
    }
//    @Override
//    public void stop() {
//        OpModeStorage.autonomousEndPose = follower.pose(); //saves your position in that file
//    }
}


