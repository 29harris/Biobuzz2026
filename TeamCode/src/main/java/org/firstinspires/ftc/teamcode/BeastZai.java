package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Config


@TeleOp(name = "BeastZai")
public class BeastZai extends LinearOpMode {

    public HWMap robot = new HWMap();
    //autoaim parameters
    private static final double TARGET_X = 57.88;
    private static final double TARGET_Y = 70.98;
    //turn speed
    private static final double kP_TURN = 1.2;
    private static final double AIM_TOLERANCE_RAD = Math.toRadians(2.0);
    boolean Flywheel_Shootable = false;

    // venti is so freaking cute
    private static final double minVoltage = 0.0;   // measure min voltage
    private static final double maxVoltage = 3.3;   // measure max voltage
    private static final double VoltageRange = maxVoltage - minVoltage;
    private static final double twoturngearratio = 2.0;


    private double prevServoDeg = 0;
    private double totalServoDeg = 0;
    private double zeroOffsetDeg = 0;

    boolean wasAiming = false;
    double holdX = 0;
    double holdY = 0;

    //Flywheel Calcs
    private static final double MOTOR_TICKS_PER_REV = 28.0;
    private static final double MOTOR_MAX_RPM = 6000;
    private static final double SHOOTER_TO_MOTOR_RATIO = 53.0 / 46.0;

    public double getOutputRpm(DcMotorEx motor) {
        double motorRpm = (motor.getVelocity() / MOTOR_TICKS_PER_REV) * 60.0;
        return motorRpm * SHOOTER_TO_MOTOR_RATIO;
    }

    public void setTargetOutputRpm(DcMotorEx motor, double targetOutputRpm) {
        double targetMotorRpm = targetOutputRpm * (53.0 / 46.0);
        double targetTicksPerSec = (targetMotorRpm / 60.0) * MOTOR_TICKS_PER_REV;
        motor.setVelocity(targetTicksPerSec);
    }

    @Override
    public void runOpMode() throws InterruptedException {

        robot.init(hardwareMap);
        Follower follower = Constants.create(hardwareMap);

        follower.setPose(new Pose(0, 0, Math.toRadians(270)));
        follower.update();

        DcMotorEx flywheelmotor1 = robot.flywheelMotor1;
        DcMotorEx flywheelmotor2 = robot.flywheelMotor2;

        Servo flywheelServo = robot.flywheelServo;

        flywheelmotor1.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);

        flywheelmotor1.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        flywheelmotor1.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);


        flywheelmotor2.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);

        flywheelmotor2.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        flywheelmotor2.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);

        double startVoltage = robot.turretEncoder.getVoltage();
        prevServoDeg = ((startVoltage - minVoltage) / VoltageRange) * 360.0;
        totalServoDeg = prevServoDeg;
        zeroOffsetDeg = totalServoDeg / twoturngearratio;


        double shooterRPM = 4000;
//        2154
        double minShooterRPM = 100;
        double maxShooterRPM = 6000;

        boolean toggleStateFlywheel = false;
        boolean wasPressedFlywheel = false;
        double servoPos = 0.36;


        boolean prevDpadUp = false;
        boolean prevDpadLeft = false;
        boolean prevDpadRight = false;
        boolean prevDpadDown = false;

        waitForStart();

        while (opModeIsActive()) {

            Pose robotPose = follower.pose();

            // ----------------- Flower Mech -----------------
            if (gamepad1.y) {
                robot.flowerServoLeft.setPosition(0);
            } else {
                robot.flowerServoLeft.setPosition(1);
            }


            //-------------Drivetrain------------

            double forward = -gamepad1.left_stick_y;
            double strafe = -gamepad1.left_stick_x;   // Add '-' if left/right strafe is flipped
            double turn = -gamepad1.right_stick_x;   // Add/remove '-' if manual turning is flipped
            boolean driverMoving = Math.hypot(forward, strafe) > 0.08;
            follower.manual(ManualDrive.fieldCentric(forward, strafe, turn, 0.0));



            //Autoaim code here

            double voltage = robot.turretEncoder.getVoltage();
            double currentServoDeg = ((voltage - minVoltage) / VoltageRange) * 360.0;

            double delta = currentServoDeg - prevServoDeg;

            if (delta < -180.0) {
                delta += 360.0;
            } else if (delta > 180.0) {
                delta -= 360.0;
            }

            totalServoDeg += delta;
            prevServoDeg = currentServoDeg;

            double turretAngleDeg = (totalServoDeg / twoturngearratio) - zeroOffsetDeg;


            double targetAngleDeg = 0.0;
            double error = targetAngleDeg - turretAngleDeg;

            double kP = 0.03;
            double power = error * kP;

            if (Math.abs(error) < 1.5) {
                power = 0;
            }

            power = Math.max(-1.0, Math.min(1.0, power));
            robot.turretServo.setPower(power);

            follower.update();

            // ----------------- SHOOTER SPEED ADJUST -----------------
            if (gamepad1.dpad_up && !prevDpadUp) {
                shooterRPM = Math.min(maxShooterRPM, shooterRPM + 10);
            }
            if (gamepad1.dpad_down && !prevDpadDown) {
                shooterRPM = Math.max(minShooterRPM, shooterRPM - 10);
            }
            if (gamepad1.dpad_left && !prevDpadLeft) {
                shooterRPM = Math.min(maxShooterRPM, shooterRPM + 100);
            }
            if (gamepad1.dpad_right && !prevDpadRight) {
                shooterRPM = Math.max(minShooterRPM, shooterRPM - 100);
            }
            prevDpadUp = gamepad1.dpad_up;
            prevDpadRight = gamepad1.dpad_right;
            prevDpadLeft = gamepad1.dpad_left;
            prevDpadDown = gamepad1.dpad_down;

            // ----------------- FLYWHEEL -----------------
            double motorRPM = Math.min(MOTOR_MAX_RPM, shooterRPM / SHOOTER_TO_MOTOR_RATIO);
            double targetTicksPerSec = motorRPM * MOTOR_TICKS_PER_REV / 60.0;
            boolean feedingShooter = false;
            if (gamepad1.right_bumper) {
                flywheelmotor1.setVelocity(targetTicksPerSec);
                flywheelmotor2.setVelocity(targetTicksPerSec);
                // ----------------- SERVO FEEDER -----------------
                if (gamepad1.right_trigger_pressed && Flywheel_Shootable) {
                    servoPos = 0.35;
                    feedingShooter = true;
                } else {
                    servoPos = 0.37;
                }
                flywheelServo.setPosition(servoPos);
            }
            else{
                flywheelmotor1.setVelocity(0);
                flywheelmotor2.setVelocity(0);
                servoPos = 0.37;
                flywheelServo.setPosition(servoPos);

            }
            // ----------------- INTAKE -----------------
            if (gamepad1.left_bumper || feedingShooter) {
                robot.intakeMotor.setPower(1);
            } else if (gamepad1.left_trigger_pressed) {
                robot.intakeMotor.setPower(-1);
            } else {
                robot.intakeMotor.setPower(0);
            }





            // ----------------- TELEMETRY -----------------
            double fly_tps = flywheelmotor1.getVelocity();

            double fly_motorRPM = fly_tps * 60.0 / MOTOR_TICKS_PER_REV;
            double fly_shooterRPM = fly_motorRPM * SHOOTER_TO_MOTOR_RATIO;
            if (Math.abs(fly_shooterRPM - shooterRPM) <= 250) {
                // Flywheel is at speed! Run your intake/transfer/kicker servo
                Flywheel_Shootable=true;
            } else {
                // Keep waiting for it to spin up
                Flywheel_Shootable=false;
            }

            telemetry.addData("Robot X", robotPose.x());
            telemetry.addData("Robot Y", robotPose.y());
            telemetry.addData("Robot Heading (deg)", Math.toDegrees(robotPose.heading()));
            telemetry.addData("Target Shooter RPM", shooterRPM);
            telemetry.addData("Shooter1 RPM (est)", fly_shooterRPM);
            telemetry.addData("Servo Position", servoPos);
            telemetry.addData("Pose X", robotPose.x());
            telemetry.addData("Pose Y", robotPose.y());
            telemetry.update();
            robot.turretEncoder.getVoltage();
        }
    }
}




