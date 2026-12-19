package org.firstinspires.ftc.teamcode.teleop;

// Paste the FIRST copyright comment from original file here

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorControllerEx;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.JavaUtil;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
@TeleOp(name = "Robot TeleOp V3")

public class RobotTeleopV3 extends OpMode{
    private DcMotorEx frontLeftDrive;
    private DcMotorEx frontRightDrive;
    private DcMotorEx backLeftDrive;
    private DcMotorEx backRightDrive;
    private IMU imu;
    private DcMotorEx intakeMotor;
    private DcMotorEx flywheelMotor;
    private DcMotorEx launcherMotor;

    private Servo intakeServo;




    @Override
    public void init() {
        // Connect each variable to the real device first
        frontLeftDrive = hardwareMap.get(DcMotorEx.class, "front_left_drive");
        frontRightDrive = hardwareMap.get(DcMotorEx.class, "front_right_drive");
        backLeftDrive = hardwareMap.get(DcMotorEx.class, "back_left_drive");
        backRightDrive = hardwareMap.get(DcMotorEx.class, "back_right_drive");
        imu = hardwareMap.get(IMU.class, "imu");

        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        frontRightDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        backRightDrive.setDirection(DcMotorSimple.Direction.REVERSE);

        intakeMotor = hardwareMap.get(DcMotorEx.class, "intake_motor");
        flywheelMotor = hardwareMap.get(DcMotorEx.class, "flywheel_motor");
        launcherMotor = hardwareMap.get(DcMotorEx.class, "launcher_motor");

        intakeServo = hardwareMap.get(Servo.class, "intake_servo");
        intakeServo.setPosition(0.2);
    }

    @Override
    public void loop() {
        controlMechanisms();
        // Read the sticks every loop
        double y = gamepad1.left_stick_y;
        double x = -gamepad1.left_stick_x;
        double rx = -gamepad1.right_stick_x;

        if (gamepad1.options || gamepad2.options) {
            imu.resetYaw();
        }

        double botHeading = 0.0;

        double rotX = x * Math.cos(-botHeading) - y * Math.sin(-botHeading);
        double rotY = x * Math.sin(-botHeading) + y * Math.cos(-botHeading);

        rotX = rotX * 1.1;  // Counteract imperfect strafing

        double denominator = Math.max(Math.abs(rotY) + Math.abs(rotX) + Math.abs(rx), 1);

        frontLeftDrive.setPower(-(rotY + rotX + rx) / denominator);
        backLeftDrive.setPower((rotY - rotX + rx) / denominator);
        frontRightDrive.setPower(-(rotY - rotX - rx) / denominator);
        backRightDrive.setPower(-(rotY + rotX - rx) / denominator);
    }
    private void controlMechanisms() {
        // Intake: B = on, left bumper = off, y = reverse
        if (gamepad2.b) {
            intakeMotor.setPower(1.0);
        }
        if (gamepad2.left_bumper) {
            intakeMotor.setPower(0.0);
        }
        if (gamepad1.b) {
            intakeMotor.setPower(-1.0);
        }

        // Intake servo: Y = on, X = off
        if (gamepad2.x) {
            intakeServo.setPosition(0.2);
        }
        if (gamepad2.y) {
            intakeServo.setPosition(0.54);
        }


        // A = launcher on, flywheel on, right bumper = both off
        if (gamepad1.a){
            launcherMotor.setPower(-1);
        }
        if (gamepad1.x){
            flywheelMotor.setPower(-0.5);
            intakeMotor.setPower(1.0);
        }
        if (gamepad1.right_bumper) {
            flywheelMotor.setPower(0.0);
            launcherMotor.setPower(0.0);
       }
    }
}

