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
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.HWMap;

@Autonomous
public class LouisPedroTestRed extends OpMode {
    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56.75, 8.75, 270);
    private final Pose point1 = poseFactory.of(7.75, 6.75, 270);
    private final Pose point1Control1 = poseFactory.of(32.75, 37.75, 0);
    private final Pose point1Control2 = poseFactory.of(10.75, 34.75, 0);
    private final Pose point1Segment1Start = poseFactory.of(7.75, 6.75, 270);
    private final Pose point1Segment1End = poseFactory.of(7.75, 6.75, 270);
    private final Pose point1Segment2Start = poseFactory.of(7.75, 6.75, 270);
    private final Pose point1Segment2End = poseFactory.of(7.75, 6.75, 270);
    private final Pose point2Start = poseFactory.of(7.75, 6.75, 270);
    private final Pose point2 = poseFactory.of(58.75, 125.75, 90);
    private final Pose point2Control1 = poseFactory.of(29.75, 108.75, 0);
    private final Pose point2Control2 = poseFactory.of(18.75, 111.75, 0);
    private final Pose point3 = poseFactory.of(58.75, 132.75, 90);
    private final Pose point4 = poseFactory.of(7.75, 108.724, 90);
    private final Pose point4Control1 = poseFactory.of(59.75, 106.75, 0);

    public Path path1() {
        return Paths.curve(start, point1Control1, point1Control2, point1).heading(Interpolator.piecewise().until(0.2, Interpolator.linear(point1Segment1Start, point1Segment1End)).until(1, Interpolator.linear(point1Segment2Start, point1Segment2End)));
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2Control2, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).tangent();
    }

    public Path path4() {
        return Paths.curve(point3, point4Control1, point4).constant(point4);
    }
    //WORKING BACKUP
//    private final PoseFactory poseFactory = PoseFactory.degrees();
//
//    private final Pose start = poseFactory.of(56.75, 8.75, 270);
//    private final Pose point1 = poseFactory.of(9.7257, 7.75, 180);
//    private final Pose point1Control1 = poseFactory.of(43.75, 20.75, 0);
//    private final Pose point1Control2 = poseFactory.of(44.75, 5.75, 0);
//    private final Pose point1Segment1Start = poseFactory.of(9.7257, 7.75, 270);
//    private final Pose point1Segment1End = poseFactory.of(9.7257, 7.75, 180);
//    private final Pose point1Segment2Start = poseFactory.of(9.7257, 7.75, 180);
//    private final Pose point1Segment2End = poseFactory.of(9.7257, 7.75, 180);
//    private final Pose point2Start = poseFactory.of(9.7257, 7.75, 180);
//    private final Pose point2 = poseFactory.of(58.75, 125.75, 90);
//    private final Pose point2Control1 = poseFactory.of(29.75, 108.75, 0);
//    private final Pose point2Control2 = poseFactory.of(18.75, 111.75, 0);
//    private final Pose point3 = poseFactory.of(58.75, 132.75, 90);
//    private final Pose point4 = poseFactory.of(7.75, 108.724, 90);
//    private final Pose point4Control1 = poseFactory.of(59.75, 106.75, 0);
//
//    public Path path1() {
//        return Paths.curve(start, point1Control1, point1Control2, point1).heading(Interpolator.piecewise().until(0.2, Interpolator.linear(point1Segment1Start, point1Segment1End)).until(1, Interpolator.linear(point1Segment2Start, point1Segment2End)));
//    }
//
//    public Path path2() {
//        return Paths.curve(point2Start, point2Control1, point2Control2, point2).linear(point2Start, point2);
//    }
//
//    public Path path3() {
//        return Paths.line(point2, point3).tangent();
//    }
//
//    public Path path4() {
//        return Paths.curve(point3, point4Control1, point4).constant(point4);
//    }

    public HWMap robot = new HWMap();

    private static final double MOTOR_TICKS_PER_REV = 560.0;
    private static final double SHOOTER_TO_MOTOR_RATIO = 4.0;


    @Override
    public void init() {
        Scheduler.reset();
        robot.init(hardwareMap);

        follower = Constants.create(hardwareMap);
        follower.setPose(start);

        robot.flywheelServo.setPosition(0.7);

        robot.flywheelMotor.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        robot.flywheelMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
        robot.flywheelMotor.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        robot.flywheelMotor.setVelocityPIDFCoefficients(10.0, 0.5, 0.0, 12.0);

    }

    private Command SpinSpinZai(double shooterRPM){
        double motorRPM = shooterRPM / SHOOTER_TO_MOTOR_RATIO;
        double targetTicksPerSec = motorRPM * MOTOR_TICKS_PER_REV / 60.0;
        return Command.build()
                .setStart(() -> robot.flywheelMotor.setVelocity(targetTicksPerSec))
                .setDone(() -> Math.abs(robot.flywheelMotor.getVelocity() - targetTicksPerSec) < 20)
                .requiring(robot.flywheelMotor);
    }

    private Command NomNomFlyZai(){
        return sequential(
                instant(() -> robot.intake.setPower(1)),
                waitMs(50),
                instant(() -> robot.intake.setPower(0)),
                instant(() -> robot.flywheelServo.setPosition(0.0)),
                waitMs(1000),
                instant(() -> robot.intake.setPower(-1)),
                waitMs(6000),
                instant(() -> robot.flywheelServo.setPosition(0.7)),
                instant(() -> robot.intake.setPower(0))
        );
    }

    private Command NomNomZai(double power){
        return Command.build()
                .setStart(() -> robot.intake.setPower(power))
                .setEnd((interrupted) -> robot.intake.setPower(0.0))
                .setDone(() -> false)
                .requiring(robot.intake);
    }

    private Command PewPewZai(double shooterRPM) {
        return sequential(
                SpinSpinZai(shooterRPM),
//                waitUntil(() -> robot.flywheelMotor.getVelocity() - targetVelocity < 50),
                NomNomFlyZai(),
                instant(() -> robot.flywheelMotor.setVelocity(0))
        );
    }
    private Command autoRoutine() {
        return sequential(
                PewPewZai(635),
//                race(
//                    NomNomZai(-1),
//                        sequential(
                instant(() -> robot.intake.setPower(-1)),

                // 2. Drive all of path1 with intake still running at -1
                follow(follower, path1()),

                // 3. Drive path2 AND stop the intake at 50% (0.5) of path2
                parallel(
                        follow(follower, path2()),
                        sequential(
                                waitUntil(() -> follower.completion() >= 0.5),
                                instant(() -> robot.intake.setPower(0))
                        )
                ),


//                ),
                follow(follower, path3()),
                PewPewZai(635),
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
        double currentTicksPerSec = robot.flywheelMotor.getVelocity();
        double currentMotorRPM = (currentTicksPerSec * 60.0) / MOTOR_TICKS_PER_REV;
        double trueFlywheelRPM = currentMotorRPM * SHOOTER_TO_MOTOR_RATIO;

        telemetry.addData("True Flywheel RPM", "%.1f", trueFlywheelRPM);
        telemetry.addData("Ticks Per Sec", "%.1f", currentTicksPerSec);
        telemetry.update();
    }
}


