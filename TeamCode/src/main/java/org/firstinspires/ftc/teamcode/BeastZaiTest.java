package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Config


@TeleOp(name = "BeastZaiTest")
public class BeastZaiTest extends LinearOpMode {

    public HWMap robot = new HWMap();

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

        DcMotorEx flywheelmotor1 = robot.flywheelMotor1;
        DcMotorEx flywheelmotor2 = robot.flywheelMotor2;




        flywheelmotor1.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);

        flywheelmotor1.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        flywheelmotor1.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);


        flywheelmotor2.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);

        flywheelmotor2.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

        flywheelmotor2.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);

        double shooterRPM = 5000;
//        2154
        double minShooterRPM = 100;
        double maxShooterRPM = 6000;

        boolean toggleStateFlywheel = false;
        boolean wasPressedFlywheel = false;
        double servoPos = 0.34;


        boolean prevDpadUp = false;
        boolean prevDpadLeft = false;
        boolean prevDpadRight = false;
        boolean prevDpadDown = false;

        waitForStart();

        while (opModeIsActive()) {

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

            // ----------------- FLYWHEEL TOGGLE -----------------
            if (gamepad1.right_bumper && !wasPressedFlywheel) {
                toggleStateFlywheel = !toggleStateFlywheel;
            }
            wasPressedFlywheel = gamepad1.right_bumper;

            double motorRPM = Math.min(MOTOR_MAX_RPM, shooterRPM / SHOOTER_TO_MOTOR_RATIO);
            double targetTicksPerSec = motorRPM * MOTOR_TICKS_PER_REV / 60.0;

            if (toggleStateFlywheel) {
                flywheelmotor1.setVelocity(targetTicksPerSec);
                flywheelmotor2.setVelocity(targetTicksPerSec);

            } else {
                flywheelmotor1.setVelocity(0);
                flywheelmotor2.setVelocity(0);

            }



            // ----------------- TELEMETRY -----------------
            double fly_tps = flywheelmotor1.getVelocity();
            double fly_motorRPM = fly_tps * 60.0 / MOTOR_TICKS_PER_REV;
            double fly_shooterRPM = fly_motorRPM * SHOOTER_TO_MOTOR_RATIO;


            telemetry.addData("Target Shooter RPM", shooterRPM);
            telemetry.addData("Shooter RPM (est)", fly_shooterRPM);
            telemetry.update();

            telemetry.update();
        }
        // ----------------- INTAKE TOGGLE -----------------
        if (gamepad1.left_bumper) {
            robot.intakeMotor.setPower(1);

        } else if (gamepad1.left_trigger_pressed) {
            robot.intakeMotor.setPower(-1);
        } else {
            robot.intakeMotor.setPower(0);
        }
    }
}




