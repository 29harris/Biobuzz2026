package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class HWMap {
    public DcMotor frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive;
    public DcMotorEx flywheelMotor1;
    public DcMotorEx flywheelMotor2;



    public DcMotor intakeMotor, outtake;
    public Servo flywheelServo;
    public Servo flowerServoLeft;
    public CRServo turretServo = null;
    public AnalogInput turretEncoder = null;


    public void init(HardwareMap hwMap) {
        flywheelMotor1 = hwMap.get(DcMotorEx.class, "FlywheelLeft");
        flywheelMotor2 = hwMap.get(DcMotorEx.class, "FlywheelRight");
        flywheelMotor2.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheelMotor1.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeMotor = hwMap.get(DcMotor.class, "intake");
        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheelServo = hwMap.get(Servo.class, "flywheelServo");
        flowerServoLeft = hwMap.get(Servo.class, "flowerServoLeft");
        turretServo = hwMap.get(CRServo.class, "turretServo");
        turretEncoder = hwMap.get(AnalogInput.class, "turretEncoder");

    }
}
